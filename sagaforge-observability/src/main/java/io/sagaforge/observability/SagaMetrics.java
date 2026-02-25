package io.sagaforge.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

/**
 * Micrometer-compatible metrics for saga execution: started, completed, compensated, failed.
 */
public class SagaMetrics {

    private final Counter started;
    private final Counter completed;
    private final Counter compensated;
    private final Counter failed;
    private final Timer duration;

    public SagaMetrics(MeterRegistry registry) {
        started = registry.counter("sagaforge.saga.started", "outcome", "started");
        completed = registry.counter("sagaforge.saga.completed", "outcome", "completed");
        compensated = registry.counter("sagaforge.saga.compensated", "outcome", "compensated");
        failed = registry.counter("sagaforge.saga.failed", "outcome", "failed");
        duration = registry.timer("sagaforge.saga.duration");
    }

    public void sagaStarted(String sagaType) {
        started.increment();
    }

    public void sagaCompleted(String sagaType) {
        completed.increment();
    }

    public void sagaCompensated(String sagaType) {
        compensated.increment();
    }

    public void sagaFailed(String sagaType) {
        failed.increment();
    }

    public Timer.Sample startDuration() {
        return Timer.start();
    }

    public void recordDuration(Timer.Sample sample, String sagaType) {
        sample.stop(duration);
    }
}
