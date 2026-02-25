package io.sagaforge.orchestrator;

import io.sagaforge.core.context.ExecutionContext;
import io.sagaforge.core.saga.Saga;
import io.sagaforge.core.saga.Step;
import io.sagaforge.storage.SagaStateStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The brain: executes saga steps in sequence, persists state, triggers compensation on failure.
 * Stateless design: state is in SagaStateStore; multiple orchestrator nodes can run.
 * Listens to "start saga" events (integration is via broker in runtime).
 */
public class SagaOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestrator.class);

    private final SagaStateStore stateStore;
    private final SagaRegistry sagaRegistry;

    public SagaOrchestrator(SagaStateStore stateStore, SagaRegistry sagaRegistry) {
        this.stateStore = stateStore;
        this.sagaRegistry = sagaRegistry;
    }

    /**
     * Start a new saga instance. Called when a "start saga" event is received.
     *
     * @param sagaType      Type of saga (must be registered)
     * @param correlationId Optional correlation ID for tracing
     * @param payload       Initial payload (e.g. order request)
     * @return sagaId for tracking
     */
    public String startSaga(String sagaType, String correlationId, Object payload) {
        Saga saga = sagaRegistry.get(sagaType)
                .orElseThrow(() -> new IllegalArgumentException("Unknown saga type: " + sagaType));
        String sagaId = UUID.randomUUID().toString();
        String corrId = correlationId != null ? correlationId : UUID.randomUUID().toString();

        ExecutionContext context = new ExecutionContext.Default(sagaId, sagaType, corrId, payload);
        saga.onStarted(context);

        SagaStateStore.SagaState state = new SagaStateStore.SagaState(
                sagaId, sagaType, corrId, null, -1, "RUNNING", new byte[0], Instant.now());
        stateStore.save(state);

        log.info("Saga started sagaId={} sagaType={} correlationId={}", sagaId, sagaType, corrId);
        runNextSteps(saga, context, 0);
        return sagaId;
    }

    /**
     * Continue saga from current step (e.g. after receiving step response from broker).
     */
    public void handleStepResponse(String sagaId, String stepId, Object stepResult, boolean success) {
        Optional<SagaStateStore.SagaState> opt = stateStore.load(sagaId);
        if (opt.isEmpty()) {
            log.warn("Saga not found for step response sagaId={}", sagaId);
            return;
        }
        SagaStateStore.SagaState state = opt.get();
        Saga saga = sagaRegistry.get(state.sagaType()).orElseThrow();
        ExecutionContext context = restoreContext(state);
        if (!success) {
            triggerCompensation(saga, context, stepId);
            return;
        }
        context.putStepResult(stepId, stepResult);
        int nextIndex = state.completedStepIndex() + 1;
        SagaStateStore.SagaState updated = new SagaStateStore.SagaState(
                state.sagaId(), state.sagaType(), state.correlationId(), stepId, nextIndex - 1,
                "RUNNING", serializeContext(context), Instant.now());
        stateStore.save(updated);
        runNextSteps(saga, context, nextIndex);
    }

    private void runNextSteps(Saga saga, ExecutionContext context, int fromIndex) {
        List<Step> steps = saga.getSteps();
        if (fromIndex >= steps.size()) {
            saga.onCompleted(context);
            stateStore.complete(context.getSagaId(), true);
            return;
        }
        Step step = steps.get(fromIndex);
        try {
            Object result = step.execute(context);
            context.putStepResult(step.getStepId(), result);
            SagaStateStore.SagaState state = new SagaStateStore.SagaState(
                    context.getSagaId(), context.getSagaType(), context.getCorrelationId(),
                    step.getStepId(), fromIndex, "RUNNING", serializeContext(context), Instant.now());
            stateStore.save(state);
            runNextSteps(saga, context, fromIndex + 1);
        } catch (Exception e) {
            log.error("Step failed sagaId={} stepId={}", context.getSagaId(), step.getStepId(), e);
            triggerCompensation(saga, context, step.getStepId());
        }
    }

    private void triggerCompensation(Saga saga, ExecutionContext context, String failedStepId) {
        saga.onCompensating(context);
        List<Step> steps = saga.getSteps();
        int failedIndex = -1;
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getStepId().equals(failedStepId)) {
                failedIndex = i;
                break;
            }
        }
        for (int i = failedIndex - 1; i >= 0; i--) {
            Step step = steps.get(i);
            step.getCompensation().ifPresent(c -> {
                try {
                    c.compensate(context);
                } catch (Exception ex) {
                    log.error("Compensation failed sagaId={} stepId={}", context.getSagaId(), step.getStepId(), ex);
                }
            });
        }
        saga.onEnded(context);
        stateStore.complete(context.getSagaId(), false);
    }

    private ExecutionContext restoreContext(SagaStateStore.SagaState state) {
        ExecutionContext.Default ctx = new ExecutionContext.Default(
                state.sagaId(), state.sagaType(), state.correlationId(), null);
        // In real impl, deserialize serializedContext into step results and payload
        return ctx;
    }

    private byte[] serializeContext(ExecutionContext context) {
        return new byte[0]; // Placeholder: use JSON or similar
    }
}
