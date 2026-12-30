package io.github.hchauhandev.evolution.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.hchauhandev.evolution.application.ai.AiSwitchedOffException;
import io.github.hchauhandev.evolution.application.ai.DailyLimitReachedException;
import io.github.hchauhandev.evolution.application.ai.FakeLanguageModel;
import io.github.hchauhandev.evolution.application.ai.ModelReply;
import io.github.hchauhandev.evolution.application.ai.ModelRequest;
import io.github.hchauhandev.evolution.application.ai.ModelUnavailableException;
import io.github.hchauhandev.evolution.application.ai.StageOutlineService;
import io.github.hchauhandev.evolution.application.ai.StopReason;
import io.github.hchauhandev.evolution.application.ai.UnusableReplyException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

/** Uses the real service with a fake model. Who may call is tested elsewhere. */
@ExtendWith(OutputCaptureExtension.class)
class StageOutlineControllerTests {

    private final FakeLanguageModel model = new FakeLanguageModel();
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(
                    new StageOutlineController(new StageOutlineService(model, new JsonMapper())))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    void answersWithATitleAndSevenStages() throws Exception {
        model.willReply(sevenStages());

        askFor("Learn the piano")
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Piano"))
                .andExpect(jsonPath("$.stageNames.length()").value(7))
                .andExpect(jsonPath("$.stageNames[0]").value("One"));

        assertThat(model.requests()).extracting(ModelRequest::userInput).containsExactly("Learn the piano");
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"goal\": null}", "{\"goal\": \"  \"}"})
    void refusesAMissingGoalAndNamesIt(String body) throws Exception {
        assertGoalIsRefused(body);
    }

    @Test
    void refusesAGoalThatIsTooLong() throws Exception {
        assertGoalIsRefused(bodyWith("a".repeat(501)));
    }

    @Test
    void acceptsAGoalOfTheGreatestLength() throws Exception {
        model.willReply(sevenStages());

        askFor("a".repeat(500)).andExpect(status().isOk());
    }

    @Test
    void saysThatAiIsSwitchedOff() throws Exception {
        assertFailureReads(new AiSwitchedOffException(), 503, "switched off");
    }

    @Test
    void saysThatTheDayIsUsedUp() throws Exception {
        assertFailureReads(new DailyLimitReachedException(80), 503, "tomorrow");
    }

    @Test
    void saysThatTheModelCannotBeReached() throws Exception {
        assertFailureReads(new ModelUnavailableException("Groq answered with status 401"), 503, "in a few minutes");
    }

    @Test
    void saysThatTheAnswerWasNoGood() throws Exception {
        assertFailureReads(new UnusableReplyException("Asked for 7 stages, but got 6"), 502, "once more");
    }

    /** The log needs the reason. It must not get the cause, which can repeat what the person wrote. */
    @Test
    void logsTheReasonWithoutThePersonsWords(CapturedOutput output) throws Exception {
        model.willFail(new ModelUnavailableException("Groq answered with status 500", new IOException("Secret goal")));

        askFor("Secret goal");

        assertThat(output).contains("Groq answered with status 500").doesNotContain("Secret goal");
    }

    private void assertGoalIsRefused(String body) throws Exception {
        send(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("goal"));

        assertThat(model.requests()).isEmpty();
    }

    /** The person gets our words, and never the technical reason. */
    private void assertFailureReads(RuntimeException failure, int status, String words) throws Exception {
        model.willFail(failure);

        askFor("Learn the piano")
                .andExpect(status().is(status))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString(words)))
                .andExpect(content().string(not(containsString(failure.getMessage()))));
    }

    private ResultActions askFor(String goal) throws Exception {
        return send(bodyWith(goal));
    }

    private ResultActions send(String body) throws Exception {
        return mockMvc.perform(post("/api/stage-outlines")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private static String bodyWith(String goal) {
        return "{\"goal\": \"" + goal + "\"}";
    }

    private static ModelReply sevenStages() {
        return new ModelReply("""
                {"title": "Piano", "stages": ["One", "Two", "Three", "Four", "Five", "Six", "Seven"]}
                """, StopReason.FINISHED, 179, 111, "test-request");
    }
}
