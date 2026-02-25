package io.sagaforge.core.saga;

import io.sagaforge.core.context.ExecutionContext;

import java.util.List;

/**
 * Core interface for a Saga—a multi-step workflow with compensation support.
 * Sagas coordinate distributed steps across services via the broker.
 */
public interface Saga {

    /**
     * Unique saga type/name for routing and persistence.
     */
    String getSagaType();

    /**
     * Ordered list of steps. Execution follows this order; compensation runs in reverse.
     */
    List<Step> getSteps();

    /**
     * Optional timeout in milliseconds for the entire saga. Zero or negative means no timeout.
     */
    default long getTimeoutMs() {
        return 0;
    }

    /**
     * Called when saga is started. May enrich context.
     */
    default void onStarted(ExecutionContext context) {}

    /**
     * Called when saga completes successfully.
     */
    default void onCompleted(ExecutionContext context) {}

    /**
     * Called when saga is compensating (after a step failure).
     */
    default void onCompensating(ExecutionContext context) {}

    /**
     * Called when saga has fully compensated or aborted.
     */
    default void onEnded(ExecutionContext context) {}
}
