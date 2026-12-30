package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.FakeGoogle.Person;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** From the page to Groq and back over real requests, with only Google and Groq replaced. */
class StageOutlineJourneyTests {

    private static final String GOAL = "{\"goal\": \"Learn the piano\"}";

    @Test
    void personGetsStagesAndTheRestStillWorksWhenGroqIsDown() throws Exception {
        try (PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");
                FakeGoogle google = new FakeGoogle();
                FakeGroq groq = new FakeGroq()) {
            postgres.start();
            String[] settings = Stream.of(google.settings(), groq.settings())
                    .flatMap(Stream::of)
                    .toArray(String[]::new);
            try (RunningApp app = RunningApp.on(postgres, settings)) {
                TestBrowser ada = new TestBrowser();
                ada.signIn(app, google, new Person("google-ada", "ada@example.com", true));
                ada.get(app, "/");

                HttpResponse<String> outline = ada.post(app, "/api/stage-outlines", GOAL);
                groq.answersWithStatus(401);
                HttpResponse<String> whileGroqIsDown = ada.post(app, "/api/stage-outlines", GOAL);
                HttpResponse<String> newPlan = ada.post(app, "/api/plans", "{\"title\": \"Learn the piano\"}");

                assertThat(outline.statusCode()).isEqualTo(200);
                assertThat(outline.body()).contains("Piano", "One", "Seven");
                assertThat(whileGroqIsDown.statusCode()).isEqualTo(503);
                assertThat(newPlan.statusCode()).isEqualTo(201);
                assertThat(outcomesOfTheCalls(app)).containsExactly("FINISHED", "UNAVAILABLE");
            }
        }
    }

    private static List<String> outcomesOfTheCalls(RunningApp app) {
        return app.bean(JdbcTemplate.class).queryForList("select outcome from model_call order by id", String.class);
    }
}
