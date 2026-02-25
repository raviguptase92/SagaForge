# SagaForge

**Cloud-Native Distributed Saga Orchestration & Reliability Framework**

SagaForge is a production-grade, extensible orchestration framework for building resilient, event-driven microservices with built-in reliability, idempotency, observability, and distributed transaction management. This is **not** a demo app—it is a **framework-level infrastructure layer**.

## Vision

- **Event-driven** — Apache Kafka as primary transport; broker-agnostic core.
- **Fault-tolerant** — Retries, exponential backoff, circuit breaker, Dead Letter Queues, compensation.
- **Horizontally scalable** — Stateless orchestrator; state in persistent store.
- **Cloud-native** — Docker & Kubernetes ready.
- **Failure-first thinking** — Designed for failure and recovery from the ground up.

Built on: **Spring Boot**, **Apache Kafka**, **Docker**, **Kubernetes**.

## Repository Layout

```
sagaforge/
├── sagaforge-core           # Saga, Step, Compensation, Broker abstraction, Execution context
├── sagaforge-orchestrator   # Multi-step execution, state persistence, compensation
├── sagaforge-idempotency    # Idempotency keys, duplicate detection (Redis/DB)
├── sagaforge-reliability   # Exponential backoff, circuit breaker, DLQ, poison detection
├── sagaforge-observability  # Correlation IDs, metrics (Micrometer), saga status API
├── sagaforge-storage        # Saga state persistence (JDBC, PostgreSQL, in-memory)
├── sagaforge-demo-app       # Order Processing System demonstration
├── docs/                    # Architecture and scalability documentation
│   └── images/              # Flow diagrams (architecture, saga, DLQ retry)
└── architecture-decisions/  # ADRs (orchestration, state, retry, idempotency, scaling)
```

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- (Optional) Docker for Kafka and demo-app

### Build

```bash
mvn clean install -DskipTests
```

### Run Demo App (Order Processing)

```bash
cd sagaforge-demo-app
mvn spring-boot:run
```

Then:

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"C1","items":[{"productId":"P1","quantity":2,"unitPrice":10.00}],"totalAmount":20.00}'
```

The demo implements: **Order Created → Payment Reserved → Inventory Reserved → Shipment Scheduled → Confirmation Sent**, with optional failure simulation (e.g. payment or inventory fail → compensation).

### With Docker

```bash
docker build -t sagaforge-demo -f sagaforge-demo-app/Dockerfile .
docker run -p 8080:8080 sagaforge-demo
```

See [docs/architecture.md](docs/architecture.md) for high-level architecture and flow diagrams. See [architecture-decisions/](architecture-decisions/) for ADRs.

**API documentation (Swagger):** When the demo app is running, open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) for interactive API docs. OpenAPI 3 spec: `GET /v3/api-docs`.

## Architecture Diagrams

- **High-level**: [Event-driven microservices and Event Broker](docs/images/image1.png)
- **Create Order Saga**: [Orchestration flow (Order Service ↔ Message Broker ↔ Customer Service)](docs/images/image2.png)
- **Reliability**: [DLQ, retries, and operator escalation](docs/images/image3.png)

## Architecture Decision Records

| ADR | Title |
|-----|--------|
| [ADR-001](architecture-decisions/ADR-001-Orchestration-vs-Choreography.md) | Orchestration vs Choreography |
| [ADR-002](architecture-decisions/ADR-002-State-Persistence-Strategy.md) | State Persistence Strategy |
| [ADR-003](architecture-decisions/ADR-003-Retry-Strategy-Design.md) | Retry Strategy Design |
| [ADR-004](architecture-decisions/ADR-004-Idempotency-Approach.md) | Idempotency Approach |
| [ADR-005](architecture-decisions/ADR-005-Scaling-Strategy.md) | Scaling Strategy |

## Scalability

See [docs/scalability.md](docs/scalability.md) for:

- Horizontal scaling of orchestrator nodes  
- Stateless orchestrator design  
- Database locking considerations  
- Kafka partitioning strategy  
- Concurrency model  
- Why leader election is not required  
