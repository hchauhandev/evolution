package io.github.hchauhandev.evolution;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * A real PostgreSQL in a throwaway container, for tests that need a database.
 *
 * <p>Import it into the test class. The container replaces the connection settings, so tests never touch the
 * developer's own database. Keep the version equal to the one in compose.yaml.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabase {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:18");
    }
}
