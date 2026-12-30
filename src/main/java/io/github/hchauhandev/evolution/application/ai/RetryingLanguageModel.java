package io.github.hchauhandev.evolution.application.ai;

import java.time.Duration;
import java.util.function.Consumer;

/** Asks one more time after a failure that may pass by itself, if the pause before it is short. */
class RetryingLanguageModel implements LanguageModel {

    /** Somebody is looking at the page and waiting. At the provider's own daily limit the pause would be minutes. */
    private static final Duration LONGEST_PAUSE = Duration.ofSeconds(5);

    private final LanguageModel model;
    private final Consumer<Duration> pause;

    /** The pause is passed in so that a test does not have to wait. */
    RetryingLanguageModel(LanguageModel model, Consumer<Duration> pause) {
        this.model = model;
        this.pause = pause;
    }

    @Override
    public ModelReply ask(ModelRequest request) {
        try {
            return model.ask(request);
        } catch (ModelUnavailableException failure) {
            pause.accept(failure.pauseBeforeAskingAgain()
                    .filter(time -> time.compareTo(LONGEST_PAUSE) <= 0)
                    .orElseThrow(() -> failure));
        }
        return model.ask(request);
    }
}
