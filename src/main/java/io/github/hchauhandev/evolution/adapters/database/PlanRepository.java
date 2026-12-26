package io.github.hchauhandev.evolution.adapters.database;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<PlanEntity, UUID> {

    List<PlanEntity> findByOwnerId(UUID ownerId);
}
