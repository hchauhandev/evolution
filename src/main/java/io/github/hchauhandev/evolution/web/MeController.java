package io.github.hchauhandev.evolution.web;

import io.github.hchauhandev.evolution.application.ai.AiProperties;
import io.github.hchauhandev.evolution.web.security.SignedInUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the page who is signed in, and whether to show what needs AI. */
@RestController
class MeController {

    private final AiProperties ai;

    MeController(AiProperties ai) {
        this.ai = ai;
    }

    @GetMapping("/api/me")
    Me me(@AuthenticationPrincipal SignedInUser user) {
        return new Me(user.getEmail(), ai.enabled());
    }

    record Me(String email, boolean aiEnabled) {}
}
