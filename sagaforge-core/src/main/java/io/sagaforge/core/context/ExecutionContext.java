package io.sagaforge.core.context;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Execution context for a saga run. Carries correlation ID, saga/instance ids,
 * and step results for use by subsequent steps and compensations.
 */
public interface ExecutionContext {

    String getSagaId();

    String getSagaType();

    String getCorrelationId();

    void setCorrelationId(String correlationId);

    /**
     * Store a step result by step id for use by later steps or compensations.
     */
    void putStepResult(String stepId, Object result);

    Optional<Object> getStepResult(String stepId);

    Map<String, Object> getStepResults();

    /**
     * Arbitrary payload that initiated the saga (e.g. order creation request).
     */
    Object getPayload();

    void setPayload(Object payload);

    /**
     * Metadata for tracing and multi-tenant segregation.
     */
    void putMetadata(String key, String value);

    Optional<String> getMetadata(String key);

    Map<String, String> getMetadata();

    /**
     * Mutable implementation.
     */
    class Default implements ExecutionContext {
        private final String sagaId;
        private final String sagaType;
        private String correlationId;
        private Object payload;
        private final Map<String, Object> stepResults = new ConcurrentHashMap<>();
        private final Map<String, String> metadata = new ConcurrentHashMap<>();

        public Default(String sagaId, String sagaType, String correlationId, Object payload) {
            this.sagaId = sagaId;
            this.sagaType = sagaType;
            this.correlationId = correlationId;
            this.payload = payload;
        }

        @Override
        public String getSagaId() { return sagaId; }

        @Override
        public String getSagaType() { return sagaType; }

        @Override
        public String getCorrelationId() { return correlationId; }

        @Override
        public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

        @Override
        public void putStepResult(String stepId, Object result) { stepResults.put(stepId, result); }

        @Override
        public Optional<Object> getStepResult(String stepId) { return Optional.ofNullable(stepResults.get(stepId)); }

        @Override
        public Map<String, Object> getStepResults() { return Map.copyOf(stepResults); }

        @Override
        public Object getPayload() { return payload; }

        @Override
        public void setPayload(Object payload) { this.payload = payload; }

        @Override
        public void putMetadata(String key, String value) { metadata.put(key, value); }

        @Override
        public Optional<String> getMetadata(String key) { return Optional.ofNullable(metadata.get(key)); }

        @Override
        public Map<String, String> getMetadata() { return Map.copyOf(metadata); }
    }
}
