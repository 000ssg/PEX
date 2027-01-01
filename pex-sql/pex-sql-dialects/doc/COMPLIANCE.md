# pex-sql-dialects — Spec Compliance

Four-layer compliance view: **standard** → **grammar** → **implementation** →
**limitations**, per the documentation principles.

## Standard targeted (this module)

The default dialect (`AnsiSqlDialect`) targets ISO/IEC 9075 (SQL:2016),
Part 2: Foundation — as implemented by the pex-sql-core standard engine.
This module contributes no SQL syntax of its own; the compliance surface
is the router/SPI (all dialects resolve and route identically) plus the
ANSI default.

## Grammar artifact

The grammar artifacts for the ANSI surface live in
[pex-sql-core](../pex-sql-core/src/main/resources/grammar/) (ddl, dml,
expressions, transactions). Dialect extensions have their own EBNF in each
dialect module (`src/main/resources/grammar/`).

## Per-dialect compliance (index)

| Dialect | Compliance detail |
|---------|-------------------|
| Oracle | [pex-sql-dialect-oracle/doc/COMPLIANCE.md](../pex-sql-dialect-oracle/doc/COMPLIANCE.md) |
| MSSQL | [pex-sql-dialect-mssql/doc/COMPLIANCE.md](../pex-sql-dialect-mssql/doc/COMPLIANCE.md) |
| MySQL | [pex-sql-dialect-mysql/doc/COMPLIANCE.md](../pex-sql-dialect-mysql/doc/COMPLIANCE.md) |
| PostgreSQL | [pex-sql-dialect-postgresql/doc/COMPLIANCE.md](../pex-sql-dialect-postgresql/doc/COMPLIANCE.md) |
| Special engines | [pex-sql-engines/doc/COMPLIANCE.md](../pex-sql-engines/doc/COMPLIANCE.md) |
| Cross-dialect matrix | [pex-sql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-sql-dialects-integration-tests/doc/COMPLIANCE.md) |

## Implementation limitations

- Coverage is feature-simulated (in-memory), not wire-level against the
  vendor DBMSs.
- Dialect syntax detection is keyword-based (see doc/ARCHITECTURE.md).
