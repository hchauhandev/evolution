package io.github.hchauhandev.evolution.adapters.groq;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Where Groq is and which model answers. The key may be missing: then the app starts, but cannot ask anything. */
@Validated
@ConfigurationProperties("evolution.groq")
record GroqProperties(
        String apiKey, @NotNull URI baseUrl, @NotBlank String model) {

    GroqProperties {
        apiKey = apiKey == null ? "" : apiKey.strip();
    }

    boolean hasApiKey() {
        return !apiKey.isEmpty();
    }

    /** A record would print the key, and with it every log line that mentions these settings. */
    @Override
    public String toString() {
        return "GroqProperties[apiKey=" + (hasApiKey() ? "(hidden)" : "(missing)") + ", baseUrl=" + baseUrl + ", model="
                + model + "]";
    }
}
