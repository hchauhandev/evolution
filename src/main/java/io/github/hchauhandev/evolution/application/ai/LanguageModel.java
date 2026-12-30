package io.github.hchauhandev.evolution.application.ai;

/**
 * A language model, whoever provides it.
 *
 * <p>The one that Spring hands out keeps to the off switch and the daily limit, and writes every question down.
 */
public interface LanguageModel {

    /**
     * Sends one question and waits for the answer.
     *
     * @throws ModelUnavailableException when there is no answer, for example after a time-out, or because AI is
     *     switched off or the daily limit is reached
     * @throws UnusableReplyException when the model wrote something, but the provider itself threw it away
     */
    ModelReply ask(ModelRequest request);
}
