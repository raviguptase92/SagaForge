package io.sagaforge.core.saga;

import io.sagaforge.core.context.ExecutionContext;

import java.util.Optional;

/**
 * A single step within a Saga. Steps are executed in order; each may produce
 * a command/event to the broker and wait for a response before proceeding.
 */
public interface Step {

    /**
     * Unique step id within the saga (e.g. "reserve-payment", "reserve-inventory").
     */
    String getStepId();

    /**
     * Human-readable name for logging and observability.
     */
    default String getDisplayName() {
        return getStepId();
    }

    /**
     * Execute the step. Implementation may publish to broker and return when response is received,
     * or perform local work. Context carries correlation ID and saga state.
     *
     * @return result payload to store in context for downstream steps (optional)
     */
    Object execute(ExecutionContext context) throws Exception;

    /**
     * Compensation for this step. Called in reverse order when a later step fails.
     * Must be idempotent where possible.
     */
    Optional<Compensation> getCompensation();

    /**
     * Optional timeout for this step only. Zero means use saga default or no timeout.
     */
    default long getStepTimeoutMs() {
        return 0;
    }
}
