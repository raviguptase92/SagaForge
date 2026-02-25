package io.sagaforge.idempotency;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory idempotency store for demos. Not suitable for multi-instance deployment;
 * use Redis or DB-backed implementation for production.
 */
public class InMemoryIdempotencyService implements IdempotencyService {

    private final Map<String, ProcessedRecord> store = new ConcurrentHashMap<>();

    @Override
    public <T> IdempotentResult<T> executeOnce(String key, Duration ttl, IdempotentAction<T> supplier) {
        ProcessedRecord existing = store.get(key);
        if (existing != null) {
            @SuppressWarnings("unchecked")
            T restored = (T) deserialize(existing.responseSnapshot());
            return new IdempotentResult<>(true, restored);
        }
        try {
            T result = supplier.run();
            byte[] snapshot = serialize(result);
            store.put(key, new ProcessedRecord(key, snapshot, System.currentTimeMillis()));
            return new IdempotentResult<>(false, result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ProcessedRecord> getIfProcessed(String key) {
        return Optional.ofNullable(store.get(key));
    }

    private byte[] serialize(Object o) {
        if (o == null) return new byte[0];
        return o.toString().getBytes(); // simplified; use JSON in real impl
    }

    private Object deserialize(byte[] b) {
        if (b == null || b.length == 0) return null;
        return new String(b);
    }
}
