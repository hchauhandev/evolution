package io.github.hchauhandev.evolution.application;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Who may sign in, and for how long.
 *
 * <p>A list that is empty, or holds something that is not an address, stops the app at start. Otherwise a mistake in
 * the setting would look like a sign-in that never works.
 */
@Validated
@ConfigurationProperties("evolution.sign-in")
public record SignInProperties(
        @NotEmpty Set<@Email String> allowedEmails, @NotNull Duration staySignedInFor) {

    public SignInProperties {
        allowedEmails = Set.copyOf(allowedEmails == null ? Set.of() : normalized(allowedEmails));
    }

    boolean allows(String email) {
        return allowedEmails.contains(normalized(email));
    }

    private static Set<String> normalized(Set<String> emails) {
        return emails.stream()
                .map(SignInProperties::normalized)
                .filter(email -> !email.isEmpty())
                .collect(Collectors.toSet());
    }

    private static String normalized(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
