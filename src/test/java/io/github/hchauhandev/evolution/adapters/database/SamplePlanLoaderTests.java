package io.github.hchauhandev.evolution.adapters.database;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.TestDatabase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@ActiveProfiles("local")
@Import(TestDatabase.class)
class SamplePlanLoaderTests {

    private final SamplePlanLoader loader;
    private final PlanRepository plans;

    @Autowired
    SamplePlanLoaderTests(SamplePlanLoader loader, PlanRepository plans) {
        this.loader = loader;
        this.plans = plans;
    }

    @Test
    void addsOnePlanHoweverOftenTheAppStarts() {
        loader.run(new DefaultApplicationArguments());

        assertThat(plans.findAll()).extracting(PlanEntity::getTitle).containsExactly("Learn the piano");
    }
}
