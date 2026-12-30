package io.github.hchauhandev.evolution.adapters.groq;

import io.github.hchauhandev.evolution.application.ai.ModelProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Makes Groq the provider of the app's language model. The rest of the app never sees its name. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(GroqProperties.class)
class GroqConfiguration {

    /** Spring's builder already holds the time-outs from application.properties. */
    @Bean
    ModelProvider groq(RestClient.Builder http, GroqProperties settings) {
        return new ModelProvider(settings.model(), new GroqLanguageModel(http, settings));
    }
}
