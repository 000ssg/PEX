# pex-nosql-dialect-mongodb — Requirements (historical)

Append-only, commit-based. Current state lives in README / ARCHITECTURE / COMPLIANCE.

## unify_0_2_0 — Phase 4B: pluggable dialect split

- Split out of `pex-nosql-dialects` into its own deployable module
  (deployable unit; per-dialect testing home). Same
  `ssg.pex.nosql.dialects.mongodb` package (split jar, source-compatible).
- Added the pluggable `NoSqlDialectProvider` SPI: `MongoDbDialectProvider`
  registered via `META-INF/services/ssg.pex.nosql.dialects.NoSqlDialectProvider`;
  resolved at `NoSqlDialectDatabase` construction (fail-fast,
  ServiceLoader discovery).
- `MongoDbFeatureTest` + `NoSqlBenchmarkTest` moved here from
  pex-nosql-dialects (package `ssg.pex.nosql` unchanged).
- Test policy: builder→operator mapping + end-to-end + TTL suites in this
  module; cross-dialect compliance in pex-nosql-dialects-integration-tests.

## Coverage policy (unify_0_2_0 Phase 3/4)

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **60 %** (ratcheted split baseline — 60.87 % (Phase 4B split re-baseline)).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.
