# pex-nosql-dialects-integration-tests — Requirements (historical)

Append-only, commit-based. Current state lives in README / COMPLIANCE.

## unify_0_2_0 — Phase 4B: pluggable dialect split

- New test-only module (analog of the top-level `pex-integration-tests`):
  home of the cross-NoSQL-dialect compliance suite. `NoSqlFeatureComplianceTest`
  (109 tests) moved here from `pex-nosql-dialects` (package `ssg.pex.nosql`
  unchanged; its wrapper usage now casts `NoSqlDialectDatabase.backend()`).
- Non-published: built and tested in both reactors, excluded from the
  publish lifecycle.
- Carries the cross-dialect NoSQL feature matrix in doc/COMPLIANCE.md
  (moved from the root doc/NOSQL_COMPLIANCE.md, which becomes an index).

## Coverage policy (unify_0_2_0 Phase 3/4)

- No main code — the JaCoCo report is 0/0 and the coverage gate skips it;
  the test suite itself is the module's deliverable.
