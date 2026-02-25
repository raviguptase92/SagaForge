# ADR-001: Orchestration vs Choreography

## Status

Accepted.

## Context

Distributed transactions across microservices require a coordination model. Two dominant patterns are:

- **Choreography**: Each service reacts to events and publishes new events; no central coordinator. Decoupled but hard to reason about and debug.
- **Orchestration**: A central orchestrator (the saga coordinator) drives the workflow, sending commands and waiting for responses.

SagaForge must choose one as the primary model to optimize the framework for production-grade reliability and observability.

## Decision

We adopt **orchestration** as the primary pattern for saga execution in SagaForge.

### Rationale

1. **Single place for state**: Saga state (current step, completed steps, payload) lives in one place (orchestrator + persistence), making recovery and visibility straightforward.
2. **Explicit flow**: The saga definition (steps, order, compensation) is explicit in code and configuration, not scattered across services. This aligns with "failure-first thinking"—we can reason about partial failure and compensation in one place.
3. **Easier observability**: Correlation IDs, saga status API, and metrics naturally center on the orchestrator. A dashboard can show "this saga is at step X" without inferring from event streams.
4. **Timeout and retry control**: The orchestrator can enforce step timeouts and trigger compensation consistently, rather than relying on each service to implement timeouts and compensating events.

Choreography remains a valid pattern for simpler, event-only flows; SagaForge does not preclude services from publishing domain events. The framework, however, is built around an **orchestrator** that executes a **saga** (ordered steps + compensation).

## Consequences

- All saga execution flows through `SagaOrchestrator` (orchestrator module).
- Services that participate in a saga do so by responding to commands/requests from the orchestrator (or via the message broker), not by only reacting to domain events.
- The [Create Order Saga orchestration diagram](../docs/images/image2.png) illustrates this: Order Service hosts the "Create Order Saga" orchestrator; it sends a Reserve Credit Command to the broker and waits on the "Create Order Saga Reply" channel.

## References

- [High-level architecture: Event Broker and microservices](../docs/images/image1.png) — event-driven context in which the orchestrator sits.
- SagaForge modules: `sagaforge-orchestrator`, `sagaforge-core` (Saga/Step interfaces).
