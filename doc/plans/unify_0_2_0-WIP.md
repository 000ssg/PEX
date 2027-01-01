# unify_0_2_0 — Working State

**Single source of truth** for the effort planned in [unify_0_2_0-PLAN.md](unify_0_2_0-PLAN.md).
Decisions and measurements land here first; module docs and
`doc/REQUIREMENTS.md` are updated in the same commit as each phase.

Status legend: ⬜ open · 🟦 in progress · ✅ done · ⛔ blocked

## Decisions log

| # | Date | Decision | Evidence |
|---|------|----------|----------|
| D-1 | 2026-12-30 | Interop: no new interop-tests module for PEX — no external reference implementations exist for PEX; in-project interop role is `pex-integration-tests` (cross-module integration). PEX↔MDB↔MDB-SQL interop lives on the MDB-SQL branch. | owner directive 2026-12-30; PEX domain survey |
| D-2 | 2026-12-30 | Coverage policy = lego-flow pattern scaled to PEX: per-module LINE floor (80 % default, ratcheted baselines), aggregate 80 %, `demos` out of scope, missing-exec hard-fail; wired in Gradle (`-PenableCoverage=true`), Maven profile retained for parity. | PLAN.md §3 Phase 3 |
| D-3 | 2026-12-30 | Stale test badge (3015) replaced by a FRESH run's count in Phase 4 — never a prior artifact. | last local surefire total ≈ 3114 (2026-08-19 artifacts) vs badge 3015 |
| D-4 | 2026-12-30 | CI re-shape: ubuntu always-on; `run-macos`/`run-windows`/`run-coverage` labels; coverage gate only on push or `run-coverage` label (mirrors lego-flow D-33/D-34 label policy). | lego-flow master ci.yml |
| D-5 | 2026-12-30 | Cross-project dep alignment set: junit 5.11.4 (already everywhere), assertj 3.27.3 (MDB 3.26.3 → bump on its branch), mockito 5.14.2 (PEX baseline), slf4j 2.0.16. Upgrades only; PEX already matches the set. | 4-project gradle.properties/pom survey @ 2026-12-30 |
| D-6 | 2026-12-30 | `ssg.pex.Pex` (381-line `main` demo class) moved from pex-integration-tests MAIN sources to pex-demos. Rationale: demo code in a published module jar is 0%-covered dead weight (baseline: pex-integration-tests 0.00 %); pex-demos is the documented home for demos and is out of coverage/publish scope. pex-integration-tests becomes a pure integration-test module (empty jar by design). | baseline measurement 2026-12-30 |
| D-7 | 2026-12-30 | Aggregate floor ratcheted at 75 % (baseline 79.97 % after the Pex.java move) instead of the 80 % target; raise to 0.80 in Phase 6 once module floors ratchet up. Per-module floors ratcheted at next lower 5 % step per D-2. | baseline measurement 2026-12-30 |
| D-8 | 2026-12-30 | `pex-integration-tests` (was `pex-all`) excluded from the publish lifecycle in both reactors (empty jar, no main-code dependents; release workflow deploys via Gradle publish only). The module itself is KEPT — it is the home of the 118 cross-module contract tests, which have no other natural placement (pex-demos = runnable demos, no tests; splitting across capability modules loses the cross-module framing). Mirrors lego-flow interoptests (test harness, not a library artifact). pex-demos' redundant dependency on it removed from both reactors. | owner directive 2026-12-30 + dependent survey |
| D-9 | 2026-12-30 | Module renamed `pex-all` → `pex-integration-tests` — "all" described nothing; the descriptive name matches the module's actual role (cross-module integration suite). Renamed in both reactors + all current-state docs; append-only REQUIREMENTS history keeps the old name in past entries. | owner directive 2026-12-30 |
| D-10 | 2026-12-30 | Dialect monoliths split into per-dialect sub-modules (deployment + per-module spec docs + per-dialect tests): SQL — `pex-sql-dialects` (shared SPI/registry/router + DEFAULT ANSI dialect) + new `pex-sql-dialect-{oracle,mssql,mysql,postgresql}` + `pex-sql-engines` (columnar/time-series/full-text/spatial) + test-only non-published `pex-sql-dialects-integration-tests` (cross-dialect). NoSQL — `pex-nosql-dialects` (shared + DEFAULT in-memory dialect) + new `pex-nosql-dialect-{mongodb,cassandra}` + `pex-nosql-dialects-integration-tests`. Java packages unchanged (split jars, same packages — consumers stay source-compatible). | owner directive 2026-12-30 |
| D-11 | 2026-12-30 | Dialects are PLUGGABLE: `SqlDialect` / `NoSqlDialectProvider` SPIs discovered via `ServiceLoader`; the routers (`DialectDatabase`, `NoSqlDialectDatabase`) resolve dialects at runtime from the registries and hold NO compile-time imports of dialect classes. A dialect is available iff its jar is on the classpath; discovery is triggered through the plugin SPI (`DialectsPlugin`/`NoSqlDialectsPlugin`). A default dialect is implemented INSIDE the shared module (`AnsiSqlDialect` delegating to the pex-sql-core standard engine; in-memory NoSQL default) so the module always provides ≥1 working dialect. Typed engine/backend accessors on the routers become generic (`engine()`/`backend()`) — only in-module tests used them. | owner directive 2026-12-30 |
| D-12 | 2026-12-30 | Each dialect module carries `doc/specs/` with the ORIGINAL spec references (SQL:2016/2023, Oracle/MS/MySQL/PostgreSQL vendor references, MongoDB query/update/aggregation docs, CQL reference — authoritative name + version + official URL) plus the project's EBNF grammar file as the dialect's formal grammar artifact and the covered-subset statement. External standards are referenced, not vendored. | owner directive 2026-12-30 |
| D-13 | 2026-12-30 | Compliance docs EXTENDED: per-dialect `doc/COMPLIANCE.md` = spec feature → grammar coverage (ebnf rule) → implementation (class) → test ref → known limitations (grammars are PARTIAL implementations; the compliance matrix says so explicitly). Root `doc/COMPLIANCE.md` becomes the index/summary linking per-module matrices. | owner directive 2026-12-30 |

## Baseline (measured)

| Metric | Value | Source |
|--------|-------|--------|
| Modules | 14 (12 leaves + pex-sql/pex-nosql parents + pex-demos) | settings.gradle.kts, pom.xml @ 351dfdf |
| Test count (badge) | 3015 (STALE) | README.md |
| Test count (last local run) | ≈ 3114 | target/surefire-reports (2026-08-19) |
| Coverage floors | none (report-only gate) | ci.yml coverage-gate, pom.xml jacoco-coverage profile |
| Version | 0.2.0-SNAPSHOT (pom + build.gradle.kts) | pom.xml, build.gradle.kts:10 |

## Phase checklists

### Phase 1 — Structure & docs
- [x] clone `doc/DOCUMENTATION_PRINCIPLES.md`
- [x] root: `doc/REQUIREMENTS.md` (moved from root), `PROGRESS.md`
- [x] root AGENTS.md extended (doc scoping, module structure, build consistency, CI policy, verification checklist)
- [x] per module (12 leaves): `AGENTS.md` + `CLAUDE.md` symlink
- [x] per module: `doc/REQUIREMENTS.md` seeded; `doc/ARCHITECTURE.md` (renamed from CODE_OVERVIEW; created for pex-nosql-core/dialects, pex-demos); `doc/COMPLIANCE.md` (pex-sql-core, pex-sql-dialects, pex-nosql-core)
- [ ] READMEs: badge block incl. Tests shield — deferred to Phase 4 (single fresh count run sets the home value; a placeholder badge would be a stale number)
- [x] merge `docs/` into `doc/` (CODE_OVERVIEW → ARCHITECTURE; links fixed; volatile count column removed from pex-sql ARCHITECTURE)
- [x] commit + REQUIREMENTS entry

### Phase 2 — Build & deps
- [x] `pexVersion=0.2.0-SNAPSHOT` in gradle.properties; root build.gradle.kts uses it (property reads reordered before use)
- [x] `pex-demos` in Maven reactor (new pom.xml, exec config for DemoRunner)
- [x] all 14 modules in BOTH reactors (Maven 8 top-level incl. pex-demos; Gradle 14 projects)
- [x] dep pin alignment — D-5 (PEX already matches; MDB assertj bump tracked on its WIP)
- [x] commit + REQUIREMENTS entry (both builds verified green)

### Phase 3 — Coverage policy
- [x] Gradle jacoco wiring (`-PenableCoverage=true`, JaCoCo 0.8.14, opt-in)
- [x] baseline measured (fresh run) → table below
- [x] `coverageFloors` map + `jacocoCoverageGate` task (per-module + aggregate 75 % baseline ratchet, D-7)
- [x] `ssg.pex.Pex` demo class moved to pex-demos (D-6); pex-integration-tests = pure integration tests
- [x] publish exclusion for pex-demos in root build (the old `afterEvaluate` no-op actually published it — Phase 2 oversight fixed)
- [x] pex-integration-tests pom explicit `<version>` removed (version-less rule)
- [x] CODE_OVERVIEW → ARCHITECTURE link/title sweep in 10 docs + 7 READMEs (Phase 1 leftover)
- [x] pex-demos README created (was missing); pex-nosql parent doc/ARCHITECTURE.md created (was missing)
- [x] pin tests for timing-flipping branches — TTL expiry branch: package-private clock seam in `InMemoryCollection` (`setTtlClockForTesting`/`resetTtlClockForTesting`), all 5 sleep-based TTL tests (6 methods incl. the sleep-free 5s-TTL test) rewritten to pin BOTH arms (1ms before / 1ms past the deadline); implemented with Phase 4 testing work
- [x] commit + REQUIREMENTS entry (root + pex-integration-tests + pex-demos; D-6..D-9)

Baseline table (measured 2026-12-30, fresh instrumented run, JDK 25, JaCoCo 0.8.14):

| module | line % | floor |
|--------|--------|-------|
| pex-base | 84.27 | 80 (default) |
| pex-arithmetics | 44.98 | 40 |
| pex-converter | 77.22 | 75 |
| pex-sql-core | 81.94 | 80 (default) |
| pex-sql-olap | 77.36 | 75 |
| pex-sql-streaming | 87.28 | 80 (default) |
| pex-sql-dialects | 78.72 | 75 |
| pex-nosql-core | 85.92 | 80 (default) |
| pex-nosql-dialects | 73.32 | 70 |
| pex-tools | 85.54 | 80 (default) |
| pex-integration-tests | 0 → n/a (no main code after D-6; 0/0 skipped by gate) | — |
| pex-demos | — (out of scope: demo apps) | — |
| **aggregate (10 in-scope modules)** | **79.97** | **75 (D-7, ratchet to 80)** |

### Phase 4 — Testing
- [x] fresh full suite — Gradle: 3114 tests, 0 failures/errors/skipped (clean test --rerun-tasks); Maven: `mvn clean test` (this run)
- [x] latch-based audit: `Thread.sleep` in tests = 5 sites, all the TTL-expiry pattern (2 modules); no sleep-for-async-verification found; all 5 converted to the clock seam (both arms pinned) — the only timing branch in the suite
- [x] badge = fresh count (single home): 3114 from the Gradle run; Maven total matched (3114) — root README badge set; module badges set (superseded by the Phase 4B counts below)
- [x] per-module test-coverage policy in doc/REQUIREMENTS.md (15 modules appended; the 4 SQL dialect modules carry it in their initial entry)
- [x] commit + REQUIREMENTS entry

### Phase 4B — Dialect split, pluggability, specs, compliance (owner-directed, 2026-12-30)
- [x] SQL: shared `pex-sql-dialects` = `SqlDialect` SPI + `SqlDialectRegistry` (ServiceLoader) + pluggable `DialectDatabase` (fail-fast at construction) + DEFAULT `AnsiSqlDialect` (D-10/D-11)
- [x] SQL: `pex-sql-dialect-{oracle,mssql,mysql,postgresql}` modules (packages + EBNF + `*Dialect` impl + services file + tests moved)
- [x] SQL: `pex-sql-engines` module (4 engines as `SqlDialect` impls + services file + tests)
- [x] SQL: `pex-sql-dialects-integration-tests` (test-only, non-published): SqlFeatureComplianceTest + RealWorldDialectTest (162 tests); pluggability contract tests live in pex-sql-dialects (SqlDialectRegistryTest + DialectDatabaseTest)
- [x] NoSQL: mirror — `NoSqlDialectProvider` SPI + registry + pluggable `NoSqlDialectDatabase` (fail-fast) + DEFAULT `DefaultNoSqlDialectProvider` (CORE); `pex-nosql-dialect-{mongodb,cassandra}`; `pex-nosql-dialects-integration-tests` (NoSqlFeatureComplianceTest, 109 tests — cross-dialect, kept whole); MongoDbFeatureTest → mongodb module, CassandraFeatureTest → cassandra module, NoSqlBenchmarkTest → mongodb module
- [x] reactors: root pom `<modules>` + dependencyManagement, parent poms, settings.gradle.kts, pex-demos + pex-integration-tests deps, non-published set
- [x] per new module: README (badge) + AGENTS.md + CLAUDE.md + doc/{ARCHITECTURE,REQUIREMENTS,COMPLIANCE} + doc/specs/ (D-12) — all 9 modules
- [x] compliance extended: spec ↔ grammar ↔ implementation ↔ limitations per dialect (D-13); cross-dialect matrices moved to the dialects-integration-tests modules; root doc/COMPLIANCE.md + doc/NOSQL_COMPLIANCE.md → indexes
- [x] coverage: re-measured with the new module set (17 in-scope, aggregate 79.96 %); floors re-keyed: pex-sql-dialects 75 → 80 default, pex-nosql-dialects 70 → 80 default, new split-baseline floors: oracle 65, mssql 65, mongodb 60; gate PASS
- [x] verification: BOTH reactors clean test — 3130 tests / 0 failures, identical counts (Maven `mvn clean test` + Gradle `clean test --rerun-tasks`); gate PASS

### Phase 5 — CI
- [x] ci.yml re-shape: ubuntu always-on (no OS matrix); `run-macos` / `run-windows` on-demand labels; coverage gate REAL (opt-in JaCoCo `-PenableCoverage=true` + `jacocoCoverageGate` per-module+aggregate floors, missing exec hard-fail) on push or `run-coverage` label; `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24`; old nominal gate (Maven aggregate report upload, `skip-coverage` label) removed
- [x] release.yml / publish-hotfix.yml verified current (Gradle publish; publish-hotfix default branch bumped release-v0.1.0-fix → release-v0.2.0-fix)
- [x] commit + REQUIREMENTS entry

### Phase 6 — Final verification (closed 2026-12-31)
- [x] checklist: both builds green — 3130 tests / 0 failures, identical counts (Maven `mvn clean test`, Gradle `clean test --rerun-tasks`); coverage gate PASS (17 in-scope modules, aggregate 80.0 % ≥ 75 %); docs verified against code — structural (21 leaf modules: README/AGENTS/CLAUDE-symlink/pom/gradle/doc tiers; doc/COMPLIANCE.md on spec-implementing modules), numerical (every README Tests badge == measured count; root 3130), semantic (module purpose/package/invariant docs re-read against sources)
- [x] PROGRESS.md closed-out summary
- [x] WIP.md frozen
