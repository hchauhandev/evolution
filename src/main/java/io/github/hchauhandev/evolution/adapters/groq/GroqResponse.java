package io.github.hchauhandev.evolution.adapters.groq;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hchauhandev.evolution.application.ai.ModelReply;
import io.github.hchauhandev.evolution.application.ai.StopReason;
import java.util.List;

/** The parts of Groq's answer that we use. */
record GroqResponse(
        List<Choice> choices,
        Usage usage,
        @JsonProperty("x_groq") Metadata metadata) {

    /** The request id may be missing, because it is only for tracing. */
    boolean isComplete() {
        return choices != null && !choices.isEmpty() && choices.get(0).message() != null && usage != null;
    }

    ModelReply toModelReply() {
        Choice answer = choices.get(0);
        return new ModelReply(
                emptyWhenMissing(answer.message().content()),
                stopReason(answer.finishReason()),
                usage.promptTokens(),
                usage.completionTokens(),
                emptyWhenMissing(metadata == null ? null : metadata.id()));
    }

    private static StopReason stopReason(String groqsWord) {
        return switch (emptyWhenMissing(groqsWord)) {
            case "stop" -> StopReason.FINISHED;
            case "length" -> StopReason.CUT_OFF;
            default -> StopReason.OTHER;
        };
    }

    private static String emptyWhenMissing(String text) {
        return text == null ? "" : text;
    }

    record Choice(
            Message message, @JsonProperty("finish_reason") String finishReason) {}

    record Message(String content) {}

    record Usage(
            @JsonProperty("prompt_tokens") int promptTokens,
            @JsonProperty("completion_tokens") int completionTokens) {}

    record Metadata(String id) {}
}
