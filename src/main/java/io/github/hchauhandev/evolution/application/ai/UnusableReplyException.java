package io.github.hchauhandev.evolution.application.ai;

/** The model answered, but the answer broke our rules. Asking again may give a good one. */
public class UnusableReplyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UnusableReplyException(String message) {
        super(message);
    }

    public UnusableReplyException(String message, Throwable cause) {
        super(message, cause);
    }
}
