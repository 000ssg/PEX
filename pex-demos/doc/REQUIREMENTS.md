# pex-demos — Requirements & Change History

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

## Commit: unify_0_2_0 — Phase 3: coverage policy (2026-12-30)

### Change
- `ssg.pex.Pex` (full-API demonstration `main` class) moved IN from pex-all (now pex-integration-tests)
  (root WIP D-6) — demos belong in this module, out of publish + coverage scope.
- README.md created (module was non-compliant without one).
- Publish exclusion made real in the root Gradle build — the previous
  afterEvaluate block in build.gradle.kts was an empty no-op, so the module
  WAS published to GitHub Packages despite documenting otherwise.
- doc/ARCHITECTURE.md + AGENTS.md: Pex demo added to the demo inventory.
- Correction to the seed entry above: this module's doc/ARCHITECTURE.md was
  CREATED (no CODE_OVERVIEW.md ever existed here), not renamed.

### References
- root `doc/REQUIREMENTS.md` — global entry for the same commit
- `doc/plans/unify_0_2_0-WIP.md` — D-6

## Commit: unify_0_2_0 — Phase 4B (pluggable dialect split) (2026-12-31)

- pex-sql-dialect-{oracle,mssql,mysql,postgresql} + pex-sql-engines + pex-nosql-dialect-{mongodb,cassandra} dependencies added (Phase 4B dialect split).
