package io.github.hchauhandev.evolution.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class StageOutlineTests {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void refusesAMissingTitle(String title) {
        assertThatIllegalArgumentException().isThrownBy(() -> new StageOutline(title, List.of("Basics")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void refusesAStageWithoutAName(String name) {
        List<String> names = Arrays.asList("Basics", name);

        assertThatIllegalArgumentException().isThrownBy(() -> new StageOutline("Learn Spring Boot", names));
    }

    @Test
    void refusesAnOutlineWithoutStages() {
        assertThatIllegalArgumentException().isThrownBy(() -> new StageOutline("Learn Spring Boot", List.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> new StageOutline("Learn Spring Boot", null));
    }

    @Test
    void keepsItsOwnCopyOfTheNames() {
        List<String> names = new ArrayList<>(List.of("Basics"));
        StageOutline outline = new StageOutline("Learn Spring Boot", names);

        names.add("Added later");

        assertThat(outline.stageNames()).containsExactly("Basics");
    }
}
