# pex-sql-dialects — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

The shared, pluggable SQL dialect layer: SPI + discovery + routing + the
default ANSI dialect. Each vendor dialect and special engine is its own
deployable module implementing the SPI.

## Design

```mermaid
flowchart LR
    P[DialectsPlugin<br/>PexPlugin, load order 230] -->|initialize| R[SqlDialectRegistry]
    SL[META-INF/services<br/>one file per dialect jar] -->|ServiceLoader| R
    D[DialectDatabase<br/>DialectType] -->|resolve at construction| R
    R -->|ANSI| A[AnsiSqlDialect<br/>this module]
    R -->|ORACLE ... | V[Vendor dialect module]
    R -->|COLUMNAR ... | E[pex-sql-engines]
    A --> C[pex-sql-core engine]
    D -->|registerFunctions before 1st statement| F[DialectFunctionRegistry]
```

### Key decisions

- **Pluggable SPI** — `SqlDialect` (type / execute / registerFunctions /
  engine) is the only contract. Discovery via `ServiceLoader` is idempotent
  and lazy; `DialectDatabase` construction is fail-fast and registers the
  dialect's functions before the first statement, so `functionRegistry()`
  is fully populated from construction time.
- **Default dialect in the shared module** — `AnsiSqlDialect` (delegating
  to the pex-sql-core standard engine) guarantees at least one working
  dialect without any extra dependency; vendor dialects layer on top.
- **Engines as dialects** — engine modules implement `SqlDialect.engine(db)`
  to expose their per-database stateful engine; `DialectDatabase.engine()`
  returns it untyped, callers cast.
- **Split jars, same packages** — dialect modules keep the original
  `ssg.pex.sql.dialects.<vendor>` packages; consumers of the public API
  compile unchanged, but deployment can now ship a subset of dialects.

### Dialect pattern (in the dialect modules)

Each vendor dialect follows the same four-class pattern:
1. **Parser** — heuristic detection of dialect-specific syntax; delegates
   to `SqlParser` for shared SQL
2. **Executor** — augments `InMemoryDatabase` execution for dialect
   statements; cached per `InMemoryDatabase` (IdentityHashMap) in the
   dialect's SPI adapter
3. **Functions** — populates `DialectFunctionRegistry` via
   `registerFunctions`
4. **Nodes** — additional AST node records for dialect constructs

### Known issues

- **Dialect detection by regex** — parsers detect dialect syntax by keyword
  search in the SQL string; keywords inside string literals or comments are
  not excluded. Proposal: explicit `DialectHint` on `DialectDatabase.execute()`.
- **Oracle post-processing overhead** — `applyOracleFunctions()` (in
  pex-sql-dialect-oracle) re-executes `SELECT *` after the main query,
  O(N) extra work for large result sets.
