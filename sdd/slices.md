# Vertical Slices

Each slice delivers one verified increment mapped to an atomic Conventional Commit.

- **Slice 0 — Harness & Spec**: Add `AGENTS.md`, `sdd/spec.md`, and `sdd/slices.md` before changing code.
- **Slice 1 — Build & Characterization Safety Net**: Add `./mvnw`, upgrade Kotlin/JUnit toolchain, and lock literal-value characterization tests in `TimeDepositCalculatorTest` passing on untouched legacy code.
- **Slice 2 — Domain Strategy Refactor**: Extract `domain/interest/*` (`InterestPolicy`, `Basic`/`Student`/`Premium`, `InterestPolicyRegistry`, `InterestRounder`), refactor `TimeDepositCalculator`, and test custom-policy extensibility.
- **Slice 3 — Application Layer**: Add `Withdrawal`, `TimeDepositWithWithdrawals`, inbound/outbound ports, `GetTimeDepositsService`, `UpdateTimeDepositBalancesService`, and in-memory unit tests.
- **Slice 4 — Persistence & Migrations**: Add PostgreSQL `JdbcTimeDepositRepository` (`JdbcTemplate`), Flyway `V1` schema + `db/seed/V2` sample data, and `docker-compose.yml`.
- **Slice 5 — Contract-First OpenAPI & REST**: Author `openapi.yaml`, generate `TimeDepositsApi` + DTOs, implement controller/mapper/wiring/transactional decorator, and enable Swagger UI.
- **Slice 6 — Architecture & Integration Tests**: Add `HexagonalArchitectureTest` (ArchUnit) and Testcontainers PostgreSQL suites (`TimeDepositApiIntegrationTest`, `DatabaseMigrationAndTransactionIntegrationTest`).
- **Slice 7 — Docs & Verification**: Add `ASSUMPTIONS.md`, `AI_USAGE.md`, and `kotlin/README.md`, then pass `./mvnw clean verify`.
