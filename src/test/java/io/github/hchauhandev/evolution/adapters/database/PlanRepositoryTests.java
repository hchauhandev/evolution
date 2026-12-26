package io.github.hchauhandev.evolution.adapters.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import io.github.hchauhandev.evolution.TestDatabase;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/** The refusals use plain SQL, to prove that the database itself holds the rule and not only the Java code. */
@DataJpaTest
@Import(TestDatabase.class)
class PlanRepositoryTests {

    private static final String INSERT_PLAN =
            "insert into plan (owner_id, title, theme, highest_stage) values (?, 'Piano', 'star', ?)";

    private final AppUserRepository users;
    private final PlanRepository plans;
    private final TestEntityManager entityManager;
    private final JdbcTemplate jdbc;

    private UUID ownerId;

    @Autowired
    PlanRepositoryTests(
            AppUserRepository users, PlanRepository plans, TestEntityManager entityManager, JdbcTemplate jdbc) {
        this.users = users;
        this.plans = plans;
        this.entityManager = entityManager;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void saveAnOwner() {
        ownerId = users.saveAndFlush(new AppUserEntity("google-owner")).getId();
    }

    @Test
    void savedPlanReadsBackWithTheSameValues() {
        UUID planId = plans.save(new PlanEntity(ownerId, "Learn the piano", "star", 3))
                .getId();
        writeAndForget();

        PlanEntity found = plans.findById(planId).orElseThrow();

        assertThat(found.getOwnerId()).isEqualTo(ownerId);
        assertThat(found.getTitle()).isEqualTo("Learn the piano");
        assertThat(found.getTheme()).isEqualTo("star");
        assertThat(found.getHighestStage()).isEqualTo(3);
    }

    @Test
    void findsOnlyThePlansOfTheGivenOwner() {
        UUID otherOwnerId = users.save(new AppUserEntity("google-other")).getId();
        plans.save(new PlanEntity(ownerId, "Mine", "star", 1));
        plans.save(new PlanEntity(otherOwnerId, "Not mine", "star", 1));
        writeAndForget();

        assertThat(plans.findByOwnerIdOrderById(ownerId))
                .extracting(PlanEntity::getTitle)
                .containsExactly("Mine");
    }

    @Test
    void databaseAcceptsAPlanThatKeepsTheRules() {
        assertThat(jdbc.update(INSERT_PLAN, ownerId, 1)).isEqualTo(1);
    }

    @Test
    void databaseRefusesAPlanWithoutAnOwner() {
        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> jdbc.update(INSERT_PLAN, null, 1))
                .withMessageContaining("owner_id");
    }

    @Test
    void databaseRefusesAnOwnerWhoDoesNotExist() {
        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> jdbc.update(INSERT_PLAN, UUID.randomUUID(), 1))
                .withMessageContaining("owner_id");
    }

    @Test
    void databaseRefusesAStageBelowOne() {
        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> jdbc.update(INSERT_PLAN, ownerId, 0))
                .withMessageContaining("highest_stage");
    }

    @Test
    void databaseRefusesASecondPersonWithTheSameGoogleAccount() {
        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> jdbc.update("insert into app_user (google_subject) values ('google-owner')"))
                .withMessageContaining("app_user_google_subject_key");
    }

    /** Without this, Hibernate would hand back the object it still remembers and never ask the database. */
    private void writeAndForget() {
        entityManager.flush();
        entityManager.clear();
    }
}
