# PEX — unify_0_2_0: Clone lego-flow master Discipline

**Status**: active — execution tracked in [WIP.md](unify_0_2_0-WIP.md)
**Start**: 2026-12-30 · **Branch**: `unify_0_2_0` (cut from `master` incl. `cleanup-1`)
**Reference**: lego-flow `master` — structure and policy only. lego-flow domain
specifics (protocol branches, A/B transport evals, freeze registries) are OUT
of scope; PEX keeps its own domain (BNF/SQL/NoSQL engines).

## 1. Intent

Bring PEX to the same coding, testing, module-structure, and documentation
discipline as lego-flow master:

1. **Structure & docs** — per-module `AGENTS.md` + symlinked `CLAUDE.md`,
   `doc/{ARCHITECTURE,REQUIREMENTS,COMPLIANCE}.md`, badge-based READMEs,
   `doc/DOCUMENTATION_PRINCIPLES.md`, `doc/plans/` + `WIP.md`, `PROGRESS.md`.
2. **Build & deps** — dual Maven+Gradle reactor consistency, version pinning
   in `gradle.properties`, centralized `dependencyManagement`.
3. **Coverage policy** — real per-module line floors + aggregate floor with a
   `jacocoCoverageGate` task (lego-flow pattern), baseline measured, pin tests
   for timing-flipping branches.
4. **Testing** — latch-based verification (no sleep-for-verification), fresh
   test-count verification, per-module test coverage policy.
5. **CI pipeline** — lego-flow-shaped label/tag-controlled tasks: ubuntu
   always-on, `run-macos` / `run-windows` / `run-coverage` labels, coverage
   gate on push or label, release on `v*` tag, on-demand hotfix.

**Interop**: N/A as a new module for PEX itself (no external reference
implementations to interop with; PEX is the engine). PEX↔MDB↔MDB-SQL
interoperability is covered on the MDB-SQL branch (its `interop-tests` module).
PEX's `pex-integration-tests` cross-module integration tests serve the in-project interop role.

## 2. Gap matrix (measured 2026-12-30, `unify_0_2_0` @ 351dfdf)

| Area | lego-flow master | PEX today | Gap |
|------|------------------|-----------|-----|
| Root docs | `doc/DOCUMENTATION_PRINCIPLES.md`, `doc/REQUIREMENTS.md`, `PROGRESS.md`, `doc/ARCHITECTURE.md` | `REQUIREMENTS.md` at root, `doc/RELEASE_PROCEDURE.md` only, `docs/{CODE_OVERVIEW,COMPLIANCE,NOSQL_COMPLIANCE}.md` (dup `doc/`+`docs/`) | principles/progress/requirements placement; doc/docs split |
| Module docs | per module: README + AGENTS.md + CLAUDE.md→AGENTS.md + doc/{ARCHITECTURE,COMPLIANCE,REQUIREMENTS} | READMEs (13/14), per-module `doc/CODE_OVERVIEW.md` (11/14); **no AGENTS/CLAUDE in any module**; pex-nosql-core/dialects: no doc/; pex-demos: empty doc/, no README | full module doc tier missing |
| Root AGENTS.md | full guide: doc scoping, module structure, build consistency, test discipline, CI policy, verification checklist | 97 lines: build instructions, dep standards, test anti-patterns, mermaid rule | extend to full guide |
| Build | version property in `gradle.properties` (`legoFlowVersion`); all modules in BOTH reactors | version hardcoded in root `build.gradle.kts`; `pex-demos` missing from Maven `<modules>` | dual-build inconsistency |
| Deps | centralized `dependencyManagement`, pinned test-dep versions | mostly good; assertj 3.27.3 (newer than siblings' 3.26.3/3.24.2) | align across projects |
| Coverage | `coverageFloors` + `jacocoCoverageGate` (80 % default, ratcheted baseline floors), `-PenableCoverage=true`, gate job | Maven-only jacoco profile, **no check goal**, not wired in Gradle, CI "coverage-gate" is report-only | no enforcement anywhere |
| Test counts | README `Tests-N` shield = single home, verified against fresh run | badge says **3015**, last local surefire total ≈ 3114 (dialects 373 vs documented 273) | stale |
| CI | ubuntu always-on; `run-macos`/`run-windows`/`run-coverage` labels; coverage gate push-or-label; release `v*`; hotfix dispatch | build matrix ubuntu+macos always-on; `run-windows` label; coverage-gate always-on (inverted `skip-coverage`) on macos; release+hotfix present | re-shape to label policy |

## 3. Phase plan

Every phase ends with: a commit, a WIP.md entry, a `doc/REQUIREMENTS.md`
entry (append-only), and (where docs changed) module docs updated.

| Phase | Scope | Why this order |
|-------|-------|----------------|
| 0 | branch + this plan + WIP (done 2026-12-30) | planning before work |
| 1 | **Structure & docs** — clone `doc/DOCUMENTATION_PRINCIPLES.md`; per-module `AGENTS.md` + `CLAUDE.md` symlink + `doc/REQUIREMENTS.md` (seeded) + `doc/ARCHITECTURE.md` (rename CODE_OVERVIEW or create) + `doc/COMPLIANCE.md` where a spec exists (SQL dialects, NoSQL operators); root `doc/REQUIREMENTS.md` move, `PROGRESS.md`, README badge block + `Tests-N` shield; merge `docs/` into `doc/` | structural changes first (owner directive); everything else references these docs |
| 2 | **Build & deps** — `pexVersion=0.2.0-SNAPSHOT` in `gradle.properties` (drop hardcoded); `pex-demos` into Maven reactor (excluded from install like demos); verify all 14 modules in both reactors; assertj/mockito/slf4j pin alignment with sibling projects | dual-build consistency must precede coverage wiring (gate uses Gradle reactor) |
| 3 | **Coverage policy** — Gradle jacoco (`-PenableCoverage=true`), `coverageFloors` map + `jacocoCoverageGate` task (default 80 %, baseline ratcheted floors, `demos` out of scope, missing-exec hard-fail); measure baseline; set floors; add pin tests for timing-flipping branches | needs Phase 2 reactor + Phase 1 doc homes for the ledger |
| 4 | **Testing** — fresh full-suite verification (Maven + Gradle); latch-based audit of tests (sleep-for-verification → latches); fix stale badge (fresh count); per-module test-coverage policy entries in `doc/REQUIREMENTS.md` | after coverage wiring so the fresh run also feeds the baseline |
| 5 | **CI** — re-shape `ci.yml`: build job ubuntu (default) + `run-macos`/`run-windows` label jobs; coverage-gate job = real gate (push to master/productize or `run-coverage` label); keep `release.yml` (`v*`) + `publish-hotfix.yml` (dispatch); Windows stays opt-in | last: CI encodes the final local behavior |
| 6 | **Final verification + docs sync** — checklist (both builds green, gate passes, badge = fresh count, module docs current-state-only); `PROGRESS.md` closed-out summary; WIP.md frozen | evidence before closing |

### Phase 3 sub-steps (coverage)

1. measure: `./gradlew test -PenableCoverage=true jacocoTestReport` per module (fresh run, no prior XML);
2. record per-module line % in WIP.md baseline table;
3. floors: 80 % default; modules below 80 % floored at next lower 5 % step (ratchet, climb toward 80);
4. gate job consumes the same XML locally / CI uploads exec per lego-flow pattern;
5. pin tests: any timing-flipping branch (timeouts, staleness windows) gets a deterministic test exercising BOTH arms — added to the existing class where possible.

## 4. Documentation deliverables

| Artifact | Location |
|----------|----------|
| Doc policy (cloned) | `doc/DOCUMENTATION_PRINCIPLES.md` |
| Per module | `<module>/AGENTS.md`, `<module>/CLAUDE.md` (symlink), `<module>/doc/{ARCHITECTURE,REQUIREMENTS[,COMPLIANCE]}.md` |
| Root | `doc/REQUIREMENTS.md`, `PROGRESS.md`, `README.md` badge block |
| Coverage ledger | `doc/plans/coverage/WIP_COVERAGE.md` (create when Phase 3 starts) |
| Effort tracking | `doc/plans/unify_0_2_0-WIP.md` (decisions log, measurements, phase checklists) |

## 5. Working rules

1. Evidence gate: counts/floors only from fresh runs — never memory, never a
   prior run's XML.
2. Current-state docs (README/ARCHITECTURE/COMPLIANCE) hold no dates, no run
   narratives; history goes to `doc/REQUIREMENTS.md` (append-only).
3. `CLAUDE.md` is a symlink, never a copy.
4. No mixed-scope commits; every commit updates `doc/REQUIREMENTS.md` (root,
   with REFERENCES to per-module entries) and affected module docs.
5. **Never `git push`** — inform the owner and wait.
6. JDK 25, dual API conventions, latch-based tests — per root `AGENTS.md`.
7. After Phase 6, WIP.md is frozen (history → REQUIREMENTS.md / PROGRESS.md).
