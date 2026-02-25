package io.sagaforge.reliability;

import java.time.Instant;
import java.util.Map;

/**
 * Audit log entry for failures (e.g. messages reaching 2nd DLQ, poison messages).
 * Supports observability and operator intervention. See reliability flow diagram.
 */
public interface FailureAuditLog {

    void log(String messageId, String sagaId, String correlationId, String reason,
             int attemptCount, Map<String, String> metadata);

    record Entry(String messageId, String sagaId, String correlationId, String reason,
                 int attemptCount, Map<String, String> metadata, Instant timestamp) {}
}
