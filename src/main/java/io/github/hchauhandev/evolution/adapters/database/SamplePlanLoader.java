package io.github.hchauhandev.evolution.adapters.database;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gives a developer one plan to look at, in an empty local database.
 *
 * <p>It runs only under the "local" profile, so a deployed app never gets a made-up user.
 */
@Component
@Profile("local")
class SamplePlanLoader implements ApplicationRunner {

    private final AppUserRepository users;
    private final PlanRepository plans;

    SamplePlanLoader(AppUserRepository users, PlanRepository plans) {
        this.users = users;
        this.plans = plans;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        AppUserEntity owner = users.save(new AppUserEntity());
        plans.save(new PlanEntity(owner.getId(), "Learn the piano", "star", 1));
    }
}
