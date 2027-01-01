# pex-sql-dialect-postgresql — Spec Compliance

Four-layer compliance view per [doc/DOCUMENTATION_PRINCIPLES.md](../../../doc/DOCUMENTATION_PRINCIPLES.md):
**standard** (what the dialect claims to implement) → **grammar** (the EBNF
artifact in this module) → **implementation** (what the code does) →
**limitations** (known gaps). The cross-dialect feature matrix lives in
[pex-sql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-sql-dialects-integration-tests/doc/COMPLIANCE.md)
(tested by `SqlFeatureComplianceTest`); the test count for this module
lives in the README `Tests` shield.

## Standard targeted

PostgreSQL (current stable) — PostgreSQL documentation (https://www.postgresql.org/docs/). The base SQL surface is the standard engine of pex-sql-core
(see its [doc/COMPLIANCE.md](../pex-sql-core/doc/COMPLIANCE.md)).

## Grammar artifact

[postgresql.ebnf](../../src/main/resources/grammar/postgresql.ebnf) — the EBNF for this dialect's
extensions. It is a documentation artifact (the parser is hand-written);
where the two disagree, the tests in this module are the source of truth.

## Dialect feature matrix

| Feature | Standard | Implemented | Status |
|---------|:--------:|:-----------:|--------|
| ON CONFLICT DO NOTHING / DO UPDATE | ✓ | ✓ | upsert on constraint conflict |
| INSERT ... RETURNING | ✓ | ✓ | row-returning insert |
| :: type cast | ✓ | ✓ | parser-level cast syntax |
| ILIKE | ✓ | ✓ | case-insensitive match |
| DISTINCT ON | ✓ | ✓ | per-column distinctness |
| GENERATE_SERIES | ✓ | ✓ | series-generating function |
| ARRAY literals | ✓ | ✓ | array-typed values |
| DO $$ blocks | ✓ | ✓ | anonymous code blocks (structural) |

## Implementation limitations

- Feature-simulated in-memory, not wire-level against a PostgreSQL server.
- Dialect syntax detection is keyword-based (e.g. `::` inside a string literal is treated as a cast).
