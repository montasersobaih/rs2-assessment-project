# RS2 Assessment Project

A small multi-module Java/Spring Boot system for user/account authorization and transaction ledger management. The project is organized as a Maven multi-module build with a shared core library and two independently runnable services.

## Architecture

### High-level overview

The system is split into two services that share common infrastructure code:

- **`authorization-service`**: manages users, accounts, authentication, and JWT tokens.
- **`transaction-ledger-service`**: manages transaction records and relies on the authorization service to validate access tokens.
- **`common-core`**: shared library used by both services (CQRS abstractions, common REST response/error types, shared Jackson/configuration utilities, exception handling primitives).

Both services are Spring Boot applications backed by PostgreSQL and expose REST APIs documented with Springdoc/OpenAPI.

### Service responsibilities

#### Authorization Service (`authorization-service`)

- **Port (default):** `8000`
- **Responsibilities:**
  - User registration and activation (`/v1/users/...`)
  - User login and token issuance (`/v1/users/login`)
  - Access token verification and refresh (`/v1/token/...`)
  - Account management (`/v1/accounts/...`, restricted to `SUPER_ADMIN`)
- **Security:**
  - Stateless Spring Security configuration
  - JWT-based authentication (`jjwt`)
  - Public endpoints: Swagger/OpenAPI paths and `/v1/users/**`, `/v1/token/**`
  - All other endpoints require authentication
- **Persistence:**
  - Schema managed with `ddl-auto: update`

#### Transaction Ledger Service (`transaction-ledger-service`)

- **Port (default):** `8010`
- **Responsibilities:**
  - Create and list transactions (`/v1/transactions`)
  - Fetch a transaction by ID (`/v1/transactions/{id}`)
- **Security:**
  - Stateless Spring Security configuration
  - Requests are authenticated via a JWT verification filter
  - The filter verifies tokens by calling the authorization service endpoint configured at `spring.security.jwt.token-verify-url`
- **Persistence:**
  - Schema managed with `ddl-auto: update`

### Shared core (`common-core`)

`common-core` provides reusable building blocks used by both services, including:

- A lightweight CQRS-style command/handler pattern (`Command`, `CommandHandler`, `CommandExecutor`)
- Common REST response wrappers (`RestResponse`, `RestMetadata`, etc.)
- Shared exception and error-handling support
- Shared Jackson/message configuration (`common-core.yml`)

This keeps service code focused on domain logic while reusing cross-cutting conventions.

### Request flow (typical)

1. A client registers/logs in through **authorization-service**.
2. Authorization-service issues JWT access/refresh tokens.
3. The client calls **transaction-ledger-service** with `Authorization` header.
4. Transaction-ledger-service validates the token by calling authorization-service (`/v1/token/verify`).
5. If valid, the transaction request is processed and persisted in PostgreSQL.

## Tech stack

- Java 21
- Spring Boot 4.0.0
- Maven (multi-module)
- PostgreSQL
- Spring Security, Spring Web, Spring Data JPA, Validation, Actuator
- Springdoc OpenAPI (Swagger UI)
- Docker / Docker Compose

## Configuration

### Authorization service
Configured via environment variables (see `authorization-service/src/main/resources/application.yml`):

- `DATABASE_HOST`
- `DATABASE_PORT`
- `DATABASE_NAME`
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`
- `JWT_KEY_SECRET`

Defaults:

- JWT access token validity: `15 minutes` (`1 hour` when the `dev` profile is active)
- JWT refresh token validity: `8 hours`

### Transaction ledger service
Configured via environment variables (see `transaction-ledger-service/src/main/resources/application.yml`):

- `DATABASE_HOST`
- `DATABASE_PORT`
- `DATABASE_NAME`
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`
- `AUTHORIZATION_SERVICE_HOST`
- `AUTHORIZATION_SERVICE_PORT`

## Running with Docker

### Prerequisites

- Docker (Docker Compose is optional)
- (Optional, for local non-Docker builds) JDK 21 + Maven wrapper (`./mvnw`)
- Make sure that you are running the commands from the project root directory.

### 1) Start PostgreSQL (and optional pgAdmin)

#### Using Docker

**PostgreSQL network**

```bash
docker network create network.postgres
```

**PostgreSQL database**

```bash
docker run -d \
  --name postgres \
  --network network.postgres \
  -p 0.0.0.0:58100:5432 \
  -e POSTGRES_USER=rs2 \
  -e POSTGRES_PASSWORD=Anything \
  -e POSTGRES_DB=rs2_database \
  postgres:18.3
```

#### Using Docker Compose (if installed)

```bash
docker compose up -d
```

### 2) Build service images

#### authorization service

**Using Docker**

```bash
docker image build . \
    -f authorization-service/Dockerfile \
    -t authorization-service
```

**Using Docker Compose (if installed)**

```bash
docker compose \
    -f authorization-service/compose.yml \
    --profile build \
    build
```

#### transaction ledger service

**Using Docker**

```bash
docker image build . \
    -f transaction-ledger-service/Dockerfile \
    -t transaction-service
```

**Using Docker Compose (if installed)**

```bash
docker compose \
    -f transaction-ledger-service/compose.yml \
    --profile build \
    build
```

These commands produce local images named `authorization-service` and `transaction-service`.

### 3) Run services

#### Authorization service

**Using Docker**

```bash
docker run --rm --name authorization_service -d \
  --network host \
  -e DATABASE_HOST=localhost \
  -e DATABASE_PORT=58100 \
  -e DATABASE_NAME=rs2_database \
  -e DATABASE_USERNAME=rs2 \
  -e DATABASE_PASSWORD=Anything \
  -e JWT_KEY_SECRET=ACD53F6EA8A9A5A7E553ACA74CF71CCD3238508CC17AF2CCD3504163667FB265 \
  authorization-service --spring.profiles.active=dev
```

**Using Docker Compose (if installed)**

```bash
docker compose \
    -f authorization-service/compose.yml \
    --profile dev \
    up -d
```

#### Transaction ledger service

**Using Docker**

```bash
docker run --rm --name transaction_service -d \
  --network host \
  -e DATABASE_HOST=localhost \
  -e DATABASE_PORT=58100 \
  -e DATABASE_NAME=rs2_database \
  -e DATABASE_USERNAME=rs2 \
  -e DATABASE_PASSWORD=Anything \
  -e AUTHORIZATION_SERVICE_HOST=localhost \
  -e AUTHORIZATION_SERVICE_PORT=8000 \
  transaction-service --spring.profiles.active=dev
```

**Using Docker Compose (if installed)**

```bash
docker compose \
    -f transaction-ledger-service/compose.yml \
    --profile dev \
    up -d
```

> These examples use `--network host` and `localhost` addresses. If you run containers on a different Docker network, update hostnames/ports
> accordingly.

### 4) Verify the services

Once running:

- Authorization Service base URL: `http://localhost:8000`
- Transaction Ledger Service base URL: `http://localhost:8010`
- Swagger UI (if enabled by Springdoc defaults):
  - `http://localhost:8000/swagger-ui.html`
  - `http://localhost:8010/swagger-ui.html`

## API surface (summary)

### Authorization Service
- `POST /v1/users/registration` — register a user
- `GET /v1/users/activation?token=...` — activate a user
- `POST /v1/users/login` — login and receive tokens
- `POST /v1/token/verify` — verify access token
- `POST /v1/token/refresh` — refresh access token
- `GET/POST/PATCH/DELETE /v1/accounts...` — account management (admin role)

### Transaction Ledger Service
- `GET /v1/transactions` — list transactions (authenticated)
- `POST /v1/transactions` — create transaction (authenticated)
- `GET /v1/transactions/{id}` — get transaction details (authenticated)

## Local development (without Docker)

You can build the whole project from the repository root:

```bash
./mvnw clean package
```

To run a service locally, provide the required environment variables and start the specific Spring Boot module (for example from your IDE, or by running the built jar with the appropriate env vars).