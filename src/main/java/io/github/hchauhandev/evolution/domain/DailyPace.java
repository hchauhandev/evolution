package io.github.hchauhandev.evolution.domain;

/** How much work fits in one day. A pace below one minute cannot exist, because such a plan would never finish. */
public record DailyPace(int minutesPerDay) {

    public DailyPace {
        if (minutesPerDay < 1) {
            throw new IllegalArgumentException("minutesPerDay must be at least 1, but was " + minutesPerDay);
        }
    }

    /** The days of work left. Part of a day counts as a whole one. */
    public int daysFor(int minutesLeft) {
        if (minutesLeft < 0) {
            throw new IllegalArgumentException("minutesLeft must not be negative, but was " + minutesLeft);
        }
        int fullDays = minutesLeft / minutesPerDay;
        boolean partOfADayRemains = minutesLeft % minutesPerDay > 0;
        return partOfADayRemains ? fullDays + 1 : fullDays;
    }
}
