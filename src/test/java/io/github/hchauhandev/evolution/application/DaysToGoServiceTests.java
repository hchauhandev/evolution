package io.github.hchauhandev.evolution.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Created with "new": the service needs no Spring to be tested. */
class DaysToGoServiceTests {

    private final DaysToGoService service = new DaysToGoService();

    @Test
    void answersInWholeDaysAtTheGivenPace() {
        assertThat(service.daysToGo(541, 45)).isEqualTo(13);
    }
}
