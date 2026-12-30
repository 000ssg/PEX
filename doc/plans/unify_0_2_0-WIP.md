# unify_0_2_0 — Working State

**Single source of truth** for the effort planned in [unify_0_2_0-PLAN.md](unify_0_2_0-PLAN.md).
Decisions and measurements land here first; module docs and
`doc/REQUIREMENTS.md` are updated in the same commit as each phase.

Status legend: ⬜ open · 🟦 in progress · ✅ done · ⛔ blocked

## Decisions log

| # | Date | Decision | Evidence |
|---|------|----------|----------|
| D-1 | 2026-12-30 | Interop: no new interop-tests module for PEX — no external reference implementations exist for PEX; in-project interop role is `pex-all` (cross-module integration). PEX↔MDB↔MDB-SQL interop lives on the MDB-SQL branch. | owner directive 2026-12-30; PEX domain survey |
| D-2 | 2026-12-30 | Coverage policy = lego-flow pattern scaled to PEX: per-module LINE floor (80 % default, ratcheted baselines), aggregate 80 %, `demos` out of scope, missing-exec hard-fail; wired in Gradle (`-PenableCoverage=true`), Maven profile retained for parity. | PLAN.md §3 Phase 3 |
| D-3 | 2026-12-30 | Stale test badge (3015) replaced by a FRESH run's count in Phase 4 — never a prior artifact. | last local surefire total ≈ 3114 (2026-08-19 artifacts) vs badge 3015 |
| D-4 | 2026-12-30 | CI re-shape: ubuntu always-on; `run-macos`/`run-windows`/`run-coverage` labels; coverage gate only on push or `run-coverage` label (mirrors lego-flow D-33/D-34 label policy). | lego-flow master ci.yml |
| D-5 | 2026-12-30 | Cross-project dep alignment set: junit 5.11.4 (already everywhere), assertj 3.27.3 (MDB 3.26.3 → bump on its branch), mockito 5.14.2 (PEX baseline), slf4j 2.0.16. Upgrades only; PEX already matches the set. | 4-project gradle.properties/pom survey @ 2026-12-30 |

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
- [ ] Gradle jacoco wiring (`-PenableCoverage=true`)
- [ ] baseline measured (fresh run) → table below
- [ ] `coverageFloors` map + `jacocoCoverageGate` task
- [ ] pin tests for timing-flipping branches
- [ ] commit + REQUIREMENTS entry

Baseline table (fill in Phase 3):

| module | line % | floor |
|--------|--------|-------|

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
