package io.github.hchauhandev.evolution.adapters.database;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

/** A row of {@code model_call}: one question to a language model. It is saved before the question is sent. */
@Entity
@Table(name = "model_call")
public class ModelCallEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    private String model;
    private String promptVersion;

    @Enumerated(EnumType.STRING)
    private ModelCallOutcome outcome;

    private Long durationMs;
    private Integer inputTokens;
    private Integer outputTokens;
    private String requestId;

    /** For Hibernate only, which creates the object first and fills it afterwards. */
    protected ModelCallEntity() {}

    public ModelCallEntity(String model, String promptVersion) {
        this.model = model;
        this.promptVersion = promptVersion;
        this.outcome = ModelCallOutcome.STARTED;
    }

    public void ended(ModelCallOutcome outcome, long durationMs) {
        this.outcome = outcome;
        this.durationMs = durationMs;
    }

    public void used(int inputTokens, int outputTokens, String requestId) {
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.requestId = requestId;
    }

    public UUID getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public ModelCallOutcome getOutcome() {
        return outcome;
    }

    /** Null while the model is still thinking. */
    public Long getDurationMs() {
        return durationMs;
    }

    /** Null when the provider did not tell, as after a failure. The same holds for the other two. */
    public Integer getInputTokens() {
        return inputTokens;
    }

    public Integer getOutputTokens() {
        return outputTokens;
    }

    public String getRequestId() {
        return requestId;
    }
}
