package io.sagaforge.observability;

import io.sagaforge.storage.SagaStateStore;

import java.util.Optional;

/**
 * Optional API to expose saga status for dashboards and operators.
 * e.g. GET /saga/{id} returns current state. Implement in orchestrator or demo-app.
 */
public interface SagaStatusApi {

    /**
     * Return current status for a saga instance, if any.
     */
    Optional<SagaStatus> getStatus(String sagaId);

    record SagaStatus(String sagaId, String sagaType, String correlationId,
                      String currentStepId, String status, long updatedAtEpochMs) {}

    static SagaStatusApi fromStore(SagaStateStore store) {
        return sagaId -> store.load(sagaId)
                .map(s -> new SagaStatus(
                        s.sagaId(), s.sagaType(), s.correlationId(),
                        s.currentStepId(), s.status(), s.updatedAt().toEpochMilli()));
    }
}
