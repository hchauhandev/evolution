package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import io.github.hchauhandev.evolution.adapters.database.AppUserRepository;
import io.github.hchauhandev.evolution.application.ai.AiSwitchedOffException;
import io.github.hchauhandev.evolution.application.ai.StageOutlineService;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestDatabase.class)
class EvolutionApplicationTests {

    private final AppUserRepository users;
    private final StageOutlineService outlines;

    @Autowired
    EvolutionApplicationTests(AppUserRepository users, StageOutlineService outlines) {
        this.users = users;
        this.outlines = outlines;
    }

    @Test
    void startsWithoutAnySampleData() {
        assertThat(users.count()).isZero();
    }

    /** All the other tests of the whole app run like this too, so everything without AI works. */
    @Test
    void startsWithAiSwitchedOff() {
        assertThatExceptionOfType(AiSwitchedOffException.class)
                .isThrownBy(() -> outlines.outlineFor("Learn the piano", 7));
    }

    @Test
    void runsInUtcWhateverTheComputerIsSetTo() {
        assertThat(TimeZone.getDefault().getID()).isEqualTo("UTC");
    }
}
