package io.github.hchauhandev.evolution.application.ai;

import java.time.Duration;
import java.util.Optional;

/** There is no answer from the model, or none that we can read. */
public class ModelUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Duration pauseBeforeAskingAgain;

    public ModelUnavailableException(String message) {
        this(message, null);
    }

    public ModelUnavailableException(String message, Throwable cause) {
        this(message, cause, null);
    }

    /** For a failure that may pass by itself after this pause. */
    public ModelUnavailableException(String message, Throwable cause, Duration pauseBeforeAskingAgain) {
        super(message, cause);
        this.pauseBeforeAskingAgain = pauseBeforeAskingAgain;
    }

    /** Empty when asking again soon would not help. */
    public Optional<Duration> pauseBeforeAskingAgain() {
        return Optional.ofNullable(pauseBeforeAskingAgain);
    }
}
