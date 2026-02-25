# ADR-004: Idempotency Approach

## Status

Accepted.

## Context

Message brokers typically provide **at-least-once** delivery. Consumers may therefore process the same message more than once. For saga steps (e.g. "reserve payment", "reserve inventory"), duplicate processing can lead to double charges or double reservations. We need a clear approach to **semantic exactly-once** (each logical operation applied once from the application's perspective).

### Why "exactly-once" is an illusion at the application level

- **Transport-level exactly-once** (e.g. Kafka transactional producer + read-process-write in one transaction) still does not guarantee that the *business action* is applied once: the consumer might commit offset after processing but before the downstream system has durably applied the change, and then crash. On replay, the same message is processed again.
- **Exactly-once** is therefore a **semantic** property: we ensure that even if the same message is delivered multiple times, the *effect* is as if it was applied once. Idempotency is the primary mechanism.

## Decision

We provide an **idempotency layer** (`sagaforge-idempotency`) that:

1. **Idempotency key**: Each logical request (e.g. a saga step invocation, or an incoming command) is associated with an **idempotency key**. Keys can be derived from: message key + saga id + step id, or a client-supplied header, or a hash of the request payload (with care for replay attacks).
2. **Request hashing strategy**: For commands that carry a payload, the key can be a hash (e.g. SHA-256) of (sagaId, stepId, payload) to detect duplicates. TTL ensures old keys expire.
3. **Backing store**: Redis or DB-backed implementation. First time a key is seen: run the action, store the result (or a fingerprint), set TTL. Subsequent times: return stored result without re-executing.
4. **Duplicate detection**: Before executing a step (or command handler), check if the idempotency key was already processed; if so, return the stored response and do not run the action again.

This gives **semantic exactly-once** from the application's perspective: at-least-once delivery + idempotent handling per key.

### Advanced considerations (interview-grade)

- **At-least-once delivery implications**: We must design steps and compensations to be idempotent or guarded by idempotency keys. For example, "reserve credit" with the same (sagaId, stepId) should not reserve twice.
- **Why exactly-once is illusion**: As above—only semantic exactly-once is achievable; we document this in the module and in docs.
- **How SagaForge ensures semantic exactly-once**: IdempotencyService.executeOnce(key, ttl, supplier) ensures the supplier runs at most once per key; combined with correlation ID and saga/step identity, we get one logical execution per (saga, step) invocation.

## Consequences

- `sagaforge-idempotency` exposes `IdempotencyService` with `executeOnce` and optional `getIfProcessed`. Implementations: in-memory (demo), Redis, JDBC.
- Orchestrator and step handlers can wrap execution in `executeOnce(sagaId + stepId + correlationId, ttl, () -> doStep())`.
- TTL must be chosen to cover the maximum reasonable duplicate window (e.g. 24–72 hours).

## References

- Module: `sagaforge-idempotency`.
- ADR-003 (retry): idempotency is especially important when messages are retried and re-delivered.
