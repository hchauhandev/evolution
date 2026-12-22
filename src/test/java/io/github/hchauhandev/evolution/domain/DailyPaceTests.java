package io.github.hchauhandev.evolution.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DailyPaceTests {

    @ParameterizedTest(name = "{0} minutes left at {1} a day is {2} days")
    @CsvSource({
        "540, 45, 12",
        // Part of a day still needs a day.
        "541, 45, 13",
        "10, 45, 1",
        // A finished plan has nothing to go.
        "0, 45, 0",
        // Adding before dividing would overflow an int here.
        "2147483647, 2, 1073741824",
    })
    void countsPartOfADayAsAWholeDay(int minutesLeft, int minutesPerDay, int expectedDays) {
        assertThat(new DailyPace(minutesPerDay).daysFor(minutesLeft)).isEqualTo(expectedDays);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5})
    void refusesAPaceThatWouldNeverFinish(int minutesPerDay) {
        assertThatIllegalArgumentException().isThrownBy(() -> new DailyPace(minutesPerDay));
    }

    @Test
    void refusesNegativeWork() {
        DailyPace pace = new DailyPace(45);

        assertThatIllegalArgumentException().isThrownBy(() -> pace.daysFor(-1));
    }
}
