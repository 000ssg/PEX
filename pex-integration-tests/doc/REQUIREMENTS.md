# pex-integration-tests — Requirements & Change History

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
- `ssg.pex.Pex` (381-line `main` demo class) moved OUT to pex-demos; module renamed pex-all → pex-integration-tests (root
  WIP D-6). Baseline coverage measured 0.00 % (381 lines, no test references
  the class — it is a usage demonstration, not API). pex-integration-tests (renamed from pex-all) is a pure
  integration-test module: no `src/main`, empty jar by design.
- pom: removed explicit `<version>` on the pex-nosql-dialects dependency
  (version-less inter-module rule).
- Excluded from the publish lifecycle (D-8): empty jar, no main-code
  dependents, release deploys via Gradle publish only; the dead
  dependencyManagement entry for this module was removed from the root pom.
- AGENTS.md + doc/ARCHITECTURE.md updated to the "no main code" invariant;
  coverage gate skips this module's 0/0 measurement.

### References
- root `doc/REQUIREMENTS.md` — global entry for the same commit
- `doc/plans/unify_0_2_0-WIP.md` — D-6, D-8, D-9

## Commit: unify_0_2_0 — Phase 4B (pluggable dialect split) (2026-12-31)

- pex-sql-dialect-{oracle,mssql,mysql,postgresql} + pex-sql-engines + pex-nosql-dialect-{mongodb,cassandra} dependencies added (Phase 4B dialect split; the shared dialect modules remain).
