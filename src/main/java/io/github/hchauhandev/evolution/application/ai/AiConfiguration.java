package io.github.hchauhandev.evolution.application.ai;

import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Puts the off switch, the records, the daily limit and the second try around whichever provider there is. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AiProperties.class)
class AiConfiguration {

    /** The retry is on the outside, so that a second try is counted and written down like the first. */
    @Bean
    LanguageModel languageModel(ModelProvider provider, ModelCallLog log, AiProperties settings) {
        return new RetryingLanguageModel(new GuardedLanguageModel(provider, log, settings), AiConfiguration::pause);
    }

    private static void pause(Duration time) {
        try {
            Thread.sleep(time.toMillis());
        } catch (InterruptedException e) {
            // The app is shutting down. Whoever runs this thread must still be able to see that.
            Thread.currentThread().interrupt();
            throw new ModelUnavailableException("Stopped while waiting to ask the model again", e);
        }
    }
}
