package io.sagaforge.idempotency;

import java.time.Duration;
import java.util.Optional;

/**
 * Protects from duplicate message processing. At-least-once delivery implies
 * we may see the same message twice; idempotency ensures semantic exactly-once.
 * See ADR-004.
 */
public interface IdempotencyService {

    /**
     * Try to claim this idempotency key. If already processed, returns existing result.
     *
     * @param key       Idempotency key (e.g. from header or hash of request)
     * @param ttl       How long to retain the key after completion
     * @param supplier  Action to run only if key was not seen before; result is stored
     * @return Result: either existing (duplicate) or from supplier (first time)
     */
    <T> IdempotentResult<T> executeOnce(String key, Duration ttl, IdempotentAction<T> supplier);

    /**
     * Check if key was already processed (optional fast path).
     */
    Optional<ProcessedRecord> getIfProcessed(String key);

    @FunctionalInterface
    interface IdempotentAction<T> {
        T run() throws Exception;
    }

    record IdempotentResult<T>(boolean duplicate, T result) {}

    record ProcessedRecord(String key, byte[] responseSnapshot, long completedAtMs) {}
}
