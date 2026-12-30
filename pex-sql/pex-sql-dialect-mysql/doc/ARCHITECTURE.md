# pex-sql-dialect-mysql — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

MySQL 8 dialect for PEX: ON DUPLICATE KEY UPDATE, REPLACE INTO, SHOW TABLES/DATABASES, DESCRIBE, and the MySQL function set (IF, IFNULL, LOCATE, DATE_FORMAT, LPAD/RPAD, ...). Ships as a pluggable `SqlDialect` implementation.

## Design

```mermaid
flowchart LR
    A[SQL string] --> B[DialectDatabase<br/>DialectType.MYSQL]
    B --> C[MysqlDialect<br/>this module]
    C --> D[MysqlParser / MysqlExecutor]
    D --> E[pex-sql-core pipeline]
    C --> F[MysqlFunctions

 DialectFunctionRegistry]
```


### Key decisions

- **Pluggable SPI** — `MysqlDialect` registered via `META-INF/services/ssg.pex.sql.dialects.SqlDialect`.
- **One executor per database** — `IdentityHashMap<InMemoryDatabase, MysqlExecutor>` cache in `MysqlDialect`.
- **Upsert routing** — `ON DUPLICATE KEY UPDATE` and `REPLACE INTO` are routed by `MysqlExecutor` to dedicated upsert execution; the core executor is unaware of the syntax.

