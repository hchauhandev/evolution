package io.github.hchauhandev.evolution.adapters.database;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

/** A row of {@code plan}. The owner is kept as an id, because nothing yet needs the owner's row with the plan. */
@Entity
@Table(name = "plan")
public class PlanEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    private UUID ownerId;
    private String title;
    private String theme;
    private int highestStage;

    /** For Hibernate only, which creates the object first and fills it afterwards. */
    protected PlanEntity() {}

    public PlanEntity(UUID ownerId, String title, String theme, int highestStage) {
        this.ownerId = ownerId;
        this.title = title;
        this.theme = theme;
        this.highestStage = highestStage;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getTitle() {
        return title;
    }

    public String getTheme() {
        return theme;
    }

    public int getHighestStage() {
        return highestStage;
    }
}
