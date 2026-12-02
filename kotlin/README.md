# XA Bank Time Deposit Service (Kotlin)

Hexagonal Architecture implementation using **Kotlin 2.2**, **Spring Boot 3.5**, **Contract-First OpenAPI 3**, **PostgreSQL 16**, **Flyway**, **Testcontainers**, and **ArchUnit**.

## Prerequisites

- **Java 21+** (tested on OpenJDK 25/26; `./mvnw` wrapper included — no local Maven install required)
- **Docker** (Docker Desktop, Colima, or OrbStack)

## Run Locally & Trigger via Swagger UI

1. **Start PostgreSQL**:
   ```bash
   cd kotlin && docker compose up -d
   ```
2. **Start the app** (Flyway auto-creates `"timeDeposits"` + `withdrawals` and seeds 4 sample deposits + 3 withdrawals):
   ```bash
   ./mvnw spring-boot:run
   ```
3. **Open Swagger UI**:
   - UI: `http://localhost:8080/swagger-ui/index.html`
   - Raw OpenAPI spec: `http://localhost:8080/openapi.yaml`
4. **Execute the two endpoints**:
   - `GET /api/v1/time-deposits` → **Try it out** → **Execute** (`200 OK`, seeded balances + nested withdrawals).
   - `POST /api/v1/time-deposits/update-balances` → **Try it out** → **Execute** (`204 No Content`).
   - Re-run `GET /api/v1/time-deposits` → verify persisted updates:
     - Deposit `1` (`basic`, 45d): `1234567.0` → **`1235595.81`**
     - Deposit `2` (`student`, 120d): `5000.0` → **`5012.5`**
     - Deposit `3` (`premium`, 60d): `25000.0` → **`25104.17`**
     - Deposit `4` (`basic`, 15d): `1500.0` → **`1500.0`** (unchanged, `<= 30` days)
5. **Tear down**:
   ```bash
   docker compose down -v
   ```

## Run Verification Suite

```bash
cd kotlin && ./mvnw clean verify
```

> macOS Colima: prefix with `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`.

- **Unit & characterization**: `TimeDepositCalculatorTest`, `InterestPolicyExtensibilityTest`, `TimeDepositServiceTest`, `TimeDepositRestMapperTest`
- **Architecture (ArchUnit)**: `HexagonalArchitectureTest` (8 rules)
- **Integration (Testcontainers PostgreSQL 16)**: `TimeDepositApiIntegrationTest`, `DatabaseMigrationAndTransactionIntegrationTest`

## Package Structure

```text
org.ikigaidigital
├── TimeDeposit.kt                      # Unchanged shared contract
├── TimeDepositCalculator.kt            # Unchanged signature; delegates to policies
├── TimeDepositApplication.kt           # Spring Boot entry point
├── domain/                             # Pure Kotlin (zero framework imports)
│   ├── interest/                       # InterestPolicy + Basic/Student/Premium + Registry + Rounder
│   └── model/                          # Withdrawal, TimeDepositWithWithdrawals
├── application/                        # Pure Kotlin (zero framework imports)
│   ├── port/inbound/                   # GetTimeDepositsUseCase, UpdateTimeDepositBalancesUseCase
│   ├── port/outbound/                  # TimeDepositRepository
│   └── service/                        # GetTimeDepositsService, UpdateTimeDepositBalancesService
└── infrastructure/                     # Frameworks & adapters
    ├── adapter/inbound/rest/           # OpenAPI-generated TimeDepositsApi impl & mapper
    ├── adapter/outbound/persistence/   # JdbcTimeDepositRepository (JdbcTemplate)
    └── config/                         # Bean wiring & TransactionalUpdateTimeDepositBalancesUseCase
```
