# pex-sql-dialect-mssql — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Microsoft SQL Server (Transact-SQL) dialect for PEX: TOP N, `#temp` tables, ISNULL, DECLARE/@variables, PRINT, CROSS APPLY, CONVERT, DATEDIFF, STUFF, FORMAT, OFFSET/FETCH.

## Package Structure

- `ssg.pex.sql.dialects.mssql` — MssqlDialect (SPI), MssqlParser, MssqlExecutor, MssqlFunctions, MssqlNodes

## Module Invariants

- A dialect = parser variation + function set + node extensions composing over the core pipeline — never a fork of the core executor.
- The dialect is resolved fail-fast at `DialectDatabase` construction.

## Testing

Golden parse tests (dialect-specific syntax), function-table tests, end-to-end execution through the in-memory store. Cross-dialect matrix: [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/).
