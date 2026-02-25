package io.sagaforge.reliability;

import lombok.Builder;
import lombok.Value;

/**
 * Circuit breaker settings to avoid retry storms and protect downstream.
 * When open, requests fail fast until half-open probe.
 */
@Value
@Builder
public class CircuitBreakerConfig {

    int failureThreshold;
    long openDurationMs;
    int halfOpenSuccessCount;

    public static CircuitBreakerConfig defaults() {
        return CircuitBreakerConfig.builder()
                .failureThreshold(5)
                .openDurationMs(30_000)
                .halfOpenSuccessCount(2)
                .build();
    }
}
