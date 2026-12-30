package io.github.hchauhandev.evolution.application.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import io.github.hchauhandev.evolution.TestDatabase;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * The rows are read with plain SQL, because they are what the daily limit and the developer look at.
 *
 * <p>A test normally undoes its work at the end. These rows are saved at once on purpose, so they are deleted here.
 */
@DataJpaTest
@Import({TestDatabase.class, ModelCallLog.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class GuardedLanguageModelTests {

    private static final ModelRequest QUESTION =
            new ModelRequest("Secret instructions", "Secret goal", "{}", 100, "test-prompt-1");

    private final ModelCallLog log;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;
    private final FakeLanguageModel provider = new FakeLanguageModel();

    @Autowired
    GuardedLanguageModelTests(ModelCallLog log, JdbcTemplate jdbc, PlatformTransactionManager transactions) {
        this.log = log;
        this.jdbc = jdbc;
        this.transaction = new TransactionTemplate(transactions);
    }

    @BeforeEach
    void startWithoutAnyCalls() {
        jdbc.update("delete from model_call");
    }

    @Test
    void asksNothingWhileAiIsSwitchedOff() {
        LanguageModel switchedOff = guarded(provider, new AiProperties(false, 80));

        assertThatExceptionOfType(AiSwitchedOffException.class).isThrownBy(() -> switchedOff.ask(QUESTION));

        assertThat(provider.requests()).isEmpty();
        assertThat(rows()).isZero();
    }

    @Test
    void passesTheAnswerOnAndWritesTheCallDown() {
        ModelReply answer = reply(StopReason.FINISHED);
        provider.willReply(answer);

        assertThat(guarded(provider).ask(QUESTION)).isEqualTo(answer);

        assertThat(provider.requests()).containsExactly(QUESTION);
        assertThat(onlyRow())
                .contains(
                        entry("model", "test-model"),
                        entry("prompt_version", "test-prompt-1"),
                        entry("outcome", "FINISHED"),
                        entry("input_tokens", 179),
                        entry("output_tokens", 111),
                        entry("request_id", "req_test"))
                .hasEntrySatisfying(
                        "duration_ms", time -> assertThat((Long) time).isNotNegative())
                .hasEntrySatisfying("created_at", time -> assertThat(time).isNotNull());
    }

    /** People's goals are personal. */
    @Test
    void writesDownNeitherTheQuestionNorTheAnswer() {
        provider.willReply(reply(StopReason.FINISHED));

        guarded(provider).ask(QUESTION);

        assertThat(onlyRow().toString()).doesNotContainIgnoringCase("secret");
    }

    @ParameterizedTest
    @EnumSource(StopReason.class)
    void writesDownWhyTheModelStopped(StopReason stopReason) {
        provider.willReply(reply(stopReason));

        guarded(provider).ask(QUESTION);

        assertThat(onlyRow()).containsEntry("outcome", stopReason.name());
    }

    @Test
    void writesDownAFailureAndPassesItOn() {
        assertFailureIsWrittenDownAs("UNAVAILABLE", new ModelUnavailableException("Down", new IOException()));
        assertFailureIsWrittenDownAs("UNUSABLE", new UnusableReplyException("Cut off"));
    }

    /** The host can stop the app at any moment, and Groq has counted the question by then. */
    @Test
    void writesTheCallDownBeforeTheModelAnswers() {
        LanguageModel looksAtTheRow = request -> {
            assertThat(onlyRow()).containsEntry("outcome", "STARTED").containsEntry("duration_ms", null);
            return reply(StopReason.FINISHED);
        };

        guarded(looksAtTheRow).ask(QUESTION);

        assertThat(onlyRow()).containsEntry("outcome", "FINISHED");
    }

    @Test
    void keepsTheRowWhenTheCallersWorkIsUndone() {
        provider.willReply(reply(StopReason.FINISHED));

        transaction.executeWithoutResult(status -> {
            guarded(provider).ask(QUESTION);
            status.setRollbackOnly();
        });

        assertThat(onlyRow()).containsEntry("outcome", "FINISHED");
    }

    @Test
    void asksNothingMoreAtTheDailyLimit() {
        provider.willReply(reply(StopReason.FINISHED));
        provider.willReply(reply(StopReason.FINISHED));
        LanguageModel twiceADay = guarded(provider, new AiProperties(true, 2));
        twiceADay.ask(QUESTION);
        twiceADay.ask(QUESTION);

        assertThatExceptionOfType(DailyLimitReachedException.class)
                .isThrownBy(() -> twiceADay.ask(QUESTION))
                .withMessageContaining("2");

        assertThat(provider.requests()).hasSize(2);
        assertThat(rows()).isEqualTo(2);
    }

    @Test
    void countsOnlyTheLast24Hours() {
        provider.willReply(reply(StopReason.FINISHED));
        LanguageModel onceADay = guarded(provider, new AiProperties(true, 1));
        aCallWasMade("25 hours");
        onceADay.ask(QUESTION);
        jdbc.update("delete from model_call");
        aCallWasMade("23 hours");

        assertThatExceptionOfType(DailyLimitReachedException.class).isThrownBy(() -> onceADay.ask(QUESTION));
    }

    /** Both questions reach the provider, so both use up its limit. */
    @Test
    void aSecondTryIsWrittenDownAndCountedToo() {
        LanguageModel alwaysBusy = request -> {
            throw new ModelUnavailableException("Busy", new IOException("busy"), Duration.ZERO);
        };
        LanguageModel asTheAppUsesIt = new AiConfiguration()
                .languageModel(new ModelProvider("test-model", alwaysBusy), log, new AiProperties(true, 80));

        assertThatExceptionOfType(ModelUnavailableException.class).isThrownBy(() -> asTheAppUsesIt.ask(QUESTION));

        assertThat(rows()).isEqualTo(2);
    }

    private void assertFailureIsWrittenDownAs(String outcome, RuntimeException failure) {
        startWithoutAnyCalls();
        LanguageModel failing = request -> {
            throw failure;
        };

        assertThatThrownBy(() -> guarded(failing).ask(QUESTION)).isSameAs(failure);

        assertThat(onlyRow())
                .containsEntry("outcome", outcome)
                .containsEntry("input_tokens", null)
                .containsEntry("output_tokens", null)
                .hasEntrySatisfying("duration_ms", time -> assertThat(time).isNotNull());
    }

    private LanguageModel guarded(LanguageModel model) {
        return guarded(model, new AiProperties(true, 80));
    }

    private LanguageModel guarded(LanguageModel model, AiProperties settings) {
        return new GuardedLanguageModel(new ModelProvider("test-model", model), log, settings);
    }

    private void aCallWasMade(String howLongAgo) {
        jdbc.update(
                "insert into model_call (model, prompt_version, outcome, created_at)"
                        + " values ('test-model', 'test-prompt-1', 'FINISHED', now() - cast(? as interval))",
                howLongAgo);
    }

    private Map<String, Object> onlyRow() {
        return jdbc.queryForMap("select * from model_call");
    }

    private int rows() {
        return jdbc.queryForObject("select count(*) from model_call", Integer.class);
    }

    private static ModelReply reply(StopReason stopReason) {
        return new ModelReply("Secret answer", stopReason, 179, 111, "req_test");
    }
}
