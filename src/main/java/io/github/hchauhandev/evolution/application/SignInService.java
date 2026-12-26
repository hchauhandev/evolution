package io.github.hchauhandev.evolution.application;

import io.github.hchauhandev.evolution.adapters.database.AppUserEntity;
import io.github.hchauhandev.evolution.adapters.database.AppUserRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Decides whether a person known to Google may come in, and which of our people they are. */
@Service
public class SignInService {

    private final AppUserRepository users;
    private final SignInProperties properties;

    public SignInService(AppUserRepository users, SignInProperties properties) {
        this.users = users;
        this.properties = properties;
    }

    /** An unverified address is refused, because anybody could have typed it into a Google account. */
    public boolean mayEnter(String email, boolean emailVerified) {
        return emailVerified && email != null && properties.allows(email);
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
