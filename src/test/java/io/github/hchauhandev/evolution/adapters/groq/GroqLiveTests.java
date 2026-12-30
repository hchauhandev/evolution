package io.github.hchauhandev.evolution.adapters.groq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import io.github.hchauhandev.evolution.application.ai.ModelProvider;
import io.github.hchauhandev.evolution.application.ai.ModelRequest;
import io.github.hchauhandev.evolution.application.ai.ModelUnavailableException;
import io.github.hchauhandev.evolution.application.ai.StageOutlineService;
import io.github.hchauhandev.evolution.application.ai.UnusableReplyException;
import io.github.hchauhandev.evolution.domain.StageOutline;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import tools.jackson.databind.json.JsonMapper;

/**
 * Asks the real Groq, to learn whether it still behaves as the other tests pretend. Skipped in every normal build.
 *
 * <p>Run it by hand: ./mvnw test "-Dtest=GroqLiveTests" "-Dgroq.live=true". It uses two of the day's requests,
 * which the app's own daily limit does not see.
 */
@EnabledIfSystemProperty(named = "groq.live", matches = "true")
class GroqLiveTests {

    private static final String GOAL = "Bake good sourdough bread at home in 3 months";

    private static final String STORY_SCHEMA = """
            {
              "type": "object",
              "properties": { "story": { "type": "string" } },
              "required": ["story"],
              "additionalProperties": false
            }
            """;

    /** Leaves out the test settings, which hide the real key in .env. */
    private final ApplicationContextRunner appWithTheRealKey = GroqConfigurationTests.appWithOnlyGroq()
            .withSystemProperties("spring.config.location=classpath:/application.properties");

    @Test
    void answersWithAnOutline() {
        appWithTheRealKey.run(context -> {
            StageOutlineService service = new StageOutlineService(
                    context.getBean(ModelProvider.class).model(), context.getBean(JsonMapper.class));

            StageOutline outline = service.outlineFor(GOAL, 7);

            System.out.println(outline);
            assertThat(outline.stageNames()).hasSize(7);
        });
    }

    /** We did not find this in Groq's documentation. It did this on 28 Dec 2026. */
    @Test
    void throwsAwayAnAnswerThatIsCutOff() {
        ModelRequest tooLittleRoom =
                new ModelRequest("Write a long story about the user's goal.", GOAL, STORY_SCHEMA, 30, "live-test-1");

        appWithTheRealKey.run(context -> assertThatExceptionOfType(UnusableReplyException.class)
                .isThrownBy(() -> context.getBean(ModelProvider.class).model().ask(tooLittleRoom)));
    }

    @Test
    void refusesAWrongKey() {
        GroqConfigurationTests.appWithOnlyGroq()
                .withPropertyValues("evolution.groq.api-key=not-a-real-key")
                .run(context -> assertThatExceptionOfType(ModelUnavailableException.class)
                        .isThrownBy(() -> context.getBean(ModelProvider.class)
                                .model()
                                .ask(new ModelRequest("Say hello.", GOAL, STORY_SCHEMA, 30, "live-test-1")))
                        .withMessage("Groq answered with status 401"));
    }
}
