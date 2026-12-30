# pex-sql-dialect-postgresql — Requirements (historical)

Append-only, commit-based. Current state lives in README / ARCHITECTURE / COMPLIANCE.

## unify_0_2_0 — Phase 4B: pluggable dialect split

- Split out of `pex-sql-dialects` into its own deployable module
  (deployable unit; per-dialect testing home). Same `ssg.pex.sql.dialects.postgresql` package (split jar, source-compatible
  for consumers of the public API).
- Added the pluggable `SqlDialect` SPI: `PostgresqlDialect` registered via
  `META-INF/services/ssg.pex.sql.dialects.SqlDialect`; resolved at
  `DialectDatabase` construction (fail-fast, ServiceLoader discovery).
- Test policy: golden parse + function-table + end-to-end suites in this
  module; cross-dialect compliance in pex-sql-dialects-integration-tests.
  Coverage floor: see root `build.gradle.kts` `coverageFloors`.
