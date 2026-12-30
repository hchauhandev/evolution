package io.github.hchauhandev.evolution.application.ai;

/**
 * A model we can reach, with the name it has in our records.
 *
 * <p>Only the code that sets up the app needs this. Everything else asks {@link LanguageModel}, which keeps to the
 * off switch and the daily limit.
 */
public record ModelProvider(String modelName, LanguageModel model) {}
