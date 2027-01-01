# pex-tools — Requirements & Change History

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

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **80 %** (default).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.

## Commit: CI — visualizer tests under Xvfb (2027-01-01)

### Change
- The 41 visualizer tests construct real JFrames and fail with
  `HeadlessException` in a headless JVM; the build file therefore
  excludes `**/visualizer/**` on headless CI (`CI=true` &&
  `GraphicsEnvironment.isHeadless()`), which silently cut the module's
  LINE coverage from 85.54 % to 31.2 % and failed the coverage gate
  (run 143392711372, floor 80 %).
- Fix: the CI ubuntu jobs (test + coverage-gate) start Xvfb on display
  :99 and export `DISPLAY` — the full 221-test suite now runs in CI
  (221 / 0 / 0, 85.54 % LINE with a display). The exclude remains the
  fallback for display-less environments; the floor (80 %) is unchanged
  — it now describes the CI-measured set.

### References
- root `doc/REQUIREMENTS.md` — the CI change + the Xvfb step
- root `doc/plans/coverage/WIP_COVERAGE.md` — the CI measurement parity
  section
