package io.github.hchauhandev.evolution.application.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.hchauhandev.evolution.domain.StageOutline;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

/** No key and no network: the fake model says whatever each test needs. */
class StageOutlineServiceTests {

    private static final String GOAL = "Learn Spring Boot in 6 months";

    private static final String SEVEN_STAGES = """
            {"title": "Spring Boot in 6 Months", "stages": ["One", "Two", "Three", "Four", "Five", "Six", "Seven"]}
            """;

    private final FakeLanguageModel model = new FakeLanguageModel();
    private final StageOutlineService service = new StageOutlineService(model, new JsonMapper());

    @Test
    void turnsAGoodReplyIntoAnOutline() {
        model.willReply(finished(SEVEN_STAGES));

        StageOutline outline = service.outlineFor(GOAL, 7);

        assertThat(outline.title()).isEqualTo("Spring Boot in 6 Months");
        assertThat(outline.stageNames()).containsExactly("One", "Two", "Three", "Four", "Five", "Six", "Seven");
    }

    @Test
    void sendsTheGoalAsUserInputAndNeverAsInstructions() {
        model.willReply(finished(SEVEN_STAGES));

        service.outlineFor(GOAL, 7);

        assertThat(model.requests()).singleElement().satisfies(request -> {
            assertThat(request.userInput()).isEqualTo(GOAL);
            assertThat(request.instructions()).doesNotContain(GOAL).contains("exactly 7 stages");
        });
    }

    @ParameterizedTest
    @EnumSource(value = StopReason.class, names = "FINISHED", mode = EnumSource.Mode.EXCLUDE)
    void refusesAReplyThatDidNotFinishEvenIfItLooksWhole(StopReason stopReason) {
        model.willReply(new ModelReply(SEVEN_STAGES, stopReason, 179, 111, "test-request"));

        assertRefused(7);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                "Sure! Here is your plan.",
                // Valid JSON, but not an outline.
                "null",
                "[]",
                "{}",
                "{\"title\": \"Spring Boot\"}",
                // An outline with something after it.
                "{\"title\": \"Spring Boot\", \"stages\": [\"One\"]} I hope this helps!",
            })
    void refusesTextThatIsNotAnOutline(String text) {
        model.willReply(finished(text));

        assertRefused(1);
    }

    @ParameterizedTest
    @ValueSource(ints = {6, 8})
    void refusesTheWrongNumberOfStages(int askedFor) {
        model.willReply(finished(SEVEN_STAGES));

        assertRefused(askedFor);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"\"", "\"  \"", "null"})
    void refusesAStageWithoutAName(String secondName) {
        model.willReply(finished("{\"title\": \"Spring Boot\", \"stages\": [\"One\", " + secondName + "]}"));

        assertRefused(2);
    }

    @Test
    void letsAModelThatIsDownBeReportedAsDown() {
        ModelUnavailableException down = new ModelUnavailableException("No answer", new IOException("time-out"));
        LanguageModel modelThatIsDown = request -> {
            throw down;
        };
        StageOutlineService serviceWithoutAModel = new StageOutlineService(modelThatIsDown, new JsonMapper());

        assertThatThrownBy(() -> serviceWithoutAModel.outlineFor(GOAL, 7)).isSameAs(down);
    }

    /** A call costs part of the daily limit, so a question that cannot be answered well is never sent. */
    @Test
    void asksNothingWhenTheQuestionMakesNoSense() {
        assertThatIllegalArgumentException().isThrownBy(() -> service.outlineFor("  ", 7));
        assertThatIllegalArgumentException().isThrownBy(() -> service.outlineFor(GOAL, 0));

        assertThat(model.requests()).isEmpty();
    }

    private void assertRefused(int stageCount) {
        assertThatExceptionOfType(UnusableReplyException.class).isThrownBy(() -> service.outlineFor(GOAL, stageCount));
    }

    private static ModelReply finished(String text) {
        return new ModelReply(text, StopReason.FINISHED, 179, 111, "test-request");
    }
}
