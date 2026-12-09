# E-Commerce Product Catalog API (Node.js + Express)

A REST API for managing products in an online store.

## Requirements

- Docker + Docker Compose (recommended), or Node.js 22+ and PostgreSQL 16+
- `curl` or Postman

## Run with Docker

```bash
docker compose up --build
```

API: `http://localhost:3001`

Health check:

```bash
curl http://localhost:3001/health
```

## Run without Docker

Create a PostgreSQL database named `ecommerce`, user `ecommerce`, password `ecommerce_dev_password`, listening on port 5433, or update `DATABASE_URL`.

```bash
cp .env.example .env
# Load the variables in .env into your shell, then:
npm install
npm start
```

Example for Linux/macOS:

```bash
set -a; source .env; set +a
npm install
npm start
```

## API examples

Create a product:

```bash
curl -X POST http://localhost:3001/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mechanical Keyboard","description":"Compact keyboard","category":"Electronics","price":79.99,"stock":25}'
```

List products:

```bash
curl http://localhost:3001/api/products
curl 'http://localhost:3001/api/products?category=Electronics'
```

Get one product:

```bash
curl http://localhost:3001/api/products/1
```

Update a product:

```bash
curl -X PUT http://localhost:3001/api/products/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mechanical Keyboard Pro","description":"Hot-swappable","category":"Electronics","price":99.99,"stock":18}'
```

Delete a product:

```bash
curl -X DELETE http://localhost:3001/api/products/1
```

## Tests

```bash
npm test
```

## Configuration

- `PORT`: HTTP listen port (default 3001)
- `DATABASE_URL`: PostgreSQL connection string

Tables are created automatically at startup. The app exits if the database cannot be initialized.
