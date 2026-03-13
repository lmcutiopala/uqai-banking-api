# Banking API UQAI

A production-grade REST API for managing bank accounts, movements, and transfers. Built with Spring Boot 3.5 / Java 21 following Hexagonal (Ports & Adapters) architecture. Implements five senior-level engineering patterns: idempotency, pagination, monetary precision, distributed tracing, and API documentation.

---

## Quick Start

No PostgreSQL or Docker required. The application starts with an in-memory H2 database in under 30 seconds:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Application: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## Table of Contents

1. [Technical Highlights](#technical-highlights)
2. [Technologies](#technologies)
3. [Architecture](#architecture)
4. [Prerequisites](#prerequisites)
5. [Running the Application](#running-the-application)
6. [Running Tests](#running-tests)
7. [Postman Collection](#postman-collection)
8. [API Documentation](#api-documentation)
9. [Endpoints](#endpoints)
10. [Error Responses](#error-responses)
11. [Design Decisions](#design-decisions)
12. [Seed Data](#seed-data)
13. [Author](#author)

---

## Technical Highlights

| Feature | Implementation |
|---------|---------------|
| **Idempotency** | `Idempotency-Key` header required on all POST monetary operations. Payload SHA-256 hash stored alongside the cached response. Replaying the same key returns the original result without re-execution. Replaying with a different payload returns `409 Conflict`. |
| **Monetary precision** | All balances and amounts use `BigDecimal` in Java and `DECIMAL(19,4)` in the database schema. Arithmetic enforces `HALF_UP` rounding via `MoneyUtils`. No floating-point types anywhere in the money path. |
| **Pagination** | Movement history exposed as `GET /accounts/{id}/movements?page=0&size=20&sortBy=createdAt&direction=DESC`. Sort field validated against an enum whitelist to prevent field injection. |
| **Correlation ID** | `X-Request-ID` header propagated through request filter. Auto-generated as UUID if not provided by the client. Included in all error responses for distributed tracing. |
| **OpenAPI** | Full Swagger UI with `springdoc-openapi 2.8`. All endpoints documented with `@Operation`, `@Parameter`, `@ApiResponse`, and `@Tag` annotations. |

---

## Technologies

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| Persistence | Spring Data JPA · Hibernate · Flyway |
| Database | PostgreSQL (production) · H2 (local / tests) |
| API Documentation | springdoc-openapi 2.8 · Swagger UI |
| Build | Maven Wrapper (`./mvnw`) |
| Containers | Docker Compose (optional) |

---

## Architecture

The project follows Hexagonal (Ports & Adapters) architecture. Dependencies flow strictly inward: `api` and `infrastructure` depend on `application`, which depends on `domain`. The `domain` layer has zero external dependencies.

```
src/main/java/com/uqai/banking/
|
+-- api/
|   +-- controller/          # HTTP entry points (AccountController, TransferController, ...)
|   +-- dto/                 # Request and response records (HTTP contract only)
|   +-- advice/              # GlobalExceptionHandler — maps ErrorCategory to HTTP status
|
+-- application/
|   +-- command/             # Use case inputs  (DepositCommand, TransferCommand, ...)
|   +-- result/              # Use case outputs (OperationResult, TransferResult, ...)
|   +-- service/             # Application logic (AccountService, TransferService, ...)
|   +-- port/
|       +-- out/             # Outbound port interfaces (AccountRepositoryPort, ExchangeRateClient, ...)
|
+-- domain/
|   +-- model/               # Rich domain entities (Account, Movement, Customer, ...)
|   +-- exception/           # BusinessException + ErrorCategory enum (no HTTP dependency)
|   +-- util/                # MoneyUtils — BigDecimal arithmetic, HALF_UP rounding
|
+-- infrastructure/
    +-- config/              # RequestCorrelationFilter (X-Request-ID), OpenApiConfig, RestClientConfig
    +-- external/            # FrankfurterExchangeRateClient — implements ExchangeRateClient port
    +-- persistence/
        +-- adapter/         # JPA implementations of application port interfaces
        +-- repository/      # Spring Data JPA repositories
```

**Dependency rule:**
```
api  -->  application  -->  domain
          application  <--  infrastructure  (via port interfaces — dependency inversion)
```

---

## Prerequisites

### Option 1 — Local (H2, no database required)

| Requirement | Version | Verify |
|-------------|---------|--------|
| Java JDK | 21 or higher | `java -version` |

The Maven Wrapper (`./mvnw`) is included. No Maven installation required.

### Option 2 — Docker Compose

| Requirement | Version | Verify |
|-------------|---------|--------|
| Java JDK | 21 or higher | `java -version` |
| Docker Desktop | 4.x or higher | `docker --version` |
| Docker Compose | v2 (included in Docker Desktop) | `docker compose version` |

### Option 3 — External PostgreSQL

| Requirement | Version | Verify |
|-------------|---------|--------|
| Java JDK | 21 or higher | `java -version` |
| PostgreSQL | 14 or higher | `psql --version` |

### Option 4 — JAR

| Requirement | Version | Verify |
|-------------|---------|--------|
| Java JDK | 21 or higher | `java -version` |

---

## Running the Application

### Option 1 — Local (no PostgreSQL, no Docker required)

Uses an H2 in-memory database. Flyway migrations and seed data are applied automatically on startup.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

- Application: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:banking`)

### Option 2 — Docker Compose (PostgreSQL)

Spring Boot detects `compose.yml` automatically and waits for PostgreSQL to be healthy before starting.

```bash
docker compose up -d
./mvnw spring-boot:run
```

### Option 3 — External PostgreSQL

Create a `banking` database, then export the connection variables:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/banking
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
./mvnw spring-boot:run
```

### Option 4 — Executable JAR

```bash
./mvnw package -DskipTests
java -Dspring.profiles.active=local -jar target/banking-0.0.1-SNAPSHOT.jar
```

---

## Running Tests

```bash
./mvnw test
```

Tests use H2 in memory. No external services or environment variables required.

```
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0  --  BUILD SUCCESS

  BankingApiIntegrationTest   (6 tests)  — full HTTP integration via MockMvc
  ExchangeServiceTest         (2 tests)  — unit tests with mock ExchangeRateClient port
  BankingApplicationTests     (1 test)   — Spring context smoke test
```

---

## Postman Collection

A ready-to-use Postman collection is included in the `postman/` directory.

### Import

1. Open Postman and click **Import**
2. Select `postman/Banking API.postman_collection.json`
3. Import one of the environment files:
   - `Banking API - Local (H2).postman_environment.json` — for local startup (Option 1)
   - `Banking API - Docker.postman_environment.json` — for Docker Compose (Option 2)
4. Select the imported environment in the top-right dropdown
5. Run any request or use **Collection Runner** to execute all scenarios

### Contents

| Folder | Requests | Description |
|--------|----------|-------------|
| Health | 1 | Service liveness check |
| Accounts - Movements | 3 | Paginated movement history with sorting |
| Accounts - Deposits | 3 | Deposit scenarios including idempotency replay |
| Accounts - Withdrawals | 3 | Withdrawal scenarios including idempotency replay |
| Transfers | 4 | Inter-account transfers with atomic balance verification |
| Customers | 2 | Customer account summary |
| Exchange | 3 | Currency conversion to USD |
| Error Scenarios | 5 | 400 / 409 / 422 / 404 error cases |

All requests include `pm.test` assertions that validate status code, response body structure, and business invariants.

---

## API Documentation

Once the application is running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

---

## Endpoints

### Required Headers

| Header | Required | Description |
|--------|----------|-------------|
| `Idempotency-Key` | Yes, on all POST monetary operations | Unique key per operation. Replaying the same key returns the original response without re-executing the operation. |
| `X-Request-ID` | No | Correlation ID. If omitted, the API generates one and echoes it in the response. |

---

### GET /api/health

**Request**
```http
GET /api/health
```

**Response — 200 OK**
```json
{
  "timestamp": "2026-03-12T23:00:37.133Z",
  "status": "UP",
  "service": "banking"
}
```

---

### GET /api/accounts/{accountNumber}/movements

Returns paginated movements for an account.

Query parameters: `page` (default `0`), `size` (default `20`, max `100`), `sortBy` (`createdAt` | `amount` | `direction`, default `createdAt`), `direction` (`ASC` | `DESC`, default `DESC`).

**Request**
```http
GET /api/accounts/ACC-1001/movements?page=0&size=3
```

**Response — 200 OK**
```json
{
  "content": [
    {
      "id": 102,
      "movementType": "TRANSFERENCIA",
      "direction": "DEBIT",
      "amount": 50.0000,
      "description": "Pago entre cuentas",
      "operationId": "257d9793-8a37-49ce-ba2d-95663b2d6e9b",
      "relatedAccountId": 3,
      "createdAt": "2026-03-12T23:01:07.814781Z"
    },
    {
      "id": 101,
      "movementType": "RETIRO",
      "direction": "DEBIT",
      "amount": 100.0000,
      "description": "Retiro de validacion",
      "operationId": "e289b946-5c9f-4759-96d3-2e551ad5402e",
      "relatedAccountId": null,
      "createdAt": "2026-03-12T23:01:07.712305Z"
    },
    {
      "id": 100,
      "movementType": "DEPOSITO",
      "direction": "CREDIT",
      "amount": 250.0000,
      "description": "Deposito de validacion",
      "operationId": "21b0cc25-4e99-4f69-9ac1-65273b417900",
      "relatedAccountId": null,
      "createdAt": "2026-03-12T23:00:58.895175Z"
    }
  ],
  "page": 0,
  "size": 3,
  "totalElements": 6,
  "totalPages": 2,
  "hasNext": true
}
```

---

### POST /api/accounts/{accountNumber}/deposits

**Request**
```http
POST /api/accounts/ACC-2001/deposits
Content-Type: application/json
Idempotency-Key: readme-dep-001
X-Request-ID: req-abc-123
```
```json
{
  "amount": 500.00,
  "description": "Abono mensual"
}
```

**Response — 201 Created**
```json
{
  "operationId": "f72953d4-8c8a-49aa-a8a8-4d2cf86b7c45",
  "accountNumber": "ACC-2001",
  "amount": 500.00,
  "balance": 1400.0000,
  "movementType": "DEPOSITO",
  "description": "Abono mensual",
  "processedAt": "2026-03-12T23:10:56.195Z"
}
```

---

### POST /api/accounts/{accountNumber}/withdrawals

**Request**
```http
POST /api/accounts/ACC-2001/withdrawals
Content-Type: application/json
Idempotency-Key: readme-wd-001
```
```json
{
  "amount": 200.00,
  "description": "Pago servicios"
}
```

**Response — 201 Created**
```json
{
  "operationId": "bd812460-8fba-4444-a6af-f5bf1206cf52",
  "accountNumber": "ACC-2001",
  "amount": 200.00,
  "balance": 1200.0000,
  "movementType": "RETIRO",
  "description": "Pago servicios",
  "processedAt": "2026-03-12T23:10:56.216Z"
}
```

---

### POST /api/transfers

Transfers funds between two accounts atomically.

**Request**
```http
POST /api/transfers
Content-Type: application/json
Idempotency-Key: readme-trf-001
```
```json
{
  "sourceAccountNumber": "ACC-1002",
  "targetAccountNumber": "ACC-3001",
  "amount": 300.00,
  "description": "Transferencia entre cuentas"
}
```

**Response — 201 Created**
```json
{
  "operationId": "16786de2-2b40-41df-932a-1b389487685f",
  "sourceAccountNumber": "ACC-1002",
  "targetAccountNumber": "ACC-3001",
  "amount": 300.00,
  "sourceBalance": 2200.0000,
  "targetBalance": 4500.0000,
  "description": "Transferencia entre cuentas",
  "processedAt": "2026-03-12T23:10:56.237Z"
}
```

---

### GET /api/customers/{customerId}/accounts-summary

**Request**
```http
GET /api/customers/1/accounts-summary
```

**Response — 200 OK**
```json
{
  "customerId": 1,
  "customerName": "Ana Torres",
  "accounts": [
    {
      "accountNumber": "ACC-1001",
      "accountType": "AHORRO",
      "balance": 1600.0000,
      "currency": "USD"
    },
    {
      "accountNumber": "ACC-1002",
      "accountType": "CORRIENTE",
      "balance": 2500.0000,
      "currency": "USD"
    }
  ]
}
```

---

### GET /api/exchange/convert-to-usd

Converts a currency amount to USD using live rates from [Frankfurter](https://www.frankfurter.app).

**Request**
```http
GET /api/exchange/convert-to-usd?amount=100&from=EUR
```

**Response — 200 OK**
```json
{
  "originalAmount": 100.0000,
  "fromCurrency": "EUR",
  "toCurrency": "USD",
  "rate": 1.0823,
  "convertedAmount": 108.2300,
  "rateDate": "2026-03-12",
  "provider": "Frankfurter"
}
```

> Note: This endpoint requires outbound internet access to `api.frankfurter.app`. In isolated environments it returns `502 Bad Gateway`.

---

## Error Responses

All errors follow a consistent envelope that includes the correlation ID for tracing.

**422 Unprocessable Entity — Insufficient funds**
```json
{
  "timestamp": "2026-03-12T23:10:56.258Z",
  "status": 422,
  "code": "INSUFFICIENT_FUNDS",
  "message": "La cuenta ACC-2001 no tiene fondos suficientes",
  "path": "/api/accounts/ACC-2001/withdrawals",
  "requestId": "33da84d320b64ecda6859c79bde24d40"
}
```

**409 Conflict — Idempotency key reused with a different payload**
```json
{
  "timestamp": "2026-03-12T23:10:56.260Z",
  "status": 409,
  "code": "IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_PAYLOAD",
  "message": "La misma Idempotency-Key no puede reutilizarse con un payload distinto",
  "path": "/api/accounts/ACC-2001/deposits",
  "requestId": "983dbba44e7f4f6c9e1b61e4414691a3"
}
```

**400 Bad Request — Missing required header**
```json
{
  "timestamp": "2026-03-12T23:10:56.261Z",
  "status": 400,
  "code": "IDEMPOTENCY_KEY_REQUIRED",
  "message": "El header Idempotency-Key es obligatorio",
  "path": "/api/accounts/ACC-2001/deposits",
  "requestId": "7b76c81650394d76b140760838d50f04"
}
```

**404 Not Found — Account does not exist**
```json
{
  "timestamp": "2026-03-12T23:10:56.262Z",
  "status": 404,
  "code": "ACCOUNT_NOT_FOUND",
  "message": "Account not found: ACC-9999",
  "path": "/api/accounts/ACC-9999/movements",
  "requestId": "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6"
}
```

---

## Design Decisions

**Idempotency via SHA-256 payload hash**  
Each operation stores the SHA-256 hash of `accountNumber + amount + description`. If a key is replayed with an identical payload the cached response is returned immediately. If the payload differs, the API returns `409 Conflict` rather than silently ignoring the mismatch. This prevents accidental double-charges caused by network retries with modified parameters.

**Deadlock prevention in transfers**  
Both accounts are locked with `SELECT ... FOR UPDATE` in ascending `id` order, regardless of which account is source and which is target. This deterministic lock ordering eliminates circular-wait deadlocks when two concurrent transfers involve the same pair of accounts in opposite directions.

**`ErrorCategory` enum instead of `HttpStatus` in the domain**  
`BusinessException` carries an `ErrorCategory` (e.g., `BUSINESS_RULE`, `NOT_FOUND`, `CONFLICT`) rather than an HTTP status code. The `GlobalExceptionHandler` in the `api` layer maps categories to HTTP status codes. This keeps the domain free of any web framework dependency and makes the exception semantics portable across protocols (REST, gRPC, messaging).

**`DECIMAL(19,4)` and `BigDecimal` throughout the money path**  
All monetary columns are defined as `DECIMAL(19,4)` in Flyway migrations. Java models use `BigDecimal` exclusively. `MoneyUtils.scale()` enforces `HALF_UP` rounding before any persistence operation. `double` and `float` are banned from the money path entirely.

**Hexagonal ports for persistence and external services**  
Application services depend on port interfaces (`AccountRepositoryPort`, `ExchangeRateClient`) rather than JPA repositories or HTTP clients directly. Infrastructure adapters implement these interfaces. This means the application layer is fully testable with in-memory stubs and the persistence technology can be replaced without touching business logic.

---

## Seed Data

The following data is loaded automatically by Flyway on every startup.

| Customer | Account | Type | Initial Balance | Currency |
|----------|---------|------|----------------|----------|
| 1 — Ana Torres | ACC-1001 | AHORRO | 1500.00 | USD |
| 1 — Ana Torres | ACC-1002 | CORRIENTE | 2500.00 | USD |
| 2 — Carlos Ruiz | ACC-2001 | AHORRO | 850.00 | USD |
| 3 — Maria Lopez | ACC-3001 | CORRIENTE | 3200.00 | USD |

---

## Author

Luis Cutiopala — cutioluis@gmail.com
