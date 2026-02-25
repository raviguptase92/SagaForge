package io.sagaforge.storage;

import java.time.Instant;
import java.util.Optional;

/**
 * Interface for persisting saga execution state. Enables recovery after failure
 * and supports stateless orchestrator nodes. See ADR-002 for persistence strategy.
 */
public interface SagaStateStore {

    /**
     * Save or update saga state. Overwrites existing state for same sagaId.
     */
    void save(SagaState state);

    /**
     * Load current state for a saga instance.
     */
    Optional<SagaState> load(String sagaId);

    /**
     * Mark saga as completed and optionally archive. Called when saga completes or ends.
     */
    void complete(String sagaId, boolean success);

    /**
     * Immutable snapshot of saga state at a point in time.
     */
    record SagaState(
            String sagaId,
            String sagaType,
            String correlationId,
            String currentStepId,
            int completedStepIndex,
            String status, // RUNNING, COMPENSATING, COMPLETED, FAILED
            byte[] serializedContext,
            Instant updatedAt
    ) {}
}
