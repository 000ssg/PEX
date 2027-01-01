# pex-sql-engines — Requirements (historical)

Append-only, commit-based. Current state lives in README / ARCHITECTURE / COMPLIANCE.

## unify_0_2_0 — Phase 4B: pluggable dialect split

- Split out of `pex-sql-dialects` into its own deployable module
  (engine surface is an independent deployment unit: engines are used
  without any vendor dialect, and vice versa). Same
  `ssg.pex.sql.dialects.engines` package (split jar, source-compatible).
- Added the pluggable `SqlDialect` SPI: the four engine adapters registered
  via `META-INF/services/ssg.pex.sql.dialects.SqlDialect`; resolved at
  `DialectDatabase` construction (fail-fast, ServiceLoader discovery).
- `DialectDatabase.engine()` returns the per-database engine instance;
  callers cast to the concrete engine class (replaces the old typed
  accessors).
- Test policy: engine execution + instance-identity tests in this module;
  cross-dialect compliance in pex-sql-dialects-integration-tests.

## Coverage policy (unify_0_2_0 Phase 3/4)

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **80 %** (default).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.
