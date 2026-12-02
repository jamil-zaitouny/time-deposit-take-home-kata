# Spec: XA Bank Time Deposit Service (Kotlin)

## Goal

Refactor Kotlin `TimeDeposit` interest calculation into an extensible Hexagonal Architecture with zero breaking changes, exposing strictly two REST endpoints backed by PostgreSQL, Flyway, contract-first OpenAPI, Testcontainers, and ArchUnit.

## Immutable Domain Contract & Interest Rules

- **Contracts**: Keep `TimeDeposit(id, planType, balance, days)` untouched and `TimeDepositCalculator.updateBalance(xs: List<TimeDeposit>)` (with no-arg constructor) behaviorally identical.
- **Rules**:
  - First 30 days (`days <= 30`): `0.0` interest for all plans.
  - `basic`: `days > 30` → `balance * 0.01 / 12`.
  - `student`: `30 < days < 366` → `balance * 0.03 / 12`.
  - `premium`: `days > 45` → `balance * 0.05 / 12`.
  - Unknown `planType`: `0.0` interest.
  - Rounding: `BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).toDouble()` added to `balance`.
- **Extensibility**: `InterestPolicy` strategy implementations (`Basic`, `Student`, `Premium`) resolved via `InterestPolicyRegistry` so new plans require zero edits to `TimeDepositCalculator`.

## API Contract (`kotlin/src/main/resources/static/openapi.yaml`)

- **`GET /api/v1/time-deposits`** → `200 OK`, JSON array ordered by `id` with `{ id, planType, balance, days, withdrawals: [{ id, amount, date }] }`.
- **`POST /api/v1/time-deposits/update-balances`** → `204 No Content`; loads all deposits, applies `TimeDepositCalculator.updateBalance`, and persists updates atomically.
- **Docs UI**: Swagger UI at `/swagger-ui/index.html` wired directly to `/openapi.yaml`.

## Database Schema (PostgreSQL 16 + Flyway)

- **`"timeDeposits"`**: `id` (PK identity), `"planType"` (`VARCHAR(50) NOT NULL`), `days` (`INTEGER NOT NULL`), `balance` (`NUMERIC(19, 2) NOT NULL`).
- **`withdrawals`**: `id` (PK identity), `"timeDepositId"` (FK → `"timeDeposits"(id)` `NOT NULL`), `amount` (`NUMERIC(19, 2) NOT NULL`), `date` (`DATE NOT NULL`).
- **Seeding**: Optional local seed in `classpath:db/seed`; excluded from the `test` profile.

## Hexagonal Package Boundaries

- `org.ikigaidigital` — immutable `TimeDeposit`, `TimeDepositCalculator`, and `TimeDepositApplication`.
- `org.ikigaidigital.domain..` — pure Kotlin models (`Withdrawal`, `TimeDepositWithWithdrawals`) and `interest/*` policies (zero framework imports).
- `org.ikigaidigital.application..` — inbound ports, outbound `TimeDepositRepository`, and pure Kotlin services (`GetTimeDepositsService`, `UpdateTimeDepositBalancesService`).
- `org.ikigaidigital.infrastructure..` — OpenAPI REST adapter (`adapter.inbound.rest`), `JdbcTimeDepositRepository` using `JdbcTemplate` (`adapter.outbound.persistence`), and Spring wiring + `TransactionalUpdateTimeDepositBalancesUseCase` (`config`).
