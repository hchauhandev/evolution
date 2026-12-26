package io.github.hchauhandev.evolution.web;

import io.github.hchauhandev.evolution.application.PlanService;
import io.github.hchauhandev.evolution.application.PlanService.PlanSummary;
import io.github.hchauhandev.evolution.web.security.SignedInUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The owner always comes from the session. No address or body can name another person. */
@RestController
@RequestMapping("/api/plans")
class PlanController {

    private final PlanService service;

    PlanController(PlanService service) {
        this.service = service;
    }

    @GetMapping
    List<PlanSummary> plans(@AuthenticationPrincipal SignedInUser user) {
        return service.plansOf(user.userId());
    }

    @GetMapping("/{planId}")
    PlanSummary plan(@AuthenticationPrincipal SignedInUser user, @PathVariable UUID planId) {
        return service.planOf(user.userId(), planId);
    }

    @PostMapping
    ResponseEntity<PlanSummary> addPlan(
            @AuthenticationPrincipal SignedInUser user, @Valid @RequestBody NewPlan newPlan) {
        PlanSummary added = service.addPlan(user.userId(), newPlan.title());
        return ResponseEntity.created(URI.create("/api/plans/" + added.id())).body(added);
    }

    record NewPlan(@NotBlank @Size(max = 120) String title) {}
}
