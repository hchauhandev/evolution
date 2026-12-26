package io.github.hchauhandev.evolution;

import java.util.TimeZone;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Makes the app use UTC on every computer, before anything connects to the database.
 *
 * <p>Dates must not depend on the computer's own setting, and PostgreSQL refuses some older zone names that Java
 * reports, such as "Asia/Calcutta". It is registered in {@code META-INF/spring.factories} and not in {@code main},
 * because tests start the app without calling {@code main}.
 */
public class UtcTimeZoneInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }
}
