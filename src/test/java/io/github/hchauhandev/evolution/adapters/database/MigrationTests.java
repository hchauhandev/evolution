package io.github.hchauhandev.evolution.adapters.database;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.TestDatabase;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** The container starts empty, so every table seen here was made while the app started. */
@DataJpaTest
@Import(TestDatabase.class)
class MigrationTests {

    private final Flyway flyway;
    private final JdbcTemplate jdbc;

    @Autowired
    MigrationTests(Flyway flyway, JdbcTemplate jdbc) {
        this.flyway = flyway;
        this.jdbc = jdbc;
    }

    @Test
    void emptyDatabaseGetsItsTables() {
        assertThat(jdbc.queryForList("select tablename from pg_tables where schemaname = 'public'", String.class))
                .containsExactlyInAnyOrder(
                        "app_user",
                        "plan",
                        "model_call",
                        "spring_session",
                        "spring_session_attributes",
                        "flyway_schema_history");
    }

    /** Rows from before sign-in exist in local databases. This runs in a schema of its own, on the same server. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void peopleAndPlansFromBeforeSignInAreKept() {
        FluentConfiguration older = Flyway.configure()
                .dataSource(jdbc.getDataSource())
                .schemas("before_sign_in")
                .locations("classpath:db/migration");
        older.target("1").load().migrate();
        jdbc.update("insert into before_sign_in.app_user default values");
        jdbc.update("insert into before_sign_in.app_user default values");
        jdbc.update("insert into before_sign_in.plan (owner_id, title, theme)"
                + " select id, 'Old plan', 'star' from before_sign_in.app_user");

        older.target("latest").load().migrate();

        assertThat(jdbc.queryForList(
                        "select google_subject from before_sign_in.app_user join before_sign_in.plan"
                                + " on plan.owner_id = app_user.id",
                        String.class))
                .hasSize(2)
                .allMatch(subject -> subject.startsWith("before-sign-in-"));
    }

    @Test
    void runningTheMigrationsAgainChangesNothing() {
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }
}
