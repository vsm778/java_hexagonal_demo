# hex-demo (Java 21) — Hexagonal Architecture (Ports & Adapters) with Postgres Outbox + RabbitMQ DLQ/Retry + Testcontainers

This repository is a **git-ready** reference project that demonstrates a practical **Hexagonal Architecture** (a.k.a. Ports & Adapters)
in Java 21, with real-world integration concerns:

- **Inbound adapters**
  - REST API (`POST /orders`)
  - RabbitMQ command consumer (`order.create`)
- **Outbound adapters**
  - HTTP client to external Pricing service
  - Postgres persistence (orders)
  - **Transactional Outbox** for events (`order.created`) published to RabbitMQ
- **Resilience**
  - Rabbit consumer **Retry policy** + **DLQ** (dead-letter queue)
- **Confidence**
  - **Integration tests** via Testcontainers (Postgres + RabbitMQ), plus HTTP stubbing with MockWebServer

If you're here for “clean architecture vibes” but still want something that won’t randomly lose messages in prod, this is for you.

---

## 1. Architecture overview

Hexagonal architecture organizes code around the **domain and use-cases** (the center),
with **ports** (interfaces) defining how the center interacts with the outside world,
and **adapters** implementing those ports for specific technologies (HTTP, DB, Rabbit, etc.).

### Dependency rule (non-negotiable)
Dependencies point **inwards**:

```
domain  <-  application  <-  adapters  <-  bootstrap
```

- `domain`: pure business model, no frameworks.
- `application`: use-cases + port interfaces. Still no Spring.
- `adapters`: framework/tech-specific code implementing ports and exposing inbound endpoints.
- `bootstrap`: wiring + Spring Boot runtime configuration.

This is enforced by Maven modules: `domain` and `application` do not depend on Spring.

---

## 2. Modules and responsibilities

### 2.1 domain
Location: `domain/src/main/java/com/example/hex/domain`

Contains:
- `Order`, `OrderId`, `OrderItem`, `Money`

Rules:
- No Spring annotations.
- No HTTP, no DB, no messaging.
- Validations and invariants live here (e.g. non-empty order items, money scale).

### 2.2 application
Location: `application/src/main/java/com/example/hex/application`

Contains:
- Inbound port:
  - `CreateOrderUseCase`
- Outbound ports:
  - `PricingPort`
  - `OrderRepositoryPort`
  - `OrderEventPublisherPort`
- Use-case implementation:
  - `CreateOrderService`

Key property: the use-case is a **POJO** and knows only about ports.
It does not know *how* pricing is computed (HTTP), *where* orders are stored (Postgres),
or *how* events are delivered (Rabbit). It just calls ports.

### 2.3 adapters
Location: `adapters/src/main/java/com/example/hex/adapters`

Contains inbound + outbound adapters:

Inbound:
- `in/web/OrderController` — REST endpoint adapter -> calls `CreateOrderUseCase`
- `in/rabbit/OrderCommandListener` — Rabbit command consumer -> calls `CreateOrderUseCase`

Outbound:
- `out/http/*` — Pricing HTTP client implementing `PricingPort`
- `out/persistence/*` — Postgres adapter implementing `OrderRepositoryPort` (JPA)
- `out/outbox/*` — Outbox adapter implementing `OrderEventPublisherPort` (writes to outbox table)

Also includes the outbox polling job:
- `OutboxPublisherJob` — scheduled publisher that reads outbox records and publishes them to RabbitMQ

### 2.4 bootstrap
Location: `bootstrap/src/main/java/com/example/hex/bootstrap`

Contains:
- `HexDemoApplication` — Spring Boot entry point
- `WiringConfig` — bean wiring: binds ports to adapters, configures Rabbit, DLQ/Retry, schedules, etc.
- `TransactionalCreateOrderUseCase` — transactional boundary wrapper (important: no @Transactional in application layer)

Resources:
- `application.yml` — runtime config
- `db/migration/V1__init.sql` — Flyway DB schema

Tests:
- `OrderFlowIT` — REST -> Postgres -> Outbox -> Rabbit flow via Testcontainers
- `RabbitDlqIT` — command message -> retries -> DLQ

---

## 3. Data and message flow (Create Order)

### 3.1 REST flow

1. Client calls `POST /orders` (inbound web adapter).
2. Controller maps request -> `CreateOrderUseCase.Command`.
3. Use-case:
   - calls `PricingPort.price(...)` (HTTP adapter to external service)
   - creates domain `Order`
   - calls `OrderRepositoryPort.save(order)` (Postgres adapter)
   - calls `OrderEventPublisherPort.orderCreated(order)` (Outbox adapter writes a row)
4. Transaction commits (enforced by `TransactionalCreateOrderUseCase` wrapper).
5. `OutboxPublisherJob` periodically polls outbox and publishes payload to RabbitMQ with routingKey = `eventType` (`order.created`).

Important: publishing to Rabbit is **not in the same transaction** as saving the order, because Rabbit is not transactional with Postgres.
Instead we persist an outbox record in the same DB transaction and publish asynchronously.

### 3.2 Rabbit command flow

1. Producer sends message to exchange `app.exchange` with routing key `order.create`.
2. `OrderCommandListener` consumes from queue `order.command.q`.
3. Listener parses JSON -> maps to use-case command -> calls same use-case.
4. If listener fails:
   - Retry up to 3 attempts with exponential backoff
   - On final failure: message republished to DLQ exchange -> queue `order.command.dlq`

---

## 4. Transactional Outbox (why it exists)

The naive approach:

```
save(order);
publish(event);
```

Breaks whenever the process crashes between these lines. You get:
- order saved but event not published
- or event published but order not saved (depending on ordering)

Outbox approach:

- In the same DB transaction, write:
  - `orders` rows
  - `outbox` row containing event payload
- After commit, a separate process (job) publishes outbox records.

This yields **at-least-once delivery**.
Consumers must be **idempotent** (this repo demonstrates producer side; consumer idempotency is your job).

---

## 5. Rabbit Retry + DLQ policy (why it’s configured this way)

The listener container is configured with:
- `defaultRequeueRejected=false` to avoid infinite poison-message loops
- Retry interceptor: 3 attempts with backoff
- Recoverer: republish to DLQ (parking lot)

This is a practical policy:
- transient errors get retried quickly
- permanent failures are isolated in DLQ for inspection / manual replay

---

## 6. Running locally

### 6.1 Start infra (Docker)
```bash
docker run --rm -it -p 5672:5672 -p 15672:15672 rabbitmq:3-management
docker run --rm -it -p 5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=hex_demo postgres:16-alpine
```

### 6.2 Run the app
```bash
mvn -q -DskipTests package
mvn -q -pl bootstrap spring-boot:run
```

### 6.3 Call REST
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"cust-1","currency":"EUR","items":[{"sku":"SKU-1","quantity":2}]}'
```

---

## 7. Running tests (integration tests)

These tests use Testcontainers to spin up:
- Postgres
- RabbitMQ
- MockWebServer for external Pricing HTTP

Run:
```bash
mvn -q test
```

---

## 8. Design choices and trade-offs (the honest section)

- **POJO application layer**: avoids framework lock-in and accidental coupling.
- **Transactional wrapper**: keeps @Transactional out of application.
- **Outbox polling job**: simple and explicit; for high volume you’d likely want batching + SKIP LOCKED, or a dedicated outbox service.
- **At-least-once events**: standard reality. Exactly-once across DB and broker is not a thing you get for free.

---

## 9. Repository map (what to read first)

- `application/service/CreateOrderService.java` — the use-case logic
- `bootstrap/WiringConfig.java` — how ports/adapters are wired + DLQ/Retry config
- `adapters/out/outbox/*` — outbox adapter + publisher job
- `bootstrap/src/test/...` — integration tests that prove this all works together
