package io.github.hchauhandev.evolution.adapters.database;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AppUserRepository extends JpaRepository<AppUserEntity, UUID> {

    Optional<AppUserEntity> findByGoogleSubject(String googleSubject);

    /** Safe when the same person signs in twice at once: the database keeps one row and neither sign-in fails. */
    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    "insert into app_user (google_subject) values (:googleSubject) on conflict (google_subject) do nothing")
    void registerIfNew(String googleSubject);
}
