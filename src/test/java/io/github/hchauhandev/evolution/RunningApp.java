package io.github.hchauhandev.evolution;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The whole app on a free port, for tests that must stop it and start it again. */
final class RunningApp implements AutoCloseable {

    private final ConfigurableApplicationContext context;

    private RunningApp(ConfigurableApplicationContext context) {
        this.context = context;
    }

    static RunningApp on(PostgreSQLContainer postgres, String... settings) {
        List<String> arguments = new ArrayList<>(List.of(settings));
        arguments.add("--server.port=0");
        arguments.add("--spring.datasource.url=" + postgres.getJdbcUrl());
        arguments.add("--spring.datasource.username=" + postgres.getUsername());
        arguments.add("--spring.datasource.password=" + postgres.getPassword());
        return new RunningApp(
                new SpringApplicationBuilder(EvolutionApplication.class).run(arguments.toArray(String[]::new)));
    }

    String address() {
        return "http://localhost:" + context.getEnvironment().getRequiredProperty("local.server.port");
    }

    <T> T bean(Class<T> type) {
        return context.getBean(type);
    }

    @Override
    public void close() {
        context.close();
    }
}
