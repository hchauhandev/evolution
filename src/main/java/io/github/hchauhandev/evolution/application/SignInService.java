package io.github.hchauhandev.evolution.application;

import io.github.hchauhandev.evolution.adapters.database.AppUserEntity;
import io.github.hchauhandev.evolution.adapters.database.AppUserRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Decides whether a person known to Google may come in, and which of our people they are. */
@Service
public class SignInService {

    private static final Logger log = LoggerFactory.getLogger(SignInService.class);

    private final AppUserRepository users;
    private final SignInProperties properties;

    public SignInService(AppUserRepository users, SignInProperties properties) {
        this.users = users;
        this.properties = properties;
        if (properties.allowsEverybody()) {
            log.warn("Everybody with a Google account can sign in, because the list of allowed addresses holds a *");
        }
    }

    /**
     * An unverified address is refused, because anybody could have typed it into a Google account.
     *
     * <p>The log says why somebody was refused, but not who: an address is personal data.
     */
    public boolean mayEnter(String email, boolean emailVerified) {
        if (!emailVerified) {
            log.info("Sign-in refused: Google has not verified the address");
            return false;
        }
        if (email == null || !properties.allows(email)) {
            log.info(
                    "Sign-in refused: the address is not one of the {} allowed addresses",
                    properties.allowedEmails().size());
            return false;
        }
        return true;
    }

    /** The first visit creates the person. */
    @Transactional
    public UUID personFor(String googleSubject) {
        users.registerIfNew(googleSubject);
        return users.findByGoogleSubject(googleSubject)
                .map(AppUserEntity::getId)
                .orElseThrow();
    }
}
