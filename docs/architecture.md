# SagaForge Architecture

## Vision

SagaForge is a **production-grade, extensible orchestration framework** for building resilient, event-driven microservices with built-in reliability, idempotency, observability, and distributed transaction management. It is a **framework-level infrastructure layer**, not a demo app.

## Core Principles

- **Event-driven** — Communication via message broker (Kafka first).
- **Broker-agnostic** — Core abstractions allow other brokers later.
- **Fault-tolerant** — Retries, DLQs, circuit breakers, compensation.
- **Horizontally scalable** — Stateless orchestrator, state in store.
- **Cloud-native** — Designed for Docker and Kubernetes.
- **Failure-first thinking** — Design for failure and recovery explicitly.

## High-Level Architecture

The system follows an event-driven microservices layout: an API Gateway (or frontend) talks to microservices; microservices communicate asynchronously via an **Event Broker**. SagaForge’s **orchestrator** runs inside a service (e.g. Order Service) and drives multi-step sagas by sending commands and waiting for responses over the broker.

![High-level: Shop Web App, API Gateway, Microservices, Event Broker](images/image1.png)

## Create Order Saga (Orchestration)

The Order Processing demo implements an orchestrated saga: the **Create Order Saga** in the Order Service creates an order, sends a **Reserve Credit Command** to the broker, and waits on a **reply channel**. When the Customer Service responds, the saga calls `approve()` on the order and continues (or compensates on failure).

![Create Order Saga orchestration flow](images/image2.png)

## Reliability Flow (DLQ and Retries)

Failed messages are not lost. They go to a **first DLQ**; a retry processor (e.g. Lambda or consumer) checks **max retries**. If not exceeded, the message is sent back to the primary queue (with backoff); if exceeded, it is moved to a **second DLQ** for operators and failure audit.

![Message processing, DLQ, and retry flow](images/image3.png)

## Modules

| Module | Purpose |
|--------|--------|
| **sagaforge-core** | Saga, Step, Compensation, ExecutionContext, Broker abstraction, RetryPolicy, correlation ID propagation. |
| **sagaforge-orchestrator** | Execute multi-step sagas: sequencing, state persistence, timeouts, compensation. |
| **sagaforge-idempotency** | Idempotency keys, duplicate detection, Redis/DB-backed store. |
| **sagaforge-reliability** | Exponential backoff, circuit breaker, DLQ integration, poison detection, failure audit. |
| **sagaforge-observability** | Correlation IDs, saga status API, Micrometer metrics, structured logging. |
| **sagaforge-storage** | Saga state persistence: JDBC, PostgreSQL, in-memory. |
| **sagaforge-demo-app** | Order Processing System demo (order → payment → inventory → shipment → confirmation). |

## Architecture Decision Records

See [../architecture-decisions/](../architecture-decisions/):

- **ADR-001** — Orchestration vs Choreography  
- **ADR-002** — State Persistence Strategy  
- **ADR-003** — Retry Strategy Design  
- **ADR-004** — Idempotency Approach  
- **ADR-005** — Scaling Strategy  

## Tech Stack

- **Spring Boot** — Application runtime.
- **Apache Kafka** — Primary transport (broker abstraction in core).
- **Docker** — Containerization.
- **Kubernetes** — Orchestration and scaling.

## Security (Optional)

- Multi-tenant segregation (e.g. by tenant id in context).
- Authenticated step communication and token propagation.
- Replay attack handling via idempotency and TTL.
