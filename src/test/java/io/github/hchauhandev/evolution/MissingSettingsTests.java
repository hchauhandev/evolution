package io.github.hchauhandev.evolution;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.mock.env.MockEnvironment;

/** An app that is missing a sign-in setting must not start, or the first sign-in would be where it shows. */
class MissingSettingsTests {

    /** Takes the real line from application.properties. The "training" profile starts without a database. */
    @ParameterizedTest
    @CsvSource({
        "spring.security.oauth2.client.registration.google.client-id, Client id",
        "spring.security.oauth2.client.registration.google.client-secret, client secret",
        "evolution.sign-in.allowed-emails, allowedEmails"
    })
    void appWithoutTheSettingDoesNotStart(String setting, String nameInTheMessage) throws IOException {
        String line = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"))
                .getProperty(setting);
        String valueWhenTheVariableIsNotSet = new MockEnvironment().resolvePlaceholders(line);
        SpringApplicationBuilder app = new SpringApplicationBuilder(EvolutionApplication.class).profiles("training");

        assertThatThrownBy(() -> app.run("--server.port=0", "--" + setting + "=" + valueWhenTheVariableIsNotSet)
                        .close())
                .hasStackTraceContaining(nameInTheMessage);
    }
}
