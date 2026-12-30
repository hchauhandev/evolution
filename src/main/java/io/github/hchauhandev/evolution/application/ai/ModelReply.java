package io.github.hchauhandev.evolution.application.ai;

/**
 * What a language model sent back. It is a draft: nothing here has been checked, so the caller must judge it.
 *
 * @param text the answer as the model wrote it, not yet parsed; may be incomplete or empty
 * @param stopReason why the model stopped writing; look at this before parsing the text
 * @param inputTokens the size of what we sent
 * @param outputTokens the size of what the model wrote, including its thinking
 * @param requestId the provider's own id for this call, to trace it when something goes wrong; empty if it gave none
 */
public record ModelReply(String text, StopReason stopReason, int inputTokens, int outputTokens, String requestId) {}
