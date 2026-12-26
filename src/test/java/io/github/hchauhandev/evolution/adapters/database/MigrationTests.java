package io.github.hchauhandev.evolution.adapters.database;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.TestDatabase;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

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
                .containsExactlyInAnyOrder("app_user", "plan", "flyway_schema_history");
    }

    @Test
    void runningTheMigrationsAgainChangesNothing() {
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }
}
