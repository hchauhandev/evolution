package io.github.hchauhandev.evolution.web.security;

import static io.github.hchauhandev.evolution.web.security.GoogleUserAdapter.NOT_INVITED;

import io.github.hchauhandev.evolution.application.SignInProperties;
import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.oauth2.client.autoconfigure.OAuth2ClientProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.util.Assert;
import org.springframework.web.servlet.HandlerExceptionResolver;

/** Everything is closed unless it is listed here as open. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SignInProperties.class)
class SecurityConfiguration {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfiguration.class);

    private static final String LANDING_PAGE = "/";

    private static final String[] OPEN_TO_EVERYBODY = {
        LANDING_PAGE, "/index.html", "/app.css", "/app.js", "/actuator/health", "/actuator/health/*"
    };

    /** Spring checks the client id itself, but not the secret. */
    SecurityConfiguration(OAuth2ClientProperties google) {
        google.getRegistration()
                .forEach((name, client) -> Assert.hasText(
                        client.getClientSecret(), "The client secret for signing in with " + name + " is missing."));
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            GoogleUserAdapter googleUsers,
            ClientRegistrationRepository registrations,
            SignInProperties properties,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) {
        return http.authorizeHttpRequests(requests -> requests
                        // An error page belongs to a request that was already checked.
                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()
                        .requestMatchers(OPEN_TO_EVERYBODY)
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2Login(login -> login.loginPage(LANDING_PAGE)
                        .authorizationEndpoint(
                                toGoogle -> toGoogle.authorizationRequestResolver(alwaysAskWhichAccount(registrations)))
                        .userInfoEndpoint(google -> google.oidcUserService(googleUsers))
                        .successHandler(staySignedIn(properties))
                        .failureHandler(backToTheLandingPage()))
                .logout(logout ->
                        logout.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                // Another website cannot read this app's cookie, so it cannot send the matching header.
                .csrf(csrf -> csrf.spa())
                // Refusals go through ApiExceptionHandler, so they look like every other error of the API.
                .exceptionHandling(refusals -> refusals.authenticationEntryPoint(
                                (request, response, ex) -> errors.resolveException(request, response, null, ex))
                        .accessDeniedHandler(
                                (request, response, ex) -> errors.resolveException(request, response, null, ex)))
                // It would create a session, and so a database row, for every refused visitor.
                .requestCache(RequestCacheConfigurer::disable)
                .build();
    }

    /**
     * Without this, Google sends the last account straight back. A person who was refused would then see nothing happen
     * on the next click, and could never pick another account.
     */
    private static OAuth2AuthorizationRequestResolver alwaysAskWhichAccount(
            ClientRegistrationRepository registrations) {
        var resolver = new DefaultOAuth2AuthorizationRequestResolver(registrations);
        resolver.setAuthorizationRequestCustomizer(
                request -> request.additionalParameters(parameters -> parameters.put("prompt", "select_account")));
        return resolver;
    }

    /** Only a finished sign-in gets the long session. One that is given up halfway is forgotten within the hour. */
    private static AuthenticationSuccessHandler staySignedIn(SignInProperties properties) {
        int seconds = Math.toIntExact(properties.staySignedInFor().toSeconds());
        return (request, response, authentication) -> {
            request.getSession().setMaxInactiveInterval(seconds);
            response.sendRedirect(LANDING_PAGE);
        };
    }

    private static AuthenticationFailureHandler backToTheLandingPage() {
        return (request, response, ex) -> {
            boolean notInvited = ex instanceof OAuth2AuthenticationException google
                    && NOT_INVITED.equals(google.getError().getErrorCode());
            if (!notInvited) {
                log.warn("A sign-in with Google did not finish", ex);
            }
            response.sendRedirect(LANDING_PAGE + "?sign-in=" + (notInvited ? "not-invited" : "failed"));
        };
    }
}
