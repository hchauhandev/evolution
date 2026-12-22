package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EvolutionApplicationTests {

    @Test
    void contextLoads() {}

    @Test
    void runsInUtcWhateverTheComputerIsSetTo() {
        assertThat(TimeZone.getDefault().getID()).isEqualTo("UTC");
    }
}
