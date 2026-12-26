package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.adapters.database.AppUserRepository;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestDatabase.class)
class EvolutionApplicationTests {

    private final AppUserRepository users;

    @Autowired
    EvolutionApplicationTests(AppUserRepository users) {
        this.users = users;
    }

    @Test
    void startsWithoutAnySampleData() {
        assertThat(users.count()).isZero();
    }

    @Test
    void runsInUtcWhateverTheComputerIsSetTo() {
        assertThat(TimeZone.getDefault().getID()).isEqualTo("UTC");
    }
}
