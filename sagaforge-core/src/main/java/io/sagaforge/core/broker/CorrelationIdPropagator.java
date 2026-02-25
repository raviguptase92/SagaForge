package io.sagaforge.core.broker;

import java.util.Map;

/**
 * Propagates correlation ID (and optionally other tracing headers) into broker messages
 * and extracts them from incoming messages for context.
 */
public interface CorrelationIdPropagator {

    String CORRELATION_ID_HEADER = "X-Correlation-Id";
    String SAGA_ID_HEADER = "X-Saga-Id";
    String SAGA_TYPE_HEADER = "X-Saga-Type";

    /**
     * Inject current correlation/saga context into headers for outbound messages.
     */
    void inject(Map<String, String> headers);

    /**
     * Extract correlation ID from incoming message headers.
     */
    String extract(Map<String, String> headers);

    /**
     * Run the given action with correlation context set from headers (e.g. for async handler).
     */
    void runWithContext(Map<String, String> headers, Runnable action);
}
