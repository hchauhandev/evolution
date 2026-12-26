package io.github.hchauhandev.evolution.adapters.database;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Every question about plans names the owner, so nobody can be given somebody else's plan by mistake. */
public interface PlanRepository extends JpaRepository<PlanEntity, UUID> {

    /** Oldest first, because the ids start with the time. */
    List<PlanEntity> findByOwnerIdOrderById(UUID ownerId);

    Optional<PlanEntity> findByIdAndOwnerId(UUID id, UUID ownerId);
}
