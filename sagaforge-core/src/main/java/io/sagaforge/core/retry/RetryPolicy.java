package io.sagaforge.core.retry;

/**
 * Abstraction for retry behavior (max attempts, backoff). Used by orchestrator
 * and reliability layer. Implementations may use exponential backoff, fixed delay, etc.
 */
public interface RetryPolicy {

    /**
     * Maximum number of attempts (including first try). Must be >= 1.
     */
    int getMaxAttempts();

    /**
     * Delay in milliseconds before the next attempt. attemptIndex is 0-based (0 = first retry).
     */
    long getDelayMs(int attemptIndex);

    /**
     * Whether the given exception is retryable.
     */
    boolean isRetryable(Throwable t);

    /**
     * Simple policy with exponential backoff.
     */
    static RetryPolicy exponential(int maxAttempts, long initialDelayMs, double multiplier) {
        return new RetryPolicy() {
            @Override
            public int getMaxAttempts() { return maxAttempts; }

            @Override
            public long getDelayMs(int attemptIndex) {
                return (long) (initialDelayMs * Math.pow(multiplier, attemptIndex));
            }

            @Override
            public boolean isRetryable(Throwable t) { return true; }
        };
    }
}
