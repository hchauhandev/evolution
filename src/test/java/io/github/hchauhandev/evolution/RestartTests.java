package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Starts the whole app twice on one database, as a developer or a hosting platform does. */
class RestartTests {

    @Test
    void secondStartChangesNothingInTheDatabase() {
        try (PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")) {
            postgres.start();

            DatabaseContent afterFirstStart = startAppAndReadDatabase(postgres);
            DatabaseContent afterSecondStart = startAppAndReadDatabase(postgres);

            assertThat(afterFirstStart.migrations()).hasSize(1);
            assertThat(afterFirstStart.plans())
                    .singleElement()
                    .extracting(plan -> plan.get("title"))
                    .isEqualTo("Learn the piano");
            assertThat(afterSecondStart).isEqualTo(afterFirstStart);
        }
    }

    /** Uses the "local" profile, so the sample plan has a chance to be added twice. */
    private static DatabaseContent startAppAndReadDatabase(PostgreSQLContainer postgres) {
        try (ConfigurableApplicationContext app = new SpringApplicationBuilder(EvolutionApplication.class)
                .web(WebApplicationType.NONE)
                .profiles("local")
                .run(
                        "--spring.datasource.url=" + postgres.getJdbcUrl(),
                        "--spring.datasource.username=" + postgres.getUsername(),
                        "--spring.datasource.password=" + postgres.getPassword())) {
            JdbcTemplate jdbc = app.getBean(JdbcTemplate.class);
            return new DatabaseContent(
                    jdbc.queryForList("select table_name, column_name, data_type, is_nullable, column_default"
                            + " from information_schema.columns where table_schema = 'public'"
                            + " order by table_name, ordinal_position"),
                    jdbc.queryForList("select * from flyway_schema_history order by installed_rank"),
                    jdbc.queryForList("select * from app_user order by id"),
                    jdbc.queryForList("select * from plan order by id"));
        }
    }

    private record DatabaseContent(
            List<Map<String, Object>> columns,
            List<Map<String, Object>> migrations,
            List<Map<String, Object>> users,
            List<Map<String, Object>> plans) {}
}
