# unify_0_2_0 — PEX (live status)

## GOAL
Bring PEX to lego-flow master discipline: module/docs structure, dependency
pinning, real coverage policy (per-module floors + gate), testing improvements,
lego-flow-shaped CI. Plans + decisions: `doc/plans/unify_0_2_0-PLAN.md` /
`unify_0_2_0-WIP.md`. Do NOT push.

## STATUS (live)
- [x] Branch `unify_0_2_0` cut from master (incl. cleanup-1)
- [x] Plan + WIP written
- [x] Phase 1 (structure & docs): doc/ consolidation, root AGENTS.md extended,
      DOCUMENTATION_PRINCIPLES.md + AGENTS_test_patterns.md cloned, per-module
      AGENTS/CLAUDE/doc tiers, PROGRESS.md
- [x] Phase 2 (build & deps): version property, pex-demos in Maven reactor, pin alignment
- [x] Phase 3 (coverage policy): jacoco wiring, baseline, floors, gate PASS;
      Pex.java → pex-demos; pex-all → pex-integration-tests (kept, non-published)
- [x] Phase 4 (testing): 3114/0 both reactors; TTL sleep sites → clock seam pin tests; badges; per-module coverage policy entries
- [x] Phase 4B (owner-directed): pluggable dialect split — 9 new modules (SQL: 4 dialects + engines + integration-tests; NoSQL: 2 dialects + integration-tests); SPIs (SqlDialect / NoSqlDialectProvider) + ServiceLoader registries + fail-fast routers + default ANSI/CORE dialects; doc/specs per module; compliance extended to spec→grammar→impl→limitations; coverage re-baselined (aggregate 79.96 %, gate PASS)
- [x] Phase 5 (CI): label policy (run-macos/run-windows/run-coverage), REAL coverage gate job
- [x] Phase 6 (final verification + docs sync) — CLOSED 2026-12-31: 3130 tests / 0 failures in BOTH reactors (identical counts); coverage gate PASS (17 in-scope modules, aggregate 80.0 %); structural doc check (21 leaf modules: README/AGENTS/CLAUDE/pom/gradle/doc tiers — COMPLIANCE where the module implements a spec); all badges verified against measured counts

## CLOSURE (2026-12-31)
- Branch `unify_0_2_0` complete: 8 commits (Phase 1 → Phase 6). Do NOT push —
  push is owner-authorized only.
- Final state: 21 leaf modules + 2 parents + pex-demos in both reactors;
  3130 tests; coverage gate PASS at 75 % aggregate floor (ratchet to 80 %
  in a future ratchet once split-module floors climb — see
  doc/plans/coverage/WIP_COVERAGE.md).

## KEY FACTS (verified)
- JDK 25 (Temurin 25.0.3 local), Gradle 9.6.1, Maven via sdkman.
- GroupId `ssg`, inter-module deps version-less via root `dependencyManagement`.
- 21 leaf modules + 2 parents + pex-demos (Phase 4B dialect split: 9 new
  modules, D-10..D-13); `pex-all` renamed to `pex-integration-tests`
  (118 cross-module contract tests, no main code, excluded from publish —
  D-8/D-9).
- Coverage (final, post-split): aggregate 79.96 % (17 in-scope modules);
  floors re-keyed at the split (WIP_COVERAGE.md); gate floor 75 % —
  PASS (measured 80.0 %).
- Test count: 3130 (final both-reactor run 2026-12-31; badge was 3015 —
  stale, replaced).
- Sibling projects (MDB/MDB-SQL/RWAMP) on their own `unify_0_2_0` branches;
  MDB-SQL consumes PEX 0.2.0-SNAPSHOT — execute PEX first.

## ENV
- Build: `mvn install -DskipTests --no-transfer-progress -q`
- Tests: `./gradlew test` and `mvn test` (BOTH required before reporting verified)
- Coverage: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`
