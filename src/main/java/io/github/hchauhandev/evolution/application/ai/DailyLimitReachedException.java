package io.github.hchauhandev.evolution.application.ai;

/** Nothing was asked, because the app has used up its questions for now. */
public class DailyLimitReachedException extends ModelUnavailableException {

    private static final long serialVersionUID = 1L;

    public DailyLimitReachedException(int dailyLimit) {
        super("The daily limit of " + dailyLimit + " questions to the model is reached");
    }
}
