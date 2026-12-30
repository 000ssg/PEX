# pex-arithmetics — Requirements & Change History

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

## Coverage policy (unify_0_2_0 Phase 3/4)

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **40 %** (ratcheted baseline — baseline 44.98 %).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.
