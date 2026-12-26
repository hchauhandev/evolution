package io.github.hchauhandev.evolution.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

/** The guest list. No database is needed to decide who may enter. */
class SignInServiceTests {

    private final SignInService service = new SignInService(
            null, new SignInProperties(Set.of(" Ada@Example.com", "grace@example.com"), Duration.ofDays(30)));

    @ParameterizedTest
    @ValueSource(strings = {"ada@example.com", "ADA@example.com", "grace@example.com"})
    void letsAnAllowedAddressIn(String email) {
        assertThat(service.mayEnter(email, true)).isTrue();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "eve@example.com", "ada@example.com.evil.com", "ada"})
    void refusesAnyOtherAddress(String email) {
        assertThat(service.mayEnter(email, true)).isFalse();
    }

    @Test
    void refusesAnAddressThatGoogleHasNotVerified() {
        assertThat(service.mayEnter("ada@example.com", false)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " , "})
    void emptyGuestListStopsTheApp(String allowedEmails) {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
                .withUserConfiguration(OnlyTheSettings.class)
                .withPropertyValues(
                        "evolution.sign-in.allowed-emails=" + allowedEmails, "evolution.sign-in.stay-signed-in-for=30d")
                .run(context -> assertThat(context).hasFailed());
    }

    @EnableConfigurationProperties(SignInProperties.class)
    static class OnlyTheSettings {}
}
