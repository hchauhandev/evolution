package io.github.hchauhandev.evolution.application.ai;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Whether the app may ask a language model, and how often in any 24 hours, for all people together. */
@Validated
@ConfigurationProperties("evolution.ai")
public record AiProperties(boolean enabled, @Min(1) int dailyLimit) {}
