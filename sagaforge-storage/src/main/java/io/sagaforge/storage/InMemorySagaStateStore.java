package io.sagaforge.storage;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation for demos and tests. Not durable.
 */
public class InMemorySagaStateStore implements SagaStateStore {

    private final Map<String, SagaState> store = new ConcurrentHashMap<>();

    @Override
    public void save(SagaState state) {
        store.put(state.sagaId(), state);
    }

    @Override
    public Optional<SagaState> load(String sagaId) {
        return Optional.ofNullable(store.get(sagaId));
    }

    @Override
    public void complete(String sagaId, boolean success) {
        store.computeIfPresent(sagaId, (id, s) ->
                new SagaState(
                        s.sagaId(), s.sagaType(), s.correlationId(),
                        s.currentStepId(), s.completedStepIndex(),
                        success ? "COMPLETED" : "FAILED",
                        s.serializedContext(), Instant.now()
                ));
    }
}
