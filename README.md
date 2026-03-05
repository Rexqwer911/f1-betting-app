# F1 Betting App

Formula 1 Betting Service — modular monolith built with Hexagonal Architecture (Ports & Adapters).

## Table of Contents

- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [How to Run](#how-to-run)
- [Configuration](#configuration)
- [API Reference](#api-reference)
- [Architecture](#architecture)
- [Database Schema](#database-schema)
- [Seed Data](#seed-data)
- [Error Handling](#error-handling)
- [Testing](#testing)

---

## Technology Stack

| Component       | Technology                          |
|-----------------|-------------------------------------|
| Language        | Java 21                             |
| Framework       | Spring Boot 3.5                     |
| Persistence     | Spring Data JPA + PostgreSQL 16     |
| Migrations      | Flyway                              |
| API Docs        | SpringDoc OpenAPI (Swagger UI)      |
| JSON            | Jackson + JSR-310 (Java Time)       |
| Validation      | Jakarta Bean Validation             |
| Boilerplate     | Lombok                              |
| Testing         | JUnit 5 + Spring Boot Test + H2     |
| Build           | Maven (Maven Wrapper included)      |
| Infrastructure  | Docker Compose                      |

---

## Prerequisites

- **Java 21**
- **Maven** (or use `./mvnw` / `mvnw.cmd` wrappers included in the repo)
- **Docker** and **Docker Compose**

---

## How to Run

```bash
# 1. Start PostgreSQL in Docker
docker-compose up -d

# 2. Run the application (Flyway migrations are applied automatically on startup)
./mvnw spring-boot:run
```

The application starts on **http://localhost:8080**.

Interactive API documentation (Swagger UI) is available at:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON spec:
```
http://localhost:8080/api-docs
```

---

## Configuration

All settings are in `src/main/resources/application.yml`. The most important ones can be overridden via environment variables:

| Environment Variable  | Default                              | Description                        |
|-----------------------|--------------------------------------|------------------------------------|
| `DB_URL`              | `jdbc:postgresql://localhost:5432/f1betting` | JDBC connection URL          |
| `DB_USERNAME`         | `f1user`                             | Database username                  |
| `DB_PASSWORD`         | `f1pass`                             | Database password                  |
| `PROVIDER_BASE_URL`   | `https://api.openf1.org/v1`          | OpenF1 external API base URL       |

The Docker Compose file uses the same default credentials, so no additional setup is needed for local development.

---

## API Reference

### Users — `POST /users`

Creates a new user with an initial balance of **100.00 EUR**.

```bash
curl -X POST http://localhost:8080/users
```

**Response `201 Created`:**
```json
{
  "id": 1,
  "balance": 100.00,
  "createdAt": "2024-03-01T10:00:00"
}
```

---

### Users — `GET /users/{id}/balance`

Returns the current balance for a user.

```bash
curl http://localhost:8080/users/1/balance
```

**Response `200 OK`:**
```json
{
  "userId": 1,
  "balance": 245.50
}
```

---

### Events — `GET /events`

Returns F1 sessions with drivers and their indicative odds. Data is fetched live from the **OpenF1 API** (`https://api.openf1.org/v1`). Sessions are **not** stored in the database.

All query parameters are optional.

| Parameter     | Type    | Description                                  | Constraints             |
|---------------|---------|----------------------------------------------|-------------------------|
| `year`        | Integer | Season year to filter by                     | 1950 – current year     |
| `country`     | String  | Country name (e.g. `Italy`, `Bahrain`)       | —                       |
| `sessionType` | String  | Session type (e.g. `Race`, `Qualifying`)     | —                       |

```bash
# All sessions
curl "http://localhost:8080/events"

# Filter by year and session type
curl "http://localhost:8080/events?year=2024&sessionType=Race"

# Filter by country
curl "http://localhost:8080/events?country=Bahrain"
```

**Response `200 OK`:**
```json
[
  {
    "sessionId": "9158",
    "year": 2024,
    "country": "Bahrain",
    "sessionType": "Race",
    "drivers": [
      { "driverId": "VER", "fullName": "Max Verstappen", "odds": 3 },
      { "driverId": "HAM", "fullName": "Lewis Hamilton",  "odds": 2 }
    ]
  }
]
```

> **Note:** Odds shown here are indicative — they are re-generated on each `/events` call. The odds locked at bet-placement time are stored with the bet and never change.

---

### Bets — `POST /bets`

Places a bet for a user on a driver in a specific F1 session.

- Validates that the driver participates in the given session (via OpenF1 API).
- Validates that the session does not already have a registered outcome.
- Generates odds (randomly: `2`, `3`, or `4`) and stores them immutably with the bet.
- Immediately debits the bet amount from the user's balance using a pessimistic write lock (`SELECT FOR UPDATE`).

```bash
curl -X POST http://localhost:8080/bets \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "sessionId": "9197", "driverId": "NOR", "amount": 20.00}'
```

**Request body:**

| Field       | Type        | Required | Description                         |
|-------------|-------------|----------|-------------------------------------|
| `userId`    | Long        | ✅        | Existing user ID                    |
| `sessionId` | String      | ✅        | OpenF1 session key                  |
| `driverId`  | String      | ✅        | Driver identifier (e.g. `VER`)      |
| `amount`    | BigDecimal  | ✅        | Positive amount (max 8 digits, 2 dp)|

**Response `201 Created`:**
```json
{
  "id": 7,
  "userId": 1,
  "sessionId": "9197",
  "driverId": "NOR",
  "odds": 3,
  "amount": 20.00,
  "status": "PENDING",
  "createdAt": "2024-03-23T10:30:00"
}
```

**Bet statuses:** `PENDING` → `WON` or `LOST` (set automatically when an outcome is registered).

---

### Outcomes — `POST /outcomes`

Registers the winner of an F1 session. After the transaction is committed, automatically settles all `PENDING` bets for that session:

- Winning bets → status `WON`, prize (`amount × odds`) credited to user balance.
- Losing bets → status `LOST`, no credit.

Each bet is settled in its own independent transaction (`REQUIRES_NEW`), so a failure to settle one bet does not block others.

```bash
curl -X POST http://localhost:8080/outcomes \
  -H "Content-Type: application/json" \
  -d '{"sessionId": "9197", "winnerDriverId": "NOR"}'
```

**Request body:**

| Field           | Type   | Required | Description                          |
|-----------------|--------|----------|--------------------------------------|
| `sessionId`     | String | ✅        | OpenF1 session key                   |
| `winnerDriverId`| String | ✅        | Driver ID of the race winner         |

**Response `201 Created`:**
```json
{
  "sessionId": "9197",
  "winnerDriverId": "NOR",
  "processedAt": "2024-03-23T15:00:00"
}
```

---

## Architecture

The system is a **modular monolith** using **Hexagonal Architecture** (Ports & Adapters pattern). Each module has a strict internal structure:

```
modules/
├── betting/
│   ├── domain/         # Bet entity, business rules
│   ├── application/    # Use cases, services, commands, DTOs, event handlers
│   └── ports/outgoing/ # BetRepositoryPort
├── events/
│   ├── domain/         # Session, Driver value objects (not persisted)
│   ├── application/    # Use cases, services, DTOs
│   └── ports/outgoing/ # EventProviderPort, OddsCalculationPort
├── outcome/
│   ├── domain/         # Outcome entity
│   ├── application/    # Use cases, services, commands, DTOs
│   └── ports/outgoing/ # OutcomeRepositoryPort
└── user/
    ├── domain/         # User entity, UserTransaction entity, TransactionType enum
    ├── application/    # Use cases, services, commands, DTOs
    └── ports/outgoing/ # UserRepositoryPort
```

### Adapters

| Adapter                    | Implements              | Description                                             |
|----------------------------|-------------------------|---------------------------------------------------------|
| `OpenF1ProviderAdapter`    | `EventProviderPort`     | Fetches sessions and drivers from the OpenF1 REST API with retry logic (4 attempts, 500 ms base delay) |
| `RandomOddsAdapter`        | `OddsCalculationPort`   | Generates random odds: `2`, `3`, or `4`                |
| `JpaBetRepositoryAdapter`  | `BetRepositoryPort`     | Spring Data JPA persistence for `Bet`                  |
| `JpaOutcomeRepositoryAdapter` | `OutcomeRepositoryPort` | Spring Data JPA persistence for `Outcome`           |
| `JpaUserRepositoryAdapter` | `UserRepositoryPort`    | Spring Data JPA persistence for `User` + `UserTransaction` |

### Key Design Decisions

| Decision | Details |
|---|---|
| **Sessions not persisted** | F1 session data is always fetched live from the OpenF1 API. The DB only stores bets, outcomes, and users. |
| **Immutable odds** | Odds are generated once at bet-placement time and stored with the bet. They never change. |
| **Denormalized balance** | `User.balance` is a denormalized cache, always kept in sync with the `user_transactions` ledger. |
| **Pessimistic locking** | `SELECT FOR UPDATE` is used when debiting a user's balance to prevent concurrent overdrafts. |
| **Independent bet settlement** | `BetSettlementService` runs with `Propagation.REQUIRES_NEW` — each bet is settled in its own transaction, so one failure cannot roll back others. |
| **Post-commit settlement trigger** | `OutcomeSettlementHandler` listens for `OutcomeRegisteredEvent` with `@TransactionalEventListener(AFTER_COMMIT)` — settlement only starts after the outcome is durably persisted. |
| **Request logging** | `RequestLoggingFilter` logs all incoming HTTP requests. |
| **Validation** | Custom `@MaxCurrentYear` constraint prevents filtering by a future season year. |

### Event Flow: Registering an Outcome

```
POST /outcomes
  └─► OutcomeServiceImpl.registerOutcome()
        ├─ Validates session exists (OpenF1 API)
        ├─ Validates winnerDriverId is in session
        ├─ Saves Outcome to DB
        ├─ Publishes OutcomeRegisteredEvent
        └─ Commits transaction
              └─► OutcomeSettlementHandler.onOutcomeRegistered()  [AFTER_COMMIT]
                    └─ For each PENDING bet in session:
                          └─► BetSettlementService.settleBet()  [REQUIRES_NEW]
                                ├─ WON: bet.win() + credit prize to user
                                └─ LOST: bet.lose()
```

### Bet Placement Flow

```
POST /bets
  └─► PlaceBetService.placeBet()
        ├─ Check session not closed (OutcomeService.isSessionClosed)
        ├─ Validate driverId exists in session (OpenF1 API)
        ├─ Generate odds (RandomOddsAdapter)
        ├─ Save Bet (status=PENDING)
        └─ Debit user balance (SELECT FOR UPDATE → UserTransaction BET_DEBIT)
```

---

## Database Schema

### `users`
| Column       | Type             | Notes                        |
|--------------|------------------|------------------------------|
| `id`         | BIGSERIAL PK     |                              |
| `balance`    | DECIMAL(10,2)    | `CHECK (balance >= 0)`       |
| `created_at` | TIMESTAMP        |                              |

### `user_transactions`
| Column         | Type           | Notes                                            |
|----------------|----------------|--------------------------------------------------|
| `id`           | BIGSERIAL PK   |                                                  |
| `user_id`      | BIGINT FK      | References `users`                               |
| `type`         | VARCHAR(20)    | `DEPOSIT`, `BET_DEBIT`, `BET_CREDIT`             |
| `amount`       | DECIMAL(10,2)  |                                                  |
| `balance_after`| DECIMAL(10,2)  | Snapshot of balance after this transaction       |
| `reference_id` | VARCHAR(255)   | Bet ID for `BET_DEBIT` / `BET_CREDIT`; NULL for `DEPOSIT` |
| `created_at`   | TIMESTAMP      |                                                  |

### `bets`
| Column       | Type           | Notes                                     |
|--------------|----------------|-------------------------------------------|
| `id`         | BIGSERIAL PK   |                                           |
| `user_id`    | BIGINT FK      | References `users`                        |
| `session_id` | VARCHAR(255)   | OpenF1 session key                        |
| `driver_id`  | VARCHAR(255)   | Driver identifier                         |
| `odds`       | INT            | `CHECK (odds IN (2, 3, 4))`               |
| `amount`     | DECIMAL(10,2)  | `CHECK (amount > 0)`                      |
| `status`     | VARCHAR(20)    | `PENDING`, `WON`, `LOST`                  |
| `created_at` | TIMESTAMP      |                                           |

Indexes: `(session_id, status)` for fast settlement queries; `(user_id)` for user queries.

### `outcomes`
| Column             | Type        | Notes                         |
|--------------------|-------------|-------------------------------|
| `session_id`       | VARCHAR PK  | OpenF1 session key (unique)   |
| `winner_driver_id` | VARCHAR(255)| Driver ID of the race winner  |
| `processed_at`     | TIMESTAMP   |                               |

---

## Seed Data

The database is pre-loaded (`V5__seed_data.sql`) with real 2024 season data from the OpenF1 API for local development and testing:

**Users:**
| ID | Balance  | Note                    |
|----|----------|-------------------------|
| 1  | 245.50   | Active bettor           |
| 2  | 80.00    | Newcomer                |
| 3  | 0.00     | Spent entire balance    |

**Closed sessions (outcome registered):**
| Session Key | Race            | Winner |
|-------------|-----------------|--------|
| `9158`      | Bahrain GP 2024 | `VER`  |
| `9165`      | Saudi Arabia GP 2024 | `VER` |

**Open session (available for testing):**
| Session Key | Race               | Status    |
|-------------|--------------------|-----------|
| `9197`      | Australian GP 2024 | `PENDING` — no outcome yet |

You can place new bets on session `9197` and then register an outcome to trigger the full settlement flow.

---

## Error Handling

All errors are returned in a consistent JSON format:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "User with id 99 not found"
}
```

| HTTP Status | Cause                                                        |
|-------------|--------------------------------------------------------------|
| `400`       | Invalid input, validation error, driver not in session       |
| `404`       | User, session, or bet not found                              |
| `409`       | Outcome already registered for session; session already closed |
| `422`       | Insufficient user balance                                    |
| `502`       | OpenF1 external API unavailable                              |
| `500`       | Unexpected server error                                      |

---

## Testing

The project contains unit and integration tests covering all layers:

```bash
./mvnw test
```

Tests use an **in-memory H2 database** (configured in `src/test/resources/application-test.yml`) so no running PostgreSQL instance is required.

**Test coverage includes:**
- `BetControllerTest`, `EventControllerTest`, `OutcomeControllerTest`, `UserControllerTest` — REST layer
- `BetTest`, `UserTest` — Domain entity business logic
- `BetSettlementServiceTest`, `PlaceBetServiceTest`, `OutcomeServiceImplTest`, `OutcomeSettlementHandlerTest`, `ListEventsServiceTest`, `UserServiceImplTest` — Application services
- `MaxCurrentYearValidatorTest`, `MoneyUtilsTest` — Shared utilities
