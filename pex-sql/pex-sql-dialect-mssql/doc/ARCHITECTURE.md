# pex-sql-dialect-mssql — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

Microsoft SQL Server (Transact-SQL) dialect for PEX: TOP N, `#temp` tables, ISNULL, DECLARE/@variables, PRINT, CROSS APPLY, CONVERT, DATEDIFF, STUFF, FORMAT, OFFSET/FETCH. Ships as a pluggable `SqlDialect` implementation.

## Design

```mermaid
flowchart LR
    A[SQL string] --> B[DialectDatabase<br/>DialectType.MSSQL]
    B --> C[MssqlDialect<br/>this module]
    C --> D[MssqlParser / MssqlExecutor]
    D --> E[pex-sql-core pipeline]
    C --> F[MssqlFunctions

 DialectFunctionRegistry]
```


### Key decisions

- **Pluggable SPI** — `MssqlDialect` registered via `META-INF/services/ssg.pex.sql.dialects.SqlDialect`.
- **One executor per database** — `IdentityHashMap<InMemoryDatabase, MssqlExecutor>` cache in `MssqlDialect`.
- **T-SQL surface is additive** — `#temp` tables, `PRINT` and DECLARE/@variables compose over the core pipeline; they never fork it.

