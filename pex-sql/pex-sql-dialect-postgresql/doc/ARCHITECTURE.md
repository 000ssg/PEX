# pex-sql-dialect-postgresql — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

PostgreSQL dialect for PEX: ON CONFLICT (upsert), INSERT … RETURNING, the `::` type cast, ILIKE, DISTINCT ON, GENERATE_SERIES, ARRAY literals, DO $$ blocks, and 25+ PostgreSQL functions. Ships as a pluggable `SqlDialect` implementation.

## Design

```mermaid
flowchart LR
    A[SQL string] --> B[DialectDatabase<br/>DialectType.POSTGRESQL]
    B --> C[PostgresqlDialect<br/>this module]
    C --> D[PostgresqlParser / PostgresqlExecutor]
    D --> E[pex-sql-core pipeline]
    C --> F[PostgresqlFunctions

 DialectFunctionRegistry]
```


### Key decisions

- **Pluggable SPI** — `PostgresqlDialect` registered via `META-INF/services/ssg.pex.sql.dialects.SqlDialect`.
- **One executor per database** — `IdentityHashMap<InMemoryDatabase, PostgresqlExecutor>` cache in `PostgresqlDialect`.
- **Cast syntax** — the `::` cast is a parser-level rewrite onto the core CAST expression.

