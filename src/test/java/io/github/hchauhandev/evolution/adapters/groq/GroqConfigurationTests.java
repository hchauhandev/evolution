package io.github.hchauhandev.evolution.adapters.groq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import io.github.hchauhandev.evolution.application.ai.LanguageModel;
import io.github.hchauhandev.evolution.application.ai.ModelProvider;
import io.github.hchauhandev.evolution.application.ai.ModelRequest;
import io.github.hchauhandev.evolution.application.ai.ModelUnavailableException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.autoconfigure.HttpClientAutoConfiguration;
import org.springframework.boot.http.client.autoconfigure.imperative.ImperativeHttpClientAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** Starts only the part of the app that talks to Groq, with the real application.properties. */
class GroqConfigurationTests {

    private static final ModelRequest QUESTION = new ModelRequest("Split the goal.", "Learn", "{}", 100, "test-1");

    private final ApplicationContextRunner app = appWithOnlyGroq();

    static ApplicationContextRunner appWithOnlyGroq() {
        return new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withConfiguration(AutoConfigurations.of(
                        JacksonAutoConfiguration.class,
                        HttpClientAutoConfiguration.class,
                        ImperativeHttpClientAutoConfiguration.class,
                        RestClientAutoConfiguration.class))
                .withUserConfiguration(GroqConfiguration.class);
    }

    @Test
    void startsWithoutAKeyAndSaysSoWhenAsked() {
        app.run(context -> {
            LanguageModel model = context.getBean(ModelProvider.class).model();

            assertThatExceptionOfType(ModelUnavailableException.class)
                    .isThrownBy(() -> model.ask(QUESTION))
                    .withMessageContaining("No Groq key");
        });
    }

    /** A misspelled setting is ignored without a word, and the app would then wait without end. */
    @Test
    void hasATimeOutForConnectingAndForReading() {
        app.run(context -> {
            HttpClientSettings settings = context.getBean(HttpClientSettings.class);

            assertThat(settings.connectTimeout()).isEqualTo(Duration.ofSeconds(2));
            assertThat(settings.readTimeout()).isEqualTo(Duration.ofSeconds(20));
        });
    }

    @Test
    @Timeout(10)
    void stopsWaitingForAGroqThatNeverAnswers() throws IOException {
        // It lets the app connect, and then says nothing.
        try (ServerSocket silentServer = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            app.withPropertyValues(
                            "evolution.groq.api-key=test-key",
                            "evolution.groq.base-url=http://127.0.0.1:" + silentServer.getLocalPort(),
                            "spring.http.clients.read-timeout=200ms")
                    .run(context -> assertThatExceptionOfType(ModelUnavailableException.class)
                            .isThrownBy(() ->
                                    context.getBean(ModelProvider.class).model().ask(QUESTION))
                            .withMessageContaining("no answer"));
        }
    }
}
