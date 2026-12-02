# AI Usage & Harness Documentation

## 1. Tools, Setup & Why

- **Assistant & Environment**: Antigravity (Gemini) in local repo on macOS (OpenJDK 25/26, Colima Docker).
- **Workflow**: Matt Pocock-inspired **Spec-Driven Development (SDD) + Harness Engineering** — lock intent before coding, ship small verified vertical slices, turn every mistake into a permanent rule or test.
- **Reproducible Harness**:
  - [`AGENTS.md`](./AGENTS.md) — non-negotiable constraints, verification commands, and *Learned Guardrails*.
  - [`sdd/spec.md`](./sdd/spec.md) — locked API, DB, domain, and hexagonal boundary spec.
  - [`sdd/slices.md`](./sdd/slices.md) — vertical slice plan mapped to atomic Conventional Commits.
- **Automated Sensors**:
  - `./mvnw` wrapper for zero-install builds.
  - Given-When-Then literal characterization and behavioral tests (`TimeDepositCalculatorTest`, `TimeDepositServiceTest`) serving as living documentation for both humans and future AI agents.
  - 8 ArchUnit rules (`HexagonalArchitectureTest`).
  - Contract-first OpenAPI codegen (`openapi-generator-maven-plugin`).
  - Real PostgreSQL 16 + Flyway Testcontainers suites (`TimeDepositApiIntegrationTest`, `DatabaseMigrationAndTransactionIntegrationTest`).

## 2. Brief Given to the Agent

> I want to work on the Kotlin solution using Matt Pocock's workflow for inspiration. Let's include ArchUnit tests and Testcontainers integration tests, and use `ASSUMPTIONS.md` to document deeper production concerns we're deliberately leaving out of scope here (like ADRs, idempotency, observability, feature flags, and shadow releases). Maybe we should take an SDD approach with an `sdd/` folder — not sure if that's useful here? I also want clean code: no comments, small methods, usable end-to-end, and hexagonal architecture. For the database, I'm not sure whether an in-memory DB or a real database makes more sense. What do you think?

## 3. Key Prompts Used

1. **Supply-chain check**: `Are we sure this project has no security issues or suspicious files?` (audited all files, lockfiles, and manifests before running commands). --> Can't be too safe nowadays :-) 
2. **Architecture & scope brief**: The brief in Section 2 above.
3. **Spec alignment (4 decisions)**: Spring Boot + JDBC + Flyway + PostgreSQL; contract-first OpenAPI + Swagger UI; Maven + `./mvnw`; Testcontainers + ArchUnit now and deeper production topics in `ASSUMPTIONS.md`.
4. **Execution & commits**: `Go for it — use Conventional Commits and keep each commit focused (around 500 lines max).`
5. **BDD & backpressure**: `Switch tests to Given-When-Then and run 5 rounds of backpressure` + cleanup audit against the assessment tips.

## 4. AI-Assisted Parts & Why

- **Harness & Spec (`AGENTS.md`, `sdd/`)**: AI drafted spec/slices from `README.md`; I locked all architectural choices upfront.
- **Domain Refactor & Characterization Tests**: AI generated literal boundary matrix and extracted `InterestPolicy` strategies (`Basic`, `Student`, `Premium`, `Registry`, `Rounder`).
- **API, Persistence & Tests**: AI scaffolded `openapi.yaml`, Flyway migrations, `JdbcTimeDepositRepository`, Spring wiring, ArchUnit, and Testcontainers tests, running `./mvnw test` / `./mvnw verify` per slice.
- **Docs (`ASSUMPTIONS.md`, `kotlin/README.md`, `AI_USAGE.md`)**: AI structured docs from verified outputs; I steered production-readiness scope and conciseness.

## 5. Agent Corrections & Harness Updates

- **Correction 1 — `BigDecimal(double)` midpoint rounding**:
  - *Mistake*: Assumed decimal half-up values (`102.08`, `126.11`, `12060.08`) in characterization tests.
  - *Caught by*: Running `./mvnw test` against untouched `TimeDepositCalculator.kt` before refactoring (binary `BigDecimal(double)` yields `102.09`, `126.10`, `12060.07`).
  - *Prevention*: Locked exact literals in `TimeDepositCalculatorTest` and added an `AGENTS.md` rule requiring `BigDecimal(double)` preservation and pre-refactor characterization runs.
- **Correction 2 — Redundant Spring DI wiring & dual JDBC clients**:
  - *Mistake*: Initial multi-port `TimeDepositService` caused `NoUniqueBeanDefinitionException`; later audit flagged double service instantiation and injecting both `JdbcClient` and `JdbcTemplate`.
  - *Caught by*: Wiring audit and full Spring context boot in `TimeDepositApiIntegrationTest`.
  - *Prevention*: Split into `GetTimeDepositsService` + `UpdateTimeDepositBalancesService`, simplified repository to `JdbcTemplate` only, and added a Spring wiring guardrail to `AGENTS.md`.
- **Correction 3 — Swagger UI `404`, ArchUnit JDK 26 & Colima socket**:
  - *Mistake*: `springdoc.api-docs.enabled=false` broke Swagger UI (`404`); ArchUnit `1.4.1` warned on JDK 26; Testcontainers needed Colima's Docker socket override.
  - *Caught by*: `TimeDepositApiIntegrationTest` and `./mvnw verify` logs.
  - *Prevention*: Switched to `disable-swagger-default-url=true`, bumped ArchUnit to `1.5.1`, added Colima env var + pre-commit `git diff --cached --stat` guardrails to `AGENTS.md`.

## 6. How We Proved `updateBalance` Behaves Identically

- **Locked baseline pre-refactor**: 23 Given-When-Then literal assertions in `TimeDepositCalculatorTest` (zero formula re-implementation) covering all plans, boundaries (`-1`, `0`, `30`, `31`, `45`, `46`, `365`, `366`, `400`, `500`), unknown/wrong-case plans, zero/empty/batch, compounding, fractional cents (`1000.55`), and `BigDecimal(double)` midpoints (`102.00`, `126.00`).
- **Verified on untouched code**: Ran `./mvnw clean test` on original `TimeDepositCalculator.kt` — 23/23 green before refactoring.
- **Refactored & re-verified**: Extracted `domain/interest/*` without touching `TimeDeposit.kt`, `updateBalance` signature, or characterization tests; re-verified via `./mvnw clean verify` (46/46 tests green) plus live Docker + fat JAR `curl` smoke test.
- **Backpressure passes**: Hardened duplicate-plan rejection, empty-read/write DB guards, 8 ArchUnit rules (including cycle checks), full-package two-endpoint controller scan + `405` checks, Flyway seed/sequence + rollback integration tests, and zero-comment / zero-warning static checks.

## 7. Optional: Cost & Model Recommendation

- **Approximate Spend**: Covered under standard monthly AI assistant subscription (~$1–$2 API-equivalent for a focused multi-slice session).
- **Recommended Models**: Frontier reasoning model (Gemini Pro / Claude Opus / GPT-5 class) for spec grilling, edge-case detection, and code review; fast coding model (Gemini Flash / Claude Sonnet class) for slice execution once `AGENTS.md` and automated test sensors are locked.
