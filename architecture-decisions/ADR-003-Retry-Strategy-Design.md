# ADR-003: Retry Strategy Design

## Status

Accepted.

## Context

Message processing and saga steps can fail transiently (network, timeouts, temporary unavailability). Retrying blindly can cause:

- **Retry storms**: Many consumers retrying at once, overloading the failing dependency.
- **Poison messages**: Messages that will never succeed, wasting resources and blocking queues.

We need a retry strategy that is configurable, supports backoff, integrates with DLQs, and avoids retry storms while identifying poison messages.

## Decision

We adopt a **layered retry and DLQ** strategy aligned with the reliability flow diagram:

1. **Application consumer** processes messages from the **primary queue**. On failure, messages go to the **first DLQ** (per broker/queue redrive policy).
2. A **retry processor** (e.g. Lambda or dedicated consumer) reads from the first DLQ, checks **max retries**:
   - **Not exceeded**: Apply **exponential backoff** (configurable initial delay and multiplier), then send the message back to the **primary queue** for reprocessing.
   - **Exceeded**: Send the message to a **second DLQ** for **operator intervention** and **failure audit logging** (poison message detection).
3. **Circuit breaker** (optional, per destination or step): After N failures, open the circuit to fail fast and avoid retry storms; after a cooldown, half-open and probe.

### Configuration

- **RetryPolicy** (core): max attempts, delay function (e.g. exponential), retryable exception predicate.
- **RetryConfig** (reliability): `maxRetries`, `initialBackoffMs`, `backoffMultiplier`, `maxBackoffMs`, `maxRetryThreshold` (after which message is considered poison).
- **CircuitBreakerConfig**: failure threshold, open duration, half-open success count.

### Backpressure and consumer lag

- Prefer **bounded concurrency** on consumers (e.g. limit in-flight messages per partition or per consumer) so that one slow step does not starve others.
- **Consumer lag** is mitigated by horizontal scaling of consumers and by not retrying indefinitely—poison messages are moved to the 2nd DLQ so the primary queue can drain.

## Consequences

- `sagaforge-reliability` provides `RetryConfig`, `CircuitBreakerConfig`, `FailureAuditLog`, and documentation for DLQ integration.
- Kafka: use dead-letter topic(s) and a retry topic or re-inject into main topic after backoff (implementation-specific).
- The [SQS DLQ and retry flow diagram](../docs/images/image3.png) illustrates this pattern (Application Producer → SQS Queue → Consumer → DLQ → Lambda → max retries? → primary queue or 2nd DLQ → Operators).

## References

- Diagram: [Message processing and DLQ retry flow](../docs/images/image3.png).
- Modules: `sagaforge-reliability`, `sagaforge-core` (RetryPolicy abstraction).
