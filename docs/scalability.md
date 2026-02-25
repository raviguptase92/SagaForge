# Scalability Strategy

This document explains how SagaForge is designed for horizontal scaling and high throughput. It aligns with **ADR-005: Scaling Strategy**.

## Stateless Orchestrator Design

Orchestrator nodes **do not** hold long-lived saga state in memory. All durable state is stored in **SagaStateStore** (e.g. PostgreSQL). Any orchestrator instance can:

1. Consume a "start saga" or "step response" message from Kafka.
2. Load the saga state by `sagaId` from the store.
3. Execute the next step (or trigger compensation).
4. Persist updated state and publish the next command (if any).

Thus, **no leader election** is required; all nodes are equal.

## Horizontal Scaling of Orchestrator Nodes

- **Kafka consumer group**: Run multiple orchestrator instances in the same consumer group. Partitions are distributed across instances. Add more instances (up to the number of partitions) to scale.
- **Database**: The state store must support concurrent access. Use **row-level locking** or **optimistic locking** when updating saga state so that two nodes do not both run the same step. For example:
  - `SELECT * FROM saga_state WHERE saga_id = ? FOR UPDATE SKIP LOCKED`
  - Or: version column and `UPDATE ... WHERE saga_id = ? AND version = ?`

## Database Locking Considerations

- When processing a step response (or start event), the orchestrator **loads** the saga state and then **updates** it after execution. To avoid double execution:
  - **Pessimistic locking**: Acquire a row lock for the saga row for the duration of the step execution. Other nodes will skip or retry later.
  - **Optimistic locking**: Read version, compute new state, update with `WHERE version = ?`. If update fails (conflict), discard or retry.
- Recommendation: use **pessimistic locking** with short-held locks (lock only during the update, not during external I/O) or **optimistic locking** with retry.

## Partitioning Strategy in Kafka

- **Step response / reply topic**: Partition by **sagaId** (or correlationId). All messages for one saga go to the same partition → same consumer → ordering preserved for that saga.
- **Start saga topic**: Can be partitioned by saga type or round-robin; strict per-saga ordering is not required for new starts.
- **Partition count**: Set high enough to allow parallelism (e.g. at least as many as max consumer instances). Increase partitions as you scale out.

## Concurrency Model

- **Within a node**: Process Kafka messages in multiple threads or virtual threads. Each message is handled independently; the only shared state is the external store.
- **Step execution**: Can be **async** (publish command, register callback for reply) or **blocking** (request-reply over Kafka with timeout). Avoid blocking the consumer thread indefinitely; use timeouts and reply channels so that other messages can be processed.
- **Backpressure**: Limit in-flight messages per consumer (e.g. max concurrent step executions) so that one slow saga does not starve others. Kafka’s `max.poll.records` and consumer pause/resume can help.

## Summary Table

| Concern | Approach |
|--------|----------|
| Horizontal scaling | More Kafka partitions + more orchestrator instances in same consumer group. |
| Stateless design | All saga state in SagaStateStore; no in-memory leader state. |
| No double execution | DB locking (pessimistic or optimistic) when updating saga state. |
| Ordering per saga | Partition by sagaId on reply/response topic. |
| Leader election | Not used. |
| Backpressure | Bounded concurrency, consumer lag monitoring, DLQ for poison messages. |

## References

- [ADR-005-Scaling-Strategy.md](../architecture-decisions/ADR-005-Scaling-Strategy.md)
- [High-level architecture diagram](images/image1.png)
