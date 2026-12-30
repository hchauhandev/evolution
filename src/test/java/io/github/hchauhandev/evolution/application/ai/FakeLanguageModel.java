package io.github.hchauhandev.evolution.application.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Stands in for a real provider: a test decides what "the model" says, and can then read what it was asked. */
public class FakeLanguageModel implements LanguageModel {

    private final List<Supplier<ModelReply>> prepared = new ArrayList<>();
    private final List<ModelRequest> receivedRequests = new ArrayList<>();

    /** Replies and failures are handed out in the order they were prepared. */
    public void willReply(ModelReply reply) {
        prepared.add(() -> reply);
    }

    public void willFail(RuntimeException failure) {
        prepared.add(() -> {
            throw failure;
        });
    }

    public List<ModelRequest> requests() {
        return List.copyOf(receivedRequests);
    }

    @Override
    public ModelReply ask(ModelRequest request) {
        receivedRequests.add(request);
        if (prepared.isEmpty()) {
            throw new IllegalStateException(
                    "The fake model was asked more often than the test prepared replies for: request number "
                            + receivedRequests.size());
        }
        return prepared.remove(0).get();
    }
}
