package io.sagaforge.core.saga;

import io.sagaforge.core.context.ExecutionContext;

/**
 * Compensation action for a Saga step. Executed when a subsequent step fails
 * to roll back work done by this step. Should be idempotent when possible.
 */
@FunctionalInterface
public interface Compensation {

    /**
     * Perform compensation using data from context (e.g. step results of completed steps).
     */
    void compensate(ExecutionContext context) throws Exception;
}
