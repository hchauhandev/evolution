package io.github.hchauhandev.evolution.adapters.database;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ModelCallRepository extends JpaRepository<ModelCallEntity, UUID> {

    /** The database's clock wrote the times, so it is also the one that compares them. */
    @Query(nativeQuery = true, value = "select count(*) from model_call where created_at > now() - interval '24 hours'")
    long countInTheLast24Hours();
}
