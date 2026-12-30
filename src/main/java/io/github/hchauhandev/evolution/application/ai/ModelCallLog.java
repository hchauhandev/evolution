package io.github.hchauhandev.evolution.application.ai;

import io.github.hchauhandev.evolution.adapters.database.ModelCallEntity;
import io.github.hchauhandev.evolution.adapters.database.ModelCallOutcome;
import io.github.hchauhandev.evolution.adapters.database.ModelCallRepository;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Writes down every question sent to a model.
 *
 * <p>Each step has a transaction of its own. So a row stays even when the caller's work is undone, and no database
 * connection is held while the model is thinking.
 */
@Component
@Transactional(propagation = Propagation.REQUIRES_NEW)
class ModelCallLog {

    private final ModelCallRepository calls;

    ModelCallLog(ModelCallRepository calls) {
        this.calls = calls;
    }

    public long callsInTheLast24Hours() {
        return calls.countInTheLast24Hours();
    }

    public UUID started(String modelName, String promptVersion) {
        return calls.save(new ModelCallEntity(modelName, promptVersion)).getId();
    }

    public void answered(UUID callId, ModelReply reply, Duration duration) {
        ModelCallEntity call = calls.findById(callId).orElseThrow();
        call.ended(outcomeOf(reply.stopReason()), duration.toMillis());
        call.used(reply.inputTokens(), reply.outputTokens(), reply.requestId());
    }

    public void failed(UUID callId, RuntimeException failure, Duration duration) {
        ModelCallOutcome outcome =
                failure instanceof UnusableReplyException ? ModelCallOutcome.UNUSABLE : ModelCallOutcome.UNAVAILABLE;
        calls.findById(callId).orElseThrow().ended(outcome, duration.toMillis());
    }

    private static ModelCallOutcome outcomeOf(StopReason stopReason) {
        return switch (stopReason) {
            case FINISHED -> ModelCallOutcome.FINISHED;
            case CUT_OFF -> ModelCallOutcome.CUT_OFF;
            case OTHER -> ModelCallOutcome.OTHER;
        };
    }
}
