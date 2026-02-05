# bootstrap module

This module is the runtime entrypoint (Spring Boot) and wiring.

## Local infra
```bash
docker run --rm -it -p 5672:5672 -p 15672:15672 rabbitmq:3-management
docker run --rm -it -p 5432:5432 -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=hex_demo postgres:16-alpine
```

## Run app
```bash
mvn -q -DskipTests package
mvn -q -pl bootstrap spring-boot:run
```

## REST example
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"cust-1","currency":"EUR","items":[{"sku":"SKU-1","quantity":2}]}'
```

## Tests
```bash
mvn -q test
```
