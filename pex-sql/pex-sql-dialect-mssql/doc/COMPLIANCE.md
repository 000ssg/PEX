# pex-sql-dialect-mssql — Spec Compliance

Four-layer compliance view per [doc/DOCUMENTATION_PRINCIPLES.md](../../../doc/DOCUMENTATION_PRINCIPLES.md):
**standard** (what the dialect claims to implement) → **grammar** (the EBNF
artifact in this module) → **implementation** (what the code does) →
**limitations** (known gaps). The cross-dialect feature matrix lives in
[pex-sql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-sql-dialects-integration-tests/doc/COMPLIANCE.md)
(tested by `SqlFeatureComplianceTest`); the test count for this module
lives in the README `Tests` shield.

## Standard targeted

SQL Server (Transact-SQL) — Transact-SQL documentation (https://learn.microsoft.com/en-us/sql/t-sql). The base SQL surface is the standard engine of pex-sql-core
(see its [doc/COMPLIANCE.md](../pex-sql-core/doc/COMPLIANCE.md)).

## Grammar artifact

[mssql.ebnf](../../src/main/resources/grammar/mssql.ebnf) — the EBNF for this dialect's
extensions. It is a documentation artifact (the parser is hand-written);
where the two disagree, the tests in this module are the source of truth.

## Dialect feature matrix

| Feature | Standard | Implemented | Status |
|---------|:--------:|:-----------:|--------|
| SELECT TOP N | ✓ | ✓ | row-limit syntax |
| #temp tables | ✓ | ✓ | session-scoped table convention |
| ISNULL | ✓ | ✓ | two-argument null replacement |
| DECLARE / @variables | ✓ | ✓ | session-scoped variables |
| PRINT | ✓ | ✓ | message output |
| CROSS APPLY | ✓ | ✓ | row-set-returning function join |
| CONVERT / DATEDIFF / STUFF / FORMAT | ✓ | ✓ | function set |
| OFFSET ... FETCH | ✓ | ✓ | pagination (SQL:2016-compatible) |
| MERGE INTO | ✓ | ✓ | via pex-sql-olap |

## Implementation limitations

- Feature-simulated in-memory, not wire-level against SQL Server.
- Dialect syntax detection is keyword-based.
