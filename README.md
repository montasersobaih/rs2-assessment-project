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
- **Port (default):** `9000`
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
  - PostgreSQL via Spring Data JPA/Hibernate
  - Schema managed with `ddl-auto: update`

#### Transaction Ledger Service (`transaction-ledger-service`)
- **Port (default):** `9010`
- **Responsibilities:**
  - Create and list transactions (`/v1/transactions`)
  - Fetch a transaction by ID (`/v1/transactions/{id}`)
- **Security:**
  - Stateless Spring Security configuration
  - Requests are authenticated via a JWT verification filter
  - The filter verifies tokens by calling the authorization service endpoint configured at `spring.security.jwt.token-verify-url`
- **Persistence:**
  - PostgreSQL via Spring Data JPA/Hibernate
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
- JWT access token validity: `900s`
- JWT refresh token validity: `1440s`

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

> Note: The compose files in this repository are simple and partially environment-specific (for example, `network_mode: host` and hardcoded values in the root `compose.yml`). Review and adjust them for your machine/network before use.

### Prerequisites

- Docker and Docker Compose
- (Optional, for local non-Docker builds) JDK 21 + Maven wrapper (`./mvnw`)

### 1) Start PostgreSQL (and optional pgAdmin)

The root `compose.yml` defines:
- `postgres-service` (Postgres 18.3, exposed on host port `58100`)
- `pgadmin-service` (pgAdmin, exposed on host port `15000`)

Start the database services:

```bash
docker compose -f compose.yml up -d
```

This creates a Postgres instance with the default credentials defined in `compose.yml`

### 2) Build service images

Each service has its own `compose.yml` with a `build` profile. Build from the **repository root** context (the Dockerfiles copy the whole workspace and package the selected module).

Build authorization service image:

```bash
docker compose -f authorization-service/compose.yml --profile build build
```

Build transaction ledger service image:

```bash
docker compose -f transaction-ledger-service/compose.yml --profile build build
```

These commands produce local images named `authorization-service` and `transaction-service` (as defined in the service compose files).

### 3) Run services

The provided service compose files use `network_mode: host` and run with `--spring.profiles.active=dev`, but they do **not** define required environment variables. You must supply the environment variables listed above when running.

```bash
# Authorization service
docker run --rm --name authorization_service \
  --network host \
  -e DATABASE_HOST=localhost \
  -e DATABASE_PORT=58100 \
  -e DATABASE_NAME=rs2_database \
  -e DATABASE_USERNAME=rs2 \
  -e DATABASE_PASSWORD=Anything \
  -e JWT_KEY_SECRET=change-me \
  authorization-service --spring.profiles.active=dev

# Transaction ledger service
docker run --rm --name transaction_service \
  --network host \
  -e DATABASE_HOST=localhost \
  -e DATABASE_PORT=58100 \
  -e DATABASE_NAME=rs2_database \
  -e DATABASE_USERNAME=rs2 \
  -e DATABASE_PASSWORD=Anything \
  -e AUTHORIZATION_SERVICE_HOST=localhost \
  -e AUTHORIZATION_SERVICE_PORT=9000 \
  transaction-service --spring.profiles.active=dev
```

> If you are not using host networking, replace `--network host` with an appropriate Docker network and use container/service DNS names instead of `localhost`.

### 4) Verify the services

Once running:

- Authorization Service base URL: `http://localhost:9000`
- Transaction Ledger Service base URL: `http://localhost:9010`
- Swagger UI (if enabled by Springdoc defaults):
  - `http://localhost:9000/swagger-ui.html`
  - `http://localhost:9010/swagger-ui.html`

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

## Notes / known repository details

- The root `README.md` was minimal; this document reflects the current code/configuration in the repository.
- The root `compose.yml` contains environment-specific values (e.g. database host and a JWT secret). Treat them as examples and replace secrets for real use.
- The `transaction-ledger-service` Dockerfile exposes port `8010`, but the application is configured to run on port `9010` (`server.port=9010`). Use the configured application port when running the container.
- Both services use `ddl-auto: update` and the authorization service runs SQL init from `classpath:datasource/initial-data.sql`.
