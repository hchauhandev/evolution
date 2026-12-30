package io.github.hchauhandev.evolution.application.ai;

import java.time.Duration;
import java.util.UUID;

/**
 * Stands before the provider. It lets a question through only when AI is switched on and the daily limit has room, and
 * it writes down every question that it lets through.
 *
 * <p>Two people who ask at the same moment can both get the last place. That is why the limit is set a little below the
 * provider's own.
 */
class GuardedLanguageModel implements LanguageModel {

    private final ModelProvider provider;
    private final ModelCallLog log;
    private final AiProperties settings;

    GuardedLanguageModel(ModelProvider provider, ModelCallLog log, AiProperties settings) {
        this.provider = provider;
        this.log = log;
        this.settings = settings;
    }

    @Override
    public ModelReply ask(ModelRequest request) {
        if (!settings.enabled()) {
            throw new AiSwitchedOffException();
        }
        if (log.callsInTheLast24Hours() >= settings.dailyLimit()) {
            throw new DailyLimitReachedException(settings.dailyLimit());
        }
        UUID callId = log.started(provider.modelName(), request.promptVersion());
        long startedAt = System.nanoTime();
        ModelReply reply;
        try {
            reply = provider.model().ask(request);
        } catch (RuntimeException failure) {
            log.failed(callId, failure, timeSince(startedAt));
            throw failure;
        }
        log.answered(callId, reply, timeSince(startedAt));
        return reply;
    }

    private static Duration timeSince(long startedAt) {
        return Duration.ofNanos(System.nanoTime() - startedAt);
    }
}
