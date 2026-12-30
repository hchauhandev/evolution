package io.github.hchauhandev.evolution.application.ai;

/** Nothing was asked, because a setting keeps AI off. */
public class AiSwitchedOffException extends ModelUnavailableException {

    private static final long serialVersionUID = 1L;

    public AiSwitchedOffException() {
        super("AI is switched off");
    }
}
