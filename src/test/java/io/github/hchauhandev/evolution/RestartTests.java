package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hchauhandev.evolution.application.PlanService;
import io.github.hchauhandev.evolution.application.SignInService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Starts the whole app twice on one database, as a developer or a hosting platform does. */
class RestartTests {

    @Test
    void secondStartChangesNothingInTheDatabase() {
        try (PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")) {
            postgres.start();

            DatabaseContent beforeTheRestart;
            try (RunningApp app = RunningApp.on(postgres)) {
                app.bean(PlanService.class)
                        .addPlan(app.bean(SignInService.class).personFor("google-ada"), "Learn the piano");
                beforeTheRestart = read(app);
            }
            DatabaseContent afterTheRestart;
            try (RunningApp app = RunningApp.on(postgres)) {
                afterTheRestart = read(app);
            }

            assertThat(beforeTheRestart.migrations()).isNotEmpty();
            assertThat(beforeTheRestart.plans()).hasSize(1);
            assertThat(afterTheRestart).isEqualTo(beforeTheRestart);
        }
    }

    private static DatabaseContent read(RunningApp app) {
        JdbcTemplate jdbc = app.bean(JdbcTemplate.class);
        return new DatabaseContent(
                jdbc.queryForList("select table_name, column_name, data_type, is_nullable, column_default"
                        + " from information_schema.columns where table_schema = 'public'"
                        + " order by table_name, ordinal_position"),
                jdbc.queryForList("select * from flyway_schema_history order by installed_rank"),
                jdbc.queryForList("select * from app_user order by id"),
                jdbc.queryForList("select * from plan order by id"));
    }

    private record DatabaseContent(
            List<Map<String, Object>> columns,
            List<Map<String, Object>> migrations,
            List<Map<String, Object>> users,
            List<Map<String, Object>> plans) {}
}
