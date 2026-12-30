package io.github.hchauhandev.evolution.adapters.groq;

import io.github.hchauhandev.evolution.application.ai.LanguageModel;
import io.github.hchauhandev.evolution.application.ai.ModelReply;
import io.github.hchauhandev.evolution.application.ai.ModelRequest;
import io.github.hchauhandev.evolution.application.ai.ModelUnavailableException;
import io.github.hchauhandev.evolution.application.ai.UnusableReplyException;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Asks a model at Groq, and puts Groq's answers and failures in our own words. */
class GroqLanguageModel implements LanguageModel {

    /** For a time-out or a problem on Groq's side. Only a 429 says itself how long to wait. */
    private static final Duration USUAL_PAUSE = Duration.ofSeconds(1);

    private final RestClient groq;
    private final GroqProperties settings;

    GroqLanguageModel(RestClient.Builder http, GroqProperties settings) {
        this.groq = http.baseUrl(settings.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + settings.apiKey())
                .build();
        this.settings = settings;
    }

    @Override
    public ModelReply ask(ModelRequest request) {
        if (!settings.hasApiKey()) {
            throw new ModelUnavailableException("No Groq key is set, so nothing was asked");
        }
        GroqResponse response = send(GroqRequest.of(settings.model(), request));
        if (response == null || !response.isComplete()) {
            throw new ModelUnavailableException("Groq's answer is missing its message or its token counts");
        }
        return response.toModelReply();
    }

    private GroqResponse send(GroqRequest question) {
        try {
            return groq.post()
                    .uri("/chat/completions")
                    .body(question)
                    .retrieve()
                    .body(GroqResponse.class);
        } catch (RestClientException failure) {
            throw inOurWords(failure);
        }
    }

    /** Groq's own words stay in the cause: they can repeat part of what the person wrote. */
    private static RuntimeException inOurWords(RestClientException failure) {
        if (failure instanceof HttpClientErrorException.BadRequest refusal && saysTheAnswerDidNotFit(refusal)) {
            return new UnusableReplyException(
                    "The model's answer was cut off or did not fit the schema, so Groq did not send it", failure);
        }
        String whatHappened = failure instanceof RestClientResponseException refusal
                ? "Groq answered with status " + refusal.getStatusCode().value()
                : "Groq gave no answer that we can read";
        return new ModelUnavailableException(whatHappened, failure, pauseBeforeAskingAgain(failure));
    }

    private static boolean saysTheAnswerDidNotFit(HttpClientErrorException.BadRequest refusal) {
        try {
            GroqError error = refusal.getResponseBodyAs(GroqError.class);
            return error != null && error.meansTheAnswerDidNotFit();
        } catch (RestClientException unreadable) {
            return false;
        }
    }

    /** Null when asking again soon would not help: a wrong key or a wrong question stays wrong. */
    private static Duration pauseBeforeAskingAgain(RestClientException failure) {
        if (failure instanceof HttpClientErrorException.TooManyRequests tooManyRequests) {
            return pauseGroqAsksFor(tooManyRequests);
        }
        boolean mayPass = failure instanceof ResourceAccessException || failure instanceof HttpServerErrorException;
        return mayPass ? USUAL_PAUSE : null;
    }

    private static Duration pauseGroqAsksFor(RestClientResponseException failure) {
        HttpHeaders headers = failure.getResponseHeaders();
        String seconds = headers == null ? null : headers.getFirst(HttpHeaders.RETRY_AFTER);
        return seconds != null && seconds.matches("\\d{1,6}") ? Duration.ofSeconds(Long.parseLong(seconds)) : null;
    }
}
