package io.github.hchauhandev.evolution.adapters.database;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

/** A row of {@code app_user}: one person. */
@Entity
@Table(name = "app_user")
public class AppUserEntity {

    /** Version 7 ids start with the time, so new rows land next to each other in the index. */
    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    private String googleSubject;

    /** For Hibernate only, which creates the object first and fills it afterwards. */
    protected AppUserEntity() {}

    public AppUserEntity(String googleSubject) {
        this.googleSubject = googleSubject;
    }

    public UUID getId() {
        return id;
    }

    public String getGoogleSubject() {
        return googleSubject;
    }
}
