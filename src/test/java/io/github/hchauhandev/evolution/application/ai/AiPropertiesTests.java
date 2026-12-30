package io.github.hchauhandev.evolution.application.ai;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.mock.env.MockEnvironment;

class AiPropertiesTests {

    /** Reads the real lines of application.properties, as on a host where nobody has set anything. */
    @Test
    void aiIsOffUnlessASettingTurnsItOn() throws IOException {
        Properties lines = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
        MockEnvironment nothingIsSet = new MockEnvironment();
        MockEnvironment switchedOn = new MockEnvironment().withProperty("AI_ENABLED", "true");
        String enabled = lines.getProperty("evolution.ai.enabled");

        assertThat(nothingIsSet.resolvePlaceholders(enabled)).isEqualTo("false");
        assertThat(switchedOn.resolvePlaceholders(enabled)).isEqualTo("true");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "many"})
    void aLimitThatMakesNoSenseStopsTheApp(String dailyLimit) {
        appWith(dailyLimit).run(context -> assertThat(context).hasFailed());
    }

    @Test
    void aGoodLimitLetsTheAppStart() {
        appWith("80").run(context -> assertThat(context).hasNotFailed());
    }

    private static ApplicationContextRunner appWith(String dailyLimit) {
        return new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
                .withUserConfiguration(OnlyTheSettings.class)
                .withPropertyValues("evolution.ai.enabled=true", "evolution.ai.daily-limit=" + dailyLimit);
    }

    @EnableConfigurationProperties(AiProperties.class)
    static class OnlyTheSettings {}
}
