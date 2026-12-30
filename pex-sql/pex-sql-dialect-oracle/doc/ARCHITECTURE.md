# pex-sql-dialect-oracle — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

Oracle SQL dialect for PEX: hierarchical queries (CONNECT BY), ROWNUM, DUAL, sequences, global temporary tables, and the Oracle function set (NVL, NVL2, DECODE, TO_CHAR, TO_NUMBER, SYSDATE, MONTHS_BETWEEN, ADD_MONTHS, TRUNC, REGEXP_LIKE, REGEXP_SUBSTR). Ships as a pluggable `SqlDialect` implementation — the Oracle surface is available when this module is on the classpath.

## Design

```mermaid
flowchart LR
    A[SQL string] --> B[DialectDatabase<br/>DialectType.ORACLE]
    B --> C[SqlDialectRegistry<br/>ServiceLoader discovery]
    C --> D[OracleDialect<br/>this module]
    D --> E[OracleParser / OracleExecutor]
    E --> F[pex-sql-core pipeline]
    D --> G[OracleFunctions

 DialectFunctionRegistry]
```


### Key decisions

- **Pluggable SPI** — `OracleDialect` implements `ssg.pex.sql.dialects.SqlDialect` and is registered via `META-INF/services/ssg.pex.sql.dialects.SqlDialect`; the shared router (`pex-sql-dialects`) holds no compile-time dependency on this module.
- **One executor per database** — `OracleDialect` keeps an `IdentityHashMap<InMemoryDatabase, OracleExecutor>` cache: one stateful executor per database instance.
- **Function registration at construction** — `DialectDatabase` construction resolves the dialect and calls `registerFunctions`, so `functionRegistry()` is fully populated before the first statement (fail-fast: constructing an ORACLE `DialectDatabase` without this module throws `IllegalStateException`).
### Dialect detection by regex

`OracleParser` detects dialect syntax by keyword/operator search in the SQL string. This can fail for keywords inside string literals or comments; see the shared module's known issues.

### Oracle function post-processing overhead

`applyOracleFunctions()` re-executes `SELECT *` after the main query and evaluates Oracle function expressions row-by-row (O(N) extra work for large result sets). New Oracle functions must not deepen this pattern without a REQUIREMENTS entry.
