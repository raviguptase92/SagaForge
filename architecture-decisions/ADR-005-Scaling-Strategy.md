# ADR-005: Scaling Strategy

## Status

Accepted.

## Context

SagaForge must support **horizontal scaling** of orchestrator nodes and **stateless** design where possible, while avoiding double-processing and handling **Kafka partitioning** and **concurrency** correctly.

## Decision

### Stateless orchestrator design

- Orchestrator nodes do **not** keep saga state in memory for the long term. All durable state is in **SagaStateStore** (e.g. PostgreSQL). Any node can load state by `sagaId` and continue execution.
- In-flight execution is naturally tied to a single node while it processes a given saga step; after persisting updated state (or publishing the next command), the next event (e.g. step response) may be handled by a different consumer instance. That is acceptable because state is in the store.

### Horizontal scaling of orchestrator nodes

- **Kafka**: "Start saga" and "step response" events are consumed by a consumer group. Multiple instances in the same group share partitions; each partition is processed by one consumer. Scaling is achieved by adding more instances (up to number of partitions) or by increasing partitions for the relevant topics.
- **Database locking**: When an orchestrator loads a saga to process the next step, it should **claim** the saga (e.g. `SELECT ... FOR UPDATE SKIP LOCKED` or optimistic locking with version column) so that two nodes do not both run the next step. We recommend:
  - Load state by `sagaId`.
  - Update state only after successfully executing a step (or after deciding to compensate).
  - Use row-level lock or version check to prevent concurrent updates. If lock cannot be acquired, skip and let another consumer or a retry pick it up.

### Partitioning strategy in Kafka

- **Saga instance affinity**: For a given saga instance, all "step response" messages should be consumed in order. Therefore partition by **sagaId** (or correlationId) so that all messages for one saga go to the same partition and thus the same consumer. This preserves ordering per saga.
- **Start saga** topic can be partitioned by saga type or round-robin; ordering per saga is not required for new starts.

### Concurrency model

- Within a single node: process messages from Kafka in worker threads or virtual threads (Java 21+). Step execution can be async (e.g. publish command and register callback) or blocking (e.g. request-reply over Kafka). The orchestrator should not block the consumer thread indefinitely; use timeouts and reply channels.
- **Leader election**: Not required for orchestrator nodes. There is no single "leader" that owns all sagas; each message is processed by whichever consumer gets it from the partition. State is in the store; no in-memory leader state.

### Summary

| Concern              | Approach                                                                 |
|----------------------|--------------------------------------------------------------------------|
| Stateless            | State in SagaStateStore only; nodes do not hold long-lived saga state.   |
| Horizontal scaling   | More Kafka consumers (and partitions) and more orchestrator instances.   |
| No double execution  | DB locking or optimistic locking when updating saga state.               |
| Ordering per saga    | Partition by sagaId (or correlationId) for step response topic.          |
| Leader election      | Not used; all nodes are equal.                                           |

## Consequences

- Orchestrator implementation must use SagaStateStore for all durable state and should integrate with a locking or versioning strategy when the storage backend supports it.
- Kafka producer for "step command" and consumer for "step response" should use consistent partitioning (e.g. by sagaId).
- Documentation (e.g. in `docs/scalability.md`) will describe this strategy and configuration for partition count and consumer concurrency.

## References

- ADR-002 (state persistence).
- [High-level architecture](../docs/images/image1.png): event broker as central hub; scaling is per consumer group and partition.
