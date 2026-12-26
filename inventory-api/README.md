# Inventory Management API (Java 21 + Spring Boot)

A warehouse API for item records, stock adjustments and low-stock reporting.

## Requirements

Docker + Compose (recommended), or JDK 21, Maven 3.9+ and PostgreSQL 16+.

## Run with Docker

```bash
docker compose up --build
```

API: `http://localhost:8083`

```bash
curl http://localhost:8083/health
```

## Run without Docker

Create database `inventory`, user `inventory`, password `inventory_dev_password`, on port 5435. Or configure the Spring datasource environment variables.

```bash
mvn spring-boot:run
```

The schema is initialized from `src/main/resources/schema.sql`.

## API examples

Create an item:

```bash
curl -X POST http://localhost:8083/api/items \
  -H 'Content-Type: application/json' \
  -d '{"sku":"MON-001","name":"27 inch Monitor","quantity":12,"unitPrice":219.00}'
```

List items and fetch one:

```bash
curl http://localhost:8083/api/items
curl http://localhost:8083/api/items/1
```

Adjust stock (positive or negative; stock cannot become negative):

```bash
curl -X PATCH http://localhost:8083/api/items/1/stock \
  -H 'Content-Type: application/json' -d '{"change":-2}'
```

Low-stock report:

```bash
curl 'http://localhost:8083/api/items/low-stock?threshold=5'
```

Update or delete:

```bash
curl -X PUT http://localhost:8083/api/items/1 \
  -H 'Content-Type: application/json' \
  -d '{"sku":"MON-001","name":"27 inch Monitor Rev B","quantity":10,"unitPrice":229.00}'
curl -X DELETE http://localhost:8083/api/items/1
```

## Tests

```bash
mvn test
```

## Configuration

- `SERVER_PORT`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

Spring Boot initializes the table at startup. For production, replace `schema.sql` initialization with Flyway or Liquibase migrations.
