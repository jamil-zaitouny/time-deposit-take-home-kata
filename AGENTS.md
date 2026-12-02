# AGENTS.md — AI Coding Harness

Lightweight Spec-Driven Development (SDD) harness inspired by Matt Pocock: lock requirements in `sdd/spec.md`, slice work in `sdd/slices.md`, verify with tests before refactoring, and log recurring traps below.

## Non-Negotiable Constraints

- **Immutable contracts**: Never modify `kotlin/src/main/kotlin/org/ikigaidigital/TimeDeposit.kt`; preserve `TimeDepositCalculator` no-arg constructor, `updateBalance(xs: List<TimeDeposit>)` signature, and exact `BigDecimal(double).setScale(2, RoundingMode.HALF_UP)` behavior.
- **Strictly two endpoints**: Only `GET /api/v1/time-deposits` and `POST /api/v1/time-deposits/update-balances` (no CRUD, health, or actuator routes).
- **Hexagonal boundaries**: Zero framework/SQL/JSON/OpenAPI imports in `domain..` or `application..`; no inbound↔outbound adapter coupling; no package cycles (enforced by `HexagonalArchitectureTest`).
- **Contract-first OpenAPI**: `kotlin/src/main/resources/static/openapi.yaml` is the single source of truth; controllers implement generated `openapi-generator-maven-plugin` interfaces.
- **Clean code**: Small, single-responsibility classes/methods; zero comments in production Kotlin; centralize rationale in `ASSUMPTIONS.md`.
- **Testing discipline**:
  - Use **Given-When-Then** format (`given ... when ... then ...` with `// given`, `// when`, `// then`) so tests act as living behavioral documentation for both humans and future AI agents.
  - Characterization tests assert literal expected values (never re-implement formulas) and must pass on untouched code before refactoring.
  - Verify migrations, rollback, raw JSON schemas, two-endpoint routing, and Swagger config against real PostgreSQL via Testcontainers.

## Verification & Workflow

- **Commands** (from `kotlin/`, Java 21+): `./mvnw test` and `./mvnw clean verify`.
- **Loop**: Read `sdd/spec.md` & `sdd/slices.md` → write/run tests first → implement minimal code → verify green → one atomic commit per slice (never push without user instruction).

## Learned Guardrails

- **Toolchain**: Use `./mvnw` inside `kotlin/`, `jvmTarget = 21`, and ArchUnit `1.5.1+` for JDK 25/26 compatibility.
- **PostgreSQL casing**: Double-quote camelCase identifiers (`"timeDeposits"`, `"planType"`, `"timeDepositId"`) in Flyway SQL and JDBC queries.
- **Clean test DB**: Keep sample seed data in `classpath:db/seed` and disable it in the `test` profile.
- **Rounding parity**: Lock IEEE-754 midpoint cases (`basic` `102.00` → `102.09`, `126.00` → `126.10`) pre-refactor and preserve `BigDecimal(double)` in `InterestRounder`.
- **Bean wiring**: Keep read/write use-case services separate and avoid registering duplicate beans for the same inbound port interface.
- **Colima + Testcontainers**: Set `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock` on macOS Colima.
- **Atomic staging**: Always inspect `git diff --cached --stat` before committing so IDE background edits never leak in.
