package io.github.hchauhandev.evolution.application;

import io.github.hchauhandev.evolution.domain.DailyPace;
import org.springframework.stereotype.Service;

/** Answers "how many more days of work is this?". */
@Service
public class DaysToGoService {

    public int daysToGo(int minutesLeft, int minutesPerDay) {
        return new DailyPace(minutesPerDay).daysFor(minutesLeft);
    }
}
