package io.github.hchauhandev.evolution.application.ai;

/**
 * One question to a language model, in our own words and not in any provider's.
 *
 * @param instructions what we ask the model to do; written by us, never containing text typed by a user
 * @param userInput the text typed by the user; kept apart because it is untrusted and may try to give orders
 * @param answerSchema the JSON Schema the answer must follow, as JSON text
 * @param maxOutputTokens the most the model may write, including its thinking; a reply that reaches it is cut off
 * @param promptVersion which version of our instructions this is; for our own records, never sent to the model
 */
public record ModelRequest(
        String instructions, String userInput, String answerSchema, int maxOutputTokens, String promptVersion) {}
