# pex-sql-dialect-mysql — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

MySQL 8 dialect for PEX: ON DUPLICATE KEY UPDATE, REPLACE INTO, SHOW TABLES/DATABASES, DESCRIBE, and the MySQL function set (IF, IFNULL, LOCATE, DATE_FORMAT, LPAD/RPAD, .

## Package Structure

- `ssg.pex.sql.dialects.mysql` — MysqlDialect (SPI), MysqlParser, MysqlExecutor, MysqlFunctions, MysqlNodes

## Module Invariants

- A dialect = parser variation + function set + node extensions composing over the core pipeline — never a fork of the core executor.
- The dialect is resolved fail-fast at `DialectDatabase` construction.

## Testing

Golden parse tests (dialect-specific syntax), function-table tests, end-to-end execution through the in-memory store. Cross-dialect matrix: [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/).
