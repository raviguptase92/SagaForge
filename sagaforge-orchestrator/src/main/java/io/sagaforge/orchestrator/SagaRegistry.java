package io.sagaforge.orchestrator;

import io.sagaforge.core.saga.Saga;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of saga types. Orchestrator looks up saga by type from "start saga" events.
 */
public class SagaRegistry {

    private final Map<String, Saga> sagas = new ConcurrentHashMap<>();

    public void register(Saga saga) {
        sagas.put(saga.getSagaType(), saga);
    }

    public Optional<Saga> get(String sagaType) {
        return Optional.ofNullable(sagas.get(sagaType));
    }
}
