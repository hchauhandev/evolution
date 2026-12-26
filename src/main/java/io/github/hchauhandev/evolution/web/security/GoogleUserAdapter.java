package io.github.hchauhandev.evolution.web.security;

import io.github.hchauhandev.evolution.application.SignInService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

/**
 * Runs after Spring has checked Google's identity token, and turns it into one of our people.
 *
 * <p>The token already holds the id and the email address, so Google is not asked a second time.
 */
@Component
class GoogleUserAdapter implements OAuth2UserService<OidcUserRequest, OidcUser> {

    static final String NOT_INVITED = "not_invited";

    private final SignInService signIn;

    GoogleUserAdapter(SignInService signIn) {
        this.signIn = signIn;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) {
        OidcIdToken token = request.getIdToken();
        if (!signIn.mayEnter(token.getEmail(), Boolean.TRUE.equals(token.getEmailVerified()))) {
            throw new OAuth2AuthenticationException(new OAuth2Error(NOT_INVITED));
        }
        return new SignedInUser(signIn.personFor(token.getSubject()), token);
    }
}
