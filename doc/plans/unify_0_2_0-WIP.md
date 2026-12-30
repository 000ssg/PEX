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
- [ ] pin tests for timing-flipping branches (none identified — no coverage swings across measurement runs; revisit if CI shows variance)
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
- [ ] fresh full suite: Maven + Gradle
- [ ] latch-based audit (sleep-for-verification → latches)
- [ ] badge = fresh count (single home)
- [ ] per-module test-coverage policy in doc/REQUIREMENTS.md
- [ ] commit + REQUIREMENTS entry

### Phase 5 — CI
- [ ] ci.yml re-shape (label policy, real coverage-gate job)
- [ ] release.yml / publish-hotfix.yml verified current
- [ ] commit + REQUIREMENTS entry

### Phase 6 — Final verification
- [ ] checklist: both builds green, gate passes, docs verified against code (structural/numerical/semantic per DOCUMENTATION_PRINCIPLES §6)
- [ ] PROGRESS.md closed-out summary
- [ ] WIP.md frozen
