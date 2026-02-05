# hex-demo (Java 21) — Hexagonal Architecture with Postgres Outbox + RabbitMQ DLQ/Retry + Testcontainers

This repo demonstrates a **realistic** Hexagonal Architecture (Ports & Adapters) setup that does:
- inbound: REST + Rabbit command consumer
- outbound: HTTP client + Postgres persistence + **transactional outbox** to Rabbit
- resilience: **Retry + DLQ** for inbound Rabbit messages
- confidence: integration tests via **Testcontainers** (Postgres + RabbitMQ) + MockWebServer for external HTTP

## The rule (clean architecture)
Dependencies must point **inward**:

`domain <- application <- adapters <- bootstrap`

We enforce it with Maven multi-modules. If someone tries to import Spring into `domain`, it simply won’t compile.

---

## Modules

### domain
Pure business model and invariants. No Spring. No IO.
- `Order`, `OrderItem`, `OrderId`, `Money`

### application
Use-cases + ports (interfaces). Still no Spring.
- Inbound port: `CreateOrderUseCase`
- Outbound ports: `PricingPort`, `OrderRepositoryPort`, `OrderEventPublisherPort`
- Use-case: `CreateOrderService`

### adapters
Tech-specific inbound/outbound implementations.
- inbound REST: `OrderController`
- inbound Rabbit: `OrderCommandListener`
- outbound HTTP: `PricingHttpClient` implements `PricingPort`
- outbound Postgres: `PostgresOrderRepositoryAdapter` implements `OrderRepositoryPort`
- outbound Outbox: `OutboxOrderEventPublisher` implements `OrderEventPublisherPort`
- outbox publisher job: `OutboxPublisherJob` (scheduled)

### bootstrap
Spring Boot runtime + wiring. This is where frameworks live.
- `WiringConfig` binds ports <-> adapters and configures Rabbit, DLQ/Retry, scheduling
- `TransactionalCreateOrderUseCase` defines transaction boundary *without polluting* application layer
- Flyway migrations live here

---

## Why transactional outbox exists (the grown-up reason)

Naive code:
```
save(order);
publish(event);
```
If the process crashes between these calls, you get **order saved but no event** (or vice versa).

Outbox pattern:
- in the same DB transaction store:
  - the order
  - an outbox row with the event payload
- publish outbox rows asynchronously after commit

This provides **at-least-once** delivery. Consumers must be **idempotent** (always).

---

## Rabbit Retry + DLQ policy (inbound)

We configure the listener container with:
- `defaultRequeueRejected=false` (avoid infinite poison-message loops)
- Retry interceptor: 3 attempts with backoff
- Recoverer: republish to DLQ exchange -> queue `order.command.dlq`

That gives you a “parking lot” for broken messages.

---

## Run locally

### Infra
```bash
docker run --rm -it -p 5672:5672 -p 15672:15672 rabbitmq:3-management
docker run --rm -it -p 5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=hex_demo postgres:16-alpine
```

### App
```bash
mvn -q -DskipTests package
mvn -q -pl bootstrap spring-boot:run
```

### Call REST
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"cust-1","currency":"EUR","items":[{"sku":"SKU-1","quantity":2}]}'
```

## Integration tests
```bash
mvn -q test
```

Tests spin up Postgres + RabbitMQ containers and stub the external Pricing HTTP with MockWebServer.
