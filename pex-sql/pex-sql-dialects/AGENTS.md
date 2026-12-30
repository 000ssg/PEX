# pex-sql-dialects — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Vendor dialects on top of pex-sql-core — Oracle, MSSQL, MySQL, PostgreSQL —
plus special engines (columnar, time-series, full-text, spatial).

## Package Structure

- `ssg.pex.sql.dialects.oracle` — OracleFunctions, OracleNodes, OracleParser
- `ssg.pex.sql.dialects.mssql` — MSSQL functions/nodes/parser
- `ssg.pex.sql.dialects.mysql` — MySQL functions/nodes/parser
- `ssg.pex.sql.dialects.postgresql` — PostgreSQL functions/nodes/parser
- `ssg.pex.sql.dialects.engines` — columnar, time-series, full-text, spatial engines

## Module Invariants

- A dialect = parser variation + function set + node extensions composing
  over the core pipeline — never a fork of the core executor.
- **Known quirk (documented in doc/ARCHITECTURE.md)**: `applyOracleFunctions()`
  re-executes `SELECT *` after the main query and evaluates expressions
  row-by-row (O(N) extra work for large result sets). New Oracle functions
  must not deepen this pattern without a REQUIREMENTS entry.
- Feature-compliance matrix per dialect: [doc/COMPLIANCE.md](doc/COMPLIANCE.md)
  — the test count lives in the README badge.

## Testing

- Per-dialect: golden parse tests (dialect-specific syntax), function-table
  tests, and the compliance suite that drives the matrix.
