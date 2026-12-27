package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.FakeGoogle.Person;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.session.jdbc.JdbcIndexedSessionRepository;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The whole sign-in over real requests, with only Google replaced. */
@ExtendWith(OutputCaptureExtension.class)
class SignInTests {

    private static final Person ADA = new Person("google-ada", "ada@example.com", true);
    private static final Person GRACE = new Person("google-grace", "grace@example.com", true);

    private static PostgreSQLContainer postgres;
    private static FakeGoogle google;
    private static RunningApp app;

    @BeforeAll
    static void start() throws Exception {
        postgres = new PostgreSQLContainer("postgres:18");
        postgres.start();
        google = new FakeGoogle();
        app = RunningApp.on(postgres, google.settings());
    }

    @AfterAll
    static void stop() {
        app.close();
        google.close();
        postgres.stop();
    }

    @Test
    void personSignsInAndOut() throws Exception {
        TestBrowser browser = new TestBrowser();

        assertThat(browser.signIn(app, google, ADA)).endsWith("/");
        assertThat(browser.get(app, "/api/me").body()).contains("ada@example.com");

        browser.get(app, "/");
        assertThat(browser.post(app, "/logout", "{}").statusCode()).isEqualTo(204);
        assertThat(browser.get(app, "/api/me").statusCode()).isEqualTo(401);
    }

    @Test
    void twoPeopleSeeOnlyTheirOwnPlans() throws Exception {
        TestBrowser ada = new TestBrowser();
        TestBrowser grace = new TestBrowser();
        ada.signIn(app, google, ADA);
        grace.signIn(app, google, GRACE);
        ada.get(app, "/");
        grace.get(app, "/");

        String addressOfAdasPlan = ada.post(app, "/api/plans", "{\"title\": \"Plan of Ada\"}")
                .headers()
                .firstValue("Location")
                .orElseThrow();
        grace.post(app, "/api/plans", "{\"title\": \"Plan of Grace\"}");

        assertThat(ada.get(app, "/api/plans").body()).contains("Plan of Ada").doesNotContain("Plan of Grace");
        assertThat(grace.get(app, "/api/plans").body())
                .contains("Plan of Grace")
                .doesNotContain("Plan of Ada");
        assertThat(ada.get(app, addressOfAdasPlan).statusCode()).isEqualTo(200);
        assertThat(grace.get(app, addressOfAdasPlan).statusCode()).isEqualTo(404);
    }

    @Test
    void personIsStillSignedInAfterTheAppRestarts() throws Exception {
        TestBrowser browser = new TestBrowser();
        try (RunningApp beforeTheRestart = RunningApp.on(postgres, google.settings())) {
            browser.signIn(beforeTheRestart, google, ADA);
        }
        try (RunningApp afterTheRestart = RunningApp.on(postgres, google.settings())) {
            assertThat(browser.get(afterTheRestart, "/api/me").body()).contains("ada@example.com");
        }
    }

    @Test
    void sameGoogleAccountIsAlwaysTheSamePerson() throws Exception {
        new TestBrowser().signIn(app, google, ADA);
        new TestBrowser().signIn(app, google, ADA);

        assertThat(jdbc().queryForObject(
                                "select count(*) from app_user where google_subject = 'google-ada'", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void addressThatIsNotAllowedIsRefusedAndNotStored() throws Exception {
        TestBrowser browser = new TestBrowser();

        assertThat(browser.signIn(app, google, new Person("google-eve", "eve@example.com", true)))
                .endsWith("/?sign-in=not-invited");
        assertThat(browser.get(app, "/api/me").statusCode()).isEqualTo(401);
        assertThat(jdbc().queryForObject(
                                "select count(*) from app_user where google_subject = 'google-eve'", Integer.class))
                .isZero();
    }

    @Test
    void allowedAddressThatGoogleHasNotVerifiedIsRefused() throws Exception {
        assertThat(new TestBrowser().signIn(app, google, new Person("google-mallory", "ada@example.com", false)))
                .endsWith("/?sign-in=not-invited");
    }

    /** Google otherwise sends the last account straight back, so a refused person could never pick another one. */
    @Test
    void googleAlwaysAsksWhichAccountToUse() throws Exception {
        String toGoogle = new TestBrowser()
                .get(app, "/oauth2/authorization/google")
                .headers()
                .firstValue("Location")
                .orElseThrow();

        assertThat(toGoogle).contains("prompt=select_account").contains("code_challenge=");
    }

    @Test
    void refusalIsExplainedInTheLogWithoutTheAddress(CapturedOutput output) throws Exception {
        new TestBrowser().signIn(app, google, new Person("google-eve", "eve@example.com", true));
        new TestBrowser().signIn(app, google, new Person("google-mallory", "ada@example.com", false));

        assertThat(output)
                .contains("the address is not one of the 2 allowed addresses")
                .contains("Google has not verified the address")
                .doesNotContain("eve@example.com")
                .doesNotContain("ada@example.com");
    }

    /** All programs on localhost share their cookies, so a developer's browser can send a lot of them. */
    @Test
    void browserWithManyCookiesFromOtherLocalProgramsIsAnswered() throws Exception {
        var request = HttpRequest.newBuilder(URI.create(app.address() + "/"))
                .header("Cookie", "from-another-program=" + "x".repeat(20_000))
                .build();

        assertThat(HttpClient.newHttpClient()
                        .send(request, BodyHandlers.ofString())
                        .statusCode())
                .isEqualTo(200);
    }

    @Test
    void finishedSignInLastsThirtyDaysAndAnUnfinishedOneThirtyMinutes() throws Exception {
        TestBrowser browser = new TestBrowser();
        browser.get(app, "/oauth2/authorization/google");
        assertThat(lifetimeOfNewestSession()).isEqualTo(Duration.ofMinutes(30));

        browser.signIn(app, google, ADA);
        assertThat(lifetimeOfNewestSession()).isEqualTo(Duration.ofDays(30));
        assertThat(browser.sessionCookie().isHttpOnly()).isTrue();
        assertThat(Duration.ofSeconds(browser.sessionCookie().getMaxAge())).isGreaterThan(Duration.ofDays(30));
    }

    /** The app does this every 15 minutes. */
    @Test
    void cleaningUpOldSessionsKeepsPeopleSignedIn() throws Exception {
        TestBrowser browser = new TestBrowser();
        browser.signIn(app, google, ADA);

        app.bean(JdbcIndexedSessionRepository.class).cleanUpExpiredSessions();

        assertThat(browser.get(app, "/api/me").body()).contains("ada@example.com");
    }

    /** Otherwise every bot that finds the address would fill the free database. */
    @Test
    void visitorWhoDoesNotSignInLeavesNothingInTheDatabase() throws Exception {
        int before = storedSessions();
        TestBrowser visitor = new TestBrowser();

        assertThat(visitor.get(app, "/").statusCode()).isEqualTo(200);
        assertThat(visitor.get(app, "/api/plans").statusCode()).isEqualTo(401);

        assertThat(storedSessions()).isEqualTo(before);
    }

    /** The host ends HTTPS and passes the request on over HTTP. Google refuses an http address. */
    @Test
    void behindAnHttpsProxyGoogleIsGivenAnHttpsAddressAndCookiesAreSecure() throws Exception {
        var response = HttpClient.newHttpClient()
                .send(
                        HttpRequest.newBuilder(URI.create(app.address() + "/oauth2/authorization/google"))
                                .header("X-Forwarded-Proto", "https")
                                .build(),
                        BodyHandlers.ofString());

        assertThat(response.headers().firstValue("Location").orElseThrow()).contains("redirect_uri=https://");
        assertThat(response.headers().allValues("Set-Cookie"))
                .isNotEmpty()
                .allSatisfy(cookie -> assertThat(cookie).contains("Secure"));
    }

    private static Duration lifetimeOfNewestSession() {
        return Duration.ofSeconds(jdbc().queryForObject(
                        "select max_inactive_interval from spring_session order by creation_time desc limit 1",
                        Integer.class));
    }

    private static int storedSessions() {
        return jdbc().queryForObject("select count(*) from spring_session", Integer.class);
    }

    private static JdbcTemplate jdbc() {
        return app.bean(JdbcTemplate.class);
    }
}
