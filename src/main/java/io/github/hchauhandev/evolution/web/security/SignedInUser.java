package io.github.hchauhandev.evolution.web.security;

import java.util.UUID;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

/**
 * Google's user, turned into ours.
 *
 * <p>This object is stored in the session, so a session outlives a deploy only while its fields stay the same.
 */
public class SignedInUser extends DefaultOidcUser {

    private static final long serialVersionUID = 1L;

    private final UUID userId;

    public SignedInUser(UUID userId, OidcIdToken idToken) {
        super(AuthorityUtils.createAuthorityList("ROLE_USER"), idToken);
        this.userId = userId;
    }

    public UUID userId() {
        return userId;
    }

    /** Our own id, so Google's never ends up in a log line or in the session table's name column. */
    @Override
    public String getName() {
        return userId.toString();
    }

    /** The parent compares Google's data only. Two sign-ins of one person are the same person here. */
    @Override
    public boolean equals(Object other) {
        return other instanceof SignedInUser that && userId.equals(that.userId);
    }

    @Override
    public int hashCode() {
        return userId.hashCode();
    }
}
