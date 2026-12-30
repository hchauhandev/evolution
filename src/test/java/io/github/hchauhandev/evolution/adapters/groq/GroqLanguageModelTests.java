package io.github.hchauhandev.evolution.adapters.groq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.hchauhandev.evolution.application.ai.ModelReply;
import io.github.hchauhandev.evolution.application.ai.ModelRequest;
import io.github.hchauhandev.evolution.application.ai.ModelUnavailableException;
import io.github.hchauhandev.evolution.application.ai.StopReason;
import io.github.hchauhandev.evolution.application.ai.UnusableReplyException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssertAlternative;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.DefaultResponseCreator;
import org.springframework.web.client.RestClient;

/** A pretend Groq answers every request, so no key and no network is needed. */
class GroqLanguageModelTests {

    private static final URI GROQ = URI.create("https://groq.test/openai/v1");
    private static final String KEY = "test-key";

    private static final ModelRequest QUESTION = new ModelRequest(
            "Split the goal.", "Learn Spring Boot", "{\"type\": \"object\"}", 2_000, "stage-outline-1");

    private static final String GOOD_ANSWER = answer("\"{\\\"title\\\": \\\"Spring Boot\\\"}\"", "stop");

    private final RestClient.Builder http = RestClient.builder();
    private final MockRestServiceServer groq =
            MockRestServiceServer.bindTo(http).build();
    private final GroqLanguageModel model = modelWithKey(KEY);

    /** Fails a test in which Groq was asked fewer times than expected. Asking too often fails on the spot. */
    @AfterEach
    void groqWasAskedAsOftenAsExpected() {
        groq.verify();
    }

    @Test
    void asksInGroqsWords() {
        groq.expect(once(), requestTo(GROQ + "/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + KEY))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // Strict: the version of our prompt is for our own records, and must not be sent.
                .andExpect(content().json("""
                        {
                          "model": "test-model",
                          "messages": [
                            { "role": "system", "content": "Split the goal." },
                            { "role": "user", "content": "Learn Spring Boot" }
                          ],
                          "reasoning_effort": "low",
                          "max_completion_tokens": 2000,
                          "response_format": {
                            "type": "json_schema",
                            "json_schema": { "name": "answer", "strict": true, "schema": { "type": "object" } }
                          }
                        }
                        """, JsonCompareMode.STRICT))
                .andRespond(withSuccess(GOOD_ANSWER, MediaType.APPLICATION_JSON));

        model.ask(QUESTION);
    }

    @Test
    void putsTheAnswerInOurWords() {
        groq.expect(once(), anything()).andRespond(withSuccess(GOOD_ANSWER, MediaType.APPLICATION_JSON));

        assertThat(model.ask(QUESTION))
                .isEqualTo(new ModelReply("{\"title\": \"Spring Boot\"}", StopReason.FINISHED, 179, 111, "req_test"));
    }

    @ParameterizedTest
    @CsvSource({"stop, FINISHED", "length, CUT_OFF", "something_new, OTHER"})
    void translatesWhyTheModelStopped(String groqsWord, StopReason ours) {
        groq.expect(once(), anything())
                .andRespond(withSuccess(answer("\"{}\"", groqsWord), MediaType.APPLICATION_JSON));

        assertThat(model.ask(QUESTION).stopReason()).isEqualTo(ours);
    }

    /** All the tokens can go to thinking, and then there is no text at all. */
    @Test
    void readsAMissingTextAsAnEmptyOne() {
        groq.expect(once(), anything()).andRespond(withSuccess(answer("null", "length"), MediaType.APPLICATION_JSON));

        assertThat(model.ask(QUESTION).text()).isEmpty();
    }

    @Test
    void acceptsAnAnswerWithoutARequestId() {
        String withoutId = GOOD_ANSWER.replace("x_groq", "something_else");
        groq.expect(once(), anything()).andRespond(withSuccess(withoutId, MediaType.APPLICATION_JSON));

        assertThat(model.ask(QUESTION).requestId()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {500, 502, 503})
    void saysThatAProblemAtGroqMayPass(int status) {
        groq.expect(once(), anything()).andRespond(withStatus(HttpStatus.valueOf(status)));

        assertUnavailableWithPause(Duration.ofSeconds(1));
    }

    @Test
    void saysThatATimeOutMayPass() {
        groq.expect(once(), anything()).andRespond(withException(new SocketTimeoutException("Read timed out")));

        assertUnavailableWithPause(Duration.ofSeconds(1));
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 864})
    void passesOnThePauseThatGroqAsksFor(int seconds) {
        groq.expect(once(), anything()).andRespond(tooManyRequests(String.valueOf(seconds)));

        assertUnavailableWithPause(Duration.ofSeconds(seconds));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "soon", "-1"})
    void suggestsNoPauseWhenGroqDoesNotNameOne(String retryAfter) {
        groq.expect(once(), anything()).andRespond(tooManyRequests(retryAfter));

        assertUnavailableWithPause(null);
    }

    /** A wrong key or a wrong question stays wrong, so asking again would only use up the limit. */
    @ParameterizedTest
    @ValueSource(ints = {400, 401, 403, 404, 413, 422})
    void saysThatARefusalWillNotPass(int status) {
        groq.expect(once(), anything()).andRespond(withStatus(HttpStatus.valueOf(status)));

        assertUnavailableWithPause(null)
                .withMessageContaining(String.valueOf(status))
                .withMessageNotContaining(KEY);
    }

    /** We did not find this in Groq's documentation. It is its real answer of 28 Dec 2026, when the output limit was too low. */
    @Test
    void reportsAnAnswerThatGroqThrewAwayAsUnusable() {
        groq.expect(once(), anything()).andRespond(badRequest("""
                        {
                          "error": {
                            "message": "Failed to generate JSON. Please adjust your prompt. See 'failed_generation' for more details.",
                            "type": "invalid_request_error",
                            "code": "json_validate_failed",
                            "failed_generation": "max completion tokens reached before generating a valid document"
                          }
                        }
                        """));

        assertThatExceptionOfType(UnusableReplyException.class).isThrownBy(() -> model.ask(QUESTION));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"error\": {\"code\": \"something_else\"}}", "{\"error\": {}}", "{}", "null", "not JSON"})
    void reportsEveryOtherBadRequestAsUnavailable(String body) {
        groq.expect(once(), anything()).andRespond(badRequest(body));

        assertUnavailable().withMessageContaining("400");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{\"choices\": []}", "{\"choices\": [{}]}", "{\"choices\": 5}", "not JSON"})
    void reportsAnAnswerItCannotRead(String body) {
        groq.expect(once(), anything()).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertUnavailable();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void sendsNothingWithoutAKey(String missingKey) {
        groq.expect(never(), anything());

        assertThatExceptionOfType(ModelUnavailableException.class)
                .isThrownBy(() -> modelWithKey(missingKey).ask(QUESTION))
                .withMessageContaining("key");
    }

    @Test
    void neverPrintsTheKey() {
        assertThat(settingsWithKey(KEY)).asString().doesNotContain(KEY).contains("test-model");
    }

    private ThrowableAssertAlternative<ModelUnavailableException> assertUnavailable() {
        return assertThatExceptionOfType(ModelUnavailableException.class).isThrownBy(() -> model.ask(QUESTION));
    }

    private ThrowableAssertAlternative<ModelUnavailableException> assertUnavailableWithPause(Duration pause) {
        return assertUnavailable()
                .satisfies(
                        failure -> assertThat(failure.pauseBeforeAskingAgain()).isEqualTo(Optional.ofNullable(pause)));
    }

    private GroqLanguageModel modelWithKey(String key) {
        return new GroqLanguageModel(http, settingsWithKey(key));
    }

    private static GroqProperties settingsWithKey(String key) {
        return new GroqProperties(key, GROQ, "test-model");
    }

    private static DefaultResponseCreator badRequest(String body) {
        return withStatus(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    private static DefaultResponseCreator tooManyRequests(String retryAfter) {
        DefaultResponseCreator response = withStatus(HttpStatus.TOO_MANY_REQUESTS);
        return retryAfter == null ? response : response.header(HttpHeaders.RETRY_AFTER, retryAfter);
    }

    /** The shape of the first real answer, with the parts we do not use left in to show that they do no harm. */
    private static String answer(String content, String finishReason) {
        return """
                {
                  "id": "chatcmpl-test",
                  "choices": [
                    {
                      "index": 0,
                      "message": { "role": "assistant", "content": %s, "reasoning": "Thinking..." },
                      "finish_reason": "%s"
                    }
                  ],
                  "usage": {
                    "prompt_tokens": 179,
                    "completion_tokens": 111,
                    "total_tokens": 290,
                    "completion_tokens_details": { "reasoning_tokens": 18 }
                  },
                  "x_groq": { "id": "req_test", "seed": 1 }
                }
                """.formatted(content, finishReason);
    }
}
