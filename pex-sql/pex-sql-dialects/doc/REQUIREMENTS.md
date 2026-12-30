# pex-sql-dialects — Requirements & Change History

Append-only, commit-based history. Newest entry at the BOTTOM. Current state
lives in [README.md](../README.md) and [doc/ARCHITECTURE.md](ARCHITECTURE.md)
(+ [doc/COMPLIANCE.md](COMPLIANCE.md) where present) — this file holds
history only (run IDs, dates, iteration records).

---

## Commit: unify_0_2_0 — discipline unification (2026-12-30)

### Change
- Added module `AGENTS.md` + `CLAUDE.md` symlink; `CODE_OVERVIEW.md` renamed to `doc/ARCHITECTURE.md`.
- Seeded this file as the module's append-only history (root project docs
  consolidated into `doc/`; documentation principles cloned from lego-flow).

### References
- root `doc/REQUIREMENTS.md` — global entry for the same commit
- `doc/plans/unify_0_2_0-WIP.md` — effort decisions log

## unify_0_2_0 — Phase 4B: pluggable dialect split

- Vendor dialect packages (oracle, mssql, mysql, postgresql) and the
  engines package moved to their own deployable modules
  (pex-sql-dialect-*, pex-sql-engines); this module now holds the SPI
  (`SqlDialect`), `SqlDialectRegistry` (ServiceLoader discovery), the
  `DialectDatabase` router, `DialectFunctionRegistry`, and the new default
  `AnsiSqlDialect`.
- `DialectDatabase` is pluggable and fail-fast: the dialect resolves at
  construction; functions register before the first statement; no
  compile-time dialect imports remain in this module.
- `DialectType` gained `ANSI` (9 values). Typed per-dialect accessors were
  replaced by the generic `engine()` (caller casts).
- `SqlFeatureComplianceTest` + `RealWorldDialectTest` moved to
  pex-sql-dialects-integration-tests; per-dialect unit suites moved to the
  dialect modules. This module gained SPI contract tests
  (SqlDialectRegistryTest, DialectDatabaseTest — 8 tests).

## Coverage policy (unify_0_2_0 Phase 3/4)

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **80 %** (default — 80.00 % after the Phase 4B split re-baseline).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.
