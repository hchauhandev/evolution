package io.github.hchauhandev.evolution.application;

import io.github.hchauhandev.evolution.adapters.database.PlanEntity;
import io.github.hchauhandev.evolution.adapters.database.PlanRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Reads and adds the plans of one person. Every method takes the owner, who comes from the session. */
@Service
public class PlanService {

    /** Until a person can choose a theme, every plan follows a star. */
    private static final String FIRST_THEME = "star";

    private static final int FIRST_STAGE = 1;

    private final PlanRepository plans;

    public PlanService(PlanRepository plans) {
        this.plans = plans;
    }

    public List<PlanSummary> plansOf(UUID ownerId) {
        return plans.findByOwnerIdOrderById(ownerId).stream()
                .map(PlanService::summaryOf)
                .toList();
    }

    /** Somebody else's plan is reported as missing, so the reply does not reveal that it exists. */
    public PlanSummary planOf(UUID ownerId, UUID planId) {
        return plans.findByIdAndOwnerId(planId, ownerId)
                .map(PlanService::summaryOf)
                .orElseThrow(PlanNotFoundException::new);
    }

    public PlanSummary addPlan(UUID ownerId, String title) {
        return summaryOf(plans.save(new PlanEntity(ownerId, title.strip(), FIRST_THEME, FIRST_STAGE)));
    }

    private static PlanSummary summaryOf(PlanEntity plan) {
        return new PlanSummary(plan.getId(), plan.getTitle());
    }

    public record PlanSummary(UUID id, String title) {}
}
