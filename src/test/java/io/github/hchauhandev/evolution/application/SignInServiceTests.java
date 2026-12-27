package io.github.hchauhandev.evolution.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

/** The guest list. No database is needed to decide who may enter. */
class SignInServiceTests {

    private final SignInService service = new SignInService(
            null, new SignInProperties(Set.of(" Ada@Example.com", "grace@example.com"), Duration.ofDays(30)));

    @ParameterizedTest
    @ValueSource(strings = {"ada@example.com", "ADA@example.com", "grace@example.com"})
    void letsAnAllowedAddressIn(String email) {
        assertThat(service.mayEnter(email, true)).isTrue();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "eve@example.com", "ada@example.com.evil.com", "ada"})
    void refusesAnyOtherAddress(String email) {
        assertThat(service.mayEnter(email, true)).isFalse();
    }

    @Test
    void refusesAnAddressThatGoogleHasNotVerified() {
        assertThat(service.mayEnter("ada@example.com", false)).isFalse();
    }

    @Test
    void starLetsEveryVerifiedAddressIn() {
        SignInService open = new SignInService(null, new SignInProperties(Set.of("*"), Duration.ofDays(30)));

        assertThat(open.mayEnter("anybody@example.com", true)).isTrue();
        assertThat(open.mayEnter("anybody@example.com", false)).isFalse();
        assertThat(open.mayEnter(null, true)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " , "})
    void emptyGuestListStopsTheApp(String allowedEmails) {
        appWith(allowedEmails).run(context -> assertThat(context).hasFailed());
    }

    /** Quotes and semicolons are easy to type by mistake. Such an entry could never match anybody. */
    @ParameterizedTest
    @ValueSource(
            strings = {
                "\"ada@example.com,grace@example.com\"",
                "ada@example.com;grace@example.com",
                "ada@example.com grace@example.com",
                "ada"
            })
    void guestListThatIsNotMadeOfAddressesStopsTheApp(String allowedEmails) {
        appWith(allowedEmails).run(context -> assertThat(context).hasFailed());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ada@example.com, Grace@Example.com", "*"})
    void wellWrittenGuestListLetsTheAppStart(String allowedEmails) {
        appWith(allowedEmails).run(context -> assertThat(context).hasNotFailed());
    }

    private static ApplicationContextRunner appWith(String allowedEmails) {
        return new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
                .withUserConfiguration(OnlyTheSettings.class)
                .withPropertyValues(
                        "evolution.sign-in.allowed-emails=" + allowedEmails,
                        "evolution.sign-in.stay-signed-in-for=30d");
    }

    @EnableConfigurationProperties(SignInProperties.class)
    static class OnlyTheSettings {}
}
