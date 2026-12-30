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
- [ ] Phase 4 (testing): fresh verification, latch audit, badge counts
- [ ] Phase 5 (CI): label policy, real coverage-gate job
- [ ] Phase 6 (final verification + docs sync)

## KEY FACTS (verified)
- JDK 25 (Temurin 25.0.3 local), Gradle 9.6.1, Maven via sdkman.
- GroupId `ssg`, inter-module deps version-less via root `dependencyManagement`.
- 12 leaf modules + 2 parents + pex-demos; `pex-all` renamed to
  `pex-integration-tests` (118 cross-module contract tests, no main code,
  excluded from publish — D-8/D-9).
- Coverage baseline: aggregate 79.97 % (10 in-scope modules); per-module
  floors ratcheted (WIP.md table); gate floor 75 % until Phase 4 lift.
- Test count baseline ≈ 3114 (last local run; badge was 3015 — stale).
- Sibling projects (MDB/MDB-SQL/RWAMP) on their own `unify_0_2_0` branches;
  MDB-SQL consumes PEX 0.2.0-SNAPSHOT — execute PEX first.

## ENV
- Build: `mvn install -DskipTests --no-transfer-progress -q`
- Tests: `./gradlew test` and `mvn test` (BOTH required before reporting verified)
- Coverage: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`
