package io.sagaforge.reliability;

import lombok.Builder;
import lombok.Value;

/**
 * Configurable retry and DLQ behavior. Aligns with the reliability flow:
 * primary queue → consumer → on failure → DLQ → Lambda/retry → max retries?
 * → yes: back to primary; no: 2nd DLQ for operators. See docs/images (SQS DLQ diagram).
 */
@Value
@Builder
public class RetryConfig {

    int maxRetries;
    long initialBackoffMs;
    double backoffMultiplier;
    long maxBackoffMs;

    /**
     * After this many failures, message is considered poison and sent to final DLQ.
     */
    int maxRetryThreshold;

    public static RetryConfig defaults() {
        return RetryConfig.builder()
                .maxRetries(5)
                .initialBackoffMs(1000)
                .backoffMultiplier(2.0)
                .maxBackoffMs(60_000)
                .maxRetryThreshold(5)
                .build();
    }
}
