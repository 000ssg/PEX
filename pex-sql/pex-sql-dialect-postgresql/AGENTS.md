# pex-sql-dialect-postgresql — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

PostgreSQL dialect for PEX: ON CONFLICT (upsert), INSERT … RETURNING, the `::` type cast, ILIKE, DISTINCT ON, GENERATE_SERIES, ARRAY literals, DO $$ blocks, and 25+ PostgreSQL functions.

## Package Structure

- `ssg.pex.sql.dialects.postgresql` — PostgresqlDialect (SPI), PostgresqlParser, PostgresqlExecutor, PostgresqlFunctions, PostgresqlNodes

## Module Invariants

- A dialect = parser variation + function set + node extensions composing over the core pipeline — never a fork of the core executor.
- The dialect is resolved fail-fast at `DialectDatabase` construction.

## Testing

Golden parse tests (dialect-specific syntax), function-table tests, end-to-end execution through the in-memory store. Cross-dialect matrix: [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/).
