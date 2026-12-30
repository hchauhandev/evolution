package io.github.hchauhandev.evolution.application.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The pauses are written down and not waited for. */
class RetryingLanguageModelTests {

    private static final ModelRequest QUESTION = new ModelRequest("Split the goal.", "Learn", "{}", 100, "test-1");
    private static final ModelReply ANSWER = new ModelReply("{}", StopReason.FINISHED, 1, 1, "test-request");

    private final Deque<RuntimeException> failures = new ArrayDeque<>();
    private final List<ModelRequest> asked = new ArrayList<>();
    private final List<Duration> pauses = new ArrayList<>();
    private final LanguageModel model = new RetryingLanguageModel(this::failThenAnswer, pauses::add);

    @Test
    void asksOnlyOnceWhenAllGoesWell() {
        assertThat(model.ask(QUESTION)).isEqualTo(ANSWER);

        assertThat(asked).containsExactly(QUESTION);
        assertThat(pauses).isEmpty();
    }

    @Test
    void asksTheSameQuestionOnceMoreAfterThePause() {
        failures.add(mayPassAfter(Duration.ofSeconds(4)));

        assertThat(model.ask(QUESTION)).isEqualTo(ANSWER);

        assertThat(asked).containsExactly(QUESTION, QUESTION);
        assertThat(pauses).containsExactly(Duration.ofSeconds(4));
    }

    @Test
    void givesUpAfterTheSecondFailure() {
        RuntimeException second = mayPassAfter(Duration.ofSeconds(1));
        failures.add(mayPassAfter(Duration.ofSeconds(1)));
        failures.add(second);

        assertThatThrownBy(() -> model.ask(QUESTION)).isSameAs(second);

        assertThat(asked).hasSize(2);
    }

    /** A person is waiting for the page, and at Groq's own daily limit the pause is many minutes. */
    @Test
    void doesNotAskAgainWhenThePauseIsLong() {
        assertAskedOnlyOnceAfter(mayPassAfter(Duration.ofSeconds(6)));
    }

    @Test
    void doesNotAskAgainWhenThatWouldNotHelp() {
        assertAskedOnlyOnceAfter(new ModelUnavailableException("Wrong key"));
        assertAskedOnlyOnceAfter(new AiSwitchedOffException());
        assertAskedOnlyOnceAfter(new DailyLimitReachedException(80));
    }

    /** The plan builder decides what to do about a bad answer, because it can tell the model what was wrong. */
    @Test
    void doesNotAskAgainAfterAnUnusableAnswer() {
        assertAskedOnlyOnceAfter(new UnusableReplyException("Cut off"));
    }

    private void assertAskedOnlyOnceAfter(RuntimeException failure) {
        asked.clear();
        failures.add(failure);

        assertThatThrownBy(() -> model.ask(QUESTION)).isSameAs(failure);

        assertThat(asked).hasSize(1);
        assertThat(pauses).isEmpty();
    }

    private ModelReply failThenAnswer(ModelRequest request) {
        asked.add(request);
        if (!failures.isEmpty()) {
            throw failures.remove();
        }
        return ANSWER;
    }

    private static RuntimeException mayPassAfter(Duration pause) {
        return new ModelUnavailableException("Busy", new IOException("busy"), pause);
    }
}
