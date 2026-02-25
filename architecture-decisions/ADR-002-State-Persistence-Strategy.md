# ADR-002: State Persistence Strategy

## Status

Accepted.

## Context

The orchestrator must remember saga progress so that:

1. After a crash or restart, execution can resume from the last completed step.
2. Multiple orchestrator instances can run (horizontal scaling) without losing or duplicating work.
3. Operators can inspect and, if needed, intervene on stuck or failed sagas.

We need a persistence strategy that supports these without over-engineering.

## Decision

We use **explicit saga state persistence** in a **dedicated store** (RDBMS-first, with in-memory for demo), rather than event-sourcing the saga as the primary state model.

### State model

- **SagaState**: `sagaId`, `sagaType`, `correlationId`, `currentStepId`, `completedStepIndex`, `status` (RUNNING, COMPENSATING, COMPLETED, FAILED), serialized context (step results, payload), `updatedAt`.
- State is **overwritten** on each step completion (current state snapshot), not appended as events.
- Interface: `SagaStateStore` in `sagaforge-storage`. Implementations: in-memory (demo), JDBC/PostgreSQL (production).

### Why RDBMS over event-store for saga state?

1. **Simplicity**: For "what step are we on and what have we completed?" a single row per saga is sufficient. No need to replay an event log for every decision.
2. **Locking and scaling**: RDBMS supports row-level locking (e.g. `SELECT ... FOR UPDATE`) so multiple orchestrator nodes can claim work without double-execution. Event-sourcing would require a separate mechanism to assign saga instances to workers.
3. **Operational familiarity**: Teams already run PostgreSQL; no new infrastructure for saga state.
4. **Trade-off**: We sacrifice a full audit trail of every state change in the store itself. Audit and tracing are addressed by **observability** (correlation IDs, metrics, optional event lifecycle logging), not by making the state store an event log.

### Event sourcing

Event sourcing remains valuable for **domain** aggregates (e.g. Order, Payment). SagaForge does not prescribe that; the **saga coordinator state** is stored as above. Domain events can still be published by services for their own event-sourced models.

## Consequences

- `sagaforge-storage` provides `SagaStateStore` with JDBC and in-memory implementations.
- Schema design: one table (e.g. `saga_state`) with columns for saga id, type, correlation id, current step, completed step index, status, serialized context (JSON or BLOB), updated_at. Optional: partitioning by saga_type or updated_at for very high volume.
- Orchestrator loads state by `sagaId`, updates it after each step, and marks COMPLETED/FAILED at end.

## References

- Module: `sagaforge-storage`.
- [Create Order Saga](../docs/images/image2.png) — orchestrator persists state between "create order" and "approve order" after reply.
