package io.github.hchauhandev.evolution.adapters.groq;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRawValue;
import io.github.hchauhandev.evolution.application.ai.ModelRequest;
import java.util.List;

/** Our question in Groq's words: https://console.groq.com/docs/api-reference#chat-create */
record GroqRequest(
        String model,
        List<Message> messages,
        @JsonProperty("reasoning_effort") String reasoningEffort,
        @JsonProperty("max_completion_tokens") int maxCompletionTokens,
        @JsonProperty("response_format") ResponseFormat responseFormat) {

    /** Thinking counts as output, and "low" was enough for the first real call. The default is "medium". */
    private static final String REASONING_EFFORT = "low";

    static GroqRequest of(String model, ModelRequest request) {
        return new GroqRequest(
                model,
                List.of(new Message("system", request.instructions()), new Message("user", request.userInput())),
                REASONING_EFFORT,
                request.maxOutputTokens(),
                new ResponseFormat("json_schema", new JsonSchema("answer", true, request.answerSchema())));
    }

    record Message(String role, String content) {}

    record ResponseFormat(
            String type, @JsonProperty("json_schema") JsonSchema jsonSchema) {}

    /** The schema is already JSON, so it goes in as it is. Otherwise it would arrive as one long quoted text. */
    record JsonSchema(
            String name, boolean strict, @JsonRawValue String schema) {}
}
