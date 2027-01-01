# pex-sql-dialect-oracle — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Oracle SQL dialect for PEX: hierarchical queries (CONNECT BY), ROWNUM, DUAL, sequences, global temporary tables, and the Oracle function set (NVL, NVL2, DECODE, TO_CHAR, TO_NUMBER, SYSDATE, MONTHS_BETWEEN, ADD_MONTHS, TRUNC, REGEXP_LIKE, REGEXP_SUBSTR).

## Package Structure

- `ssg.pex.sql.dialects.oracle` — OracleDialect (SPI), OracleParser, OracleExecutor, OracleFunctions, OracleNodes

## Module Invariants

- A dialect = parser variation + function set + node extensions composing over the core pipeline — never a fork of the core executor.
- **Known quirk (doc/ARCHITECTURE.md)**: `applyOracleFunctions()` re-executes `SELECT *` after the main query (O(N) extra work). New Oracle functions must not deepen this pattern without a REQUIREMENTS entry.
- The dialect is resolved fail-fast at `DialectDatabase` construction — a missing module is a construction error, not a first-statement error.

## Testing

Golden parse tests (dialect-specific syntax), function-table tests, end-to-end execution through the in-memory store. Cross-dialect matrix: [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/).
