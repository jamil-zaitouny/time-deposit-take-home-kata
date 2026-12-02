# Assumptions & Production Considerations

All design assumptions live here instead of inline code comments to keep production code concise and self-documenting.

## Assumptions Made on Ambiguities

- **Endpoint paths & verbs**: `README.md` leaves URLs/methods open → used `GET /api/v1/time-deposits` (`200 OK`) and `POST /api/v1/time-deposits/update-balances` (`204 No Content`) because repeated interest accrual is non-idempotent (`POST` over `PUT`).
- **Two endpoints vs. Swagger UI**: Both a strict 2-endpoint cap and Swagger testing are required → exposed strictly two business endpoints (enforced in tests) and served `/openapi.yaml` + `/swagger-ui/index.html` purely as docs tooling.
- **Nested `withdrawals` JSON**: Withdrawal payload fields aren't listed → returned `{ id, amount, date }` since `timeDepositId` is redundant when nested under its parent deposit (still enforced as a DB foreign key).
- **Database & identifier casing**: No RDBMS is mandated, while schema names are camelCase → chose PostgreSQL 16 + Flyway with double-quoted identifiers (`"timeDeposits"`, `"planType"`, `"timeDepositId"`) to preserve exact names and pair with Testcontainers.
- **Local seed data**: No write/create endpoint is allowed → placed sample data in `classpath:db/seed` (enabled locally for immediate `GET` → `POST` → `GET` Swagger testing; disabled in the `test` profile for clean Testcontainers runs).
- **Rounding & `Double` contract**: `TimeDeposit.balance` is an immutable `Double` and legacy code uses `BigDecimal(double)` → preserved `BigDecimal(interest).setScale(2, HALF_UP)` in `InterestRounder` (needed at IEEE-754 midpoints like `basic` `126.00` → `126.10`) and persisted balances as `NUMERIC(19, 2)`.
- **Ordering & empty DB**: Sort order and empty-table behavior aren't specified → ordered by ascending `id`; empty DB returns `[]` (`200`) on `GET` (skipping the withdrawals query) and `204` no-op on `POST`.
- **Repeated updates & `days`**: Unclear whether `POST` advances `days` or prevents double runs → each `POST` applies one monthly cycle without mutating `days`, matching legacy `updateBalance` verbatim.
- **Plan matching**: Unclear how unknown or differently cased `planType` values behave → kept exact lowercase matching (`basic`, `student`, `premium`) with `0.0` interest for unknown plans.
- **Comments vs. Clean Code**: `README.md` mentions code comments alongside `ASSUMPTIONS.md` → kept production code comment-free with small, self-documenting methods, Given-When-Then tests as living documentation for both humans and future AI agents, and centralized design rationale here.

## Production Readiness & Intentionally Deferred Concerns

Intentionally omitted to avoid overengineering this take-home, but prioritized before production:

- **Idempotency & concurrency**: Add billing-period idempotency keys, optimistic locking (`version`) or `SELECT ... FOR UPDATE`, and a distributed lock (e.g., ShedLock) so concurrent/repeated `POST` calls never double-credit interest.
- **Monetary precision**: Migrate `TimeDeposit.balance` from `Double` to `BigDecimal` (or integer minor units + ISO-4217 currency) once contract changes are permitted.
- **Externalized rate schedules**: Kept rates/day thresholds as constants inside each `InterestPolicy` to preserve the standalone no-arg `TimeDepositCalculator()` contract and two-table schema; in production, store versioned DB rate schedules (`effectiveFrom`/`effectiveTo`, plus locked origination rates for fixed products) rather than static config so rate changes are audited without redeployment, while keeping `InterestPolicy` open for non-linear rules (tiers, step-ups, penalties).
- **Append-only ledger**: Record immutable interest-accrual entries with timestamps and calculation metadata alongside balance updates for auditing and reconciliation.
- **Batch scaling & pagination**: Replace full-table in-memory loads with keyset-paginated chunk processing (e.g., Spring Batch) for updates and cursor pagination on `GET`.
- **Feature flags**: Not needed here since all three plans are unconditionally active; in production, use flags (e.g., OpenFeature / LaunchDarkly) to roll out new `InterestPolicy` plans or promotional rates without redeployment.
- **Shadow releases**: Not needed locally since characterization tests already lock legacy parity; in production, mirror `GET` traffic via gateway/mesh to verify latency and JSON parity, and shadow non-idempotent `POST` calculations in-memory (Scientist pattern) or against an isolated DB snapshot—never blindly mirroring writes to production—to catch balance diffs before cutover.
- **ADRs**: Track major architectural choices (`JdbcTemplate` vs. JPA, contract-first OpenAPI, transactional decorator, precision strategy) in `docs/adr/`.
- **Security & error handling**: Add OAuth2/JWT auth, RBAC on the update endpoint, rate limiting, and RFC 9457 (`ProblemDetail`) responses.
- **Observability**: Expose Actuator probes/Prometheus metrics on an internal management port, structured JSON logs, and OpenTelemetry tracing.
- **CI/CD quality gates**: Run `./mvnw verify`, `ktlint`/`detekt`, OpenAPI breaking-change checks (`oasdiff`), and dependency scanning on every PR.
