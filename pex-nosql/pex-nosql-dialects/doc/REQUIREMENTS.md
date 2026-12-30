# pex-nosql-dialects — Requirements & Change History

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

- Vendor dialect packages (mongodb, cassandra) moved to their own
  deployable modules (pex-nosql-dialect-mongodb,
  pex-nosql-dialect-cassandra); this module now holds the SPI
  (`NoSqlDialectProvider`), `NoSqlDialectRegistry` (ServiceLoader
  discovery), the `NoSqlDialectDatabase` router, and the new default
  `DefaultNoSqlDialectProvider` (NoSqlDialect.CORE).
- `NoSqlDialectDatabase` is pluggable and fail-fast: the provider resolves
  and the backend is created at construction; no compile-time vendor
  imports remain in this module. The typed accessors (`asMongoDb()`,
  `asCassandra()`) were replaced by the generic `backend()` (caller casts).
- `NoSqlDialect` gained `CORE` (3 values).
- `NoSqlFeatureComplianceTest` moved to pex-nosql-dialects-integration-tests;
  per-dialect suites moved to the dialect modules. This module gained SPI
  contract tests (NoSqlDialectRegistryTest, NoSqlDialectDatabaseTest — 8 tests).

## Coverage policy (unify_0_2_0 Phase 3/4)

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **80 %** (default — 85.00 % after the Phase 4B split re-baseline).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.
