# pex-sql-dialects

Pluggable SQL dialect layer for PEX: the `SqlDialect` SPI, the
`SqlDialectRegistry` (ServiceLoader discovery), the `DialectDatabase`
router, the function registry, and the **default ANSI SQL dialect**
(`AnsiSqlDialect`, delegating to the pex-sql-core standard engine).

Vendor dialects and special engines are **separate deployable modules** —
each registers itself through the SPI and is picked up when its jar is on
the classpath:

| Module | `DialectType` | Surface |
|--------|---------------|---------|
| `pex-sql-dialect-oracle` | `ORACLE` | CONNECT BY, ROWNUM, DUAL, NVL, DECODE, ... |
| `pex-sql-dialect-mssql` | `MSSQL` | TOP N, `#temp`, ISNULL, DECLARE/@variables, ... |
| `pex-sql-dialect-mysql` | `MYSQL` | ON DUPLICATE KEY UPDATE, REPLACE INTO, SHOW, ... |
| `pex-sql-dialect-postgresql` | `POSTGRESQL` | ON CONFLICT, RETURNING, `::` cast, ILIKE, ... |
| `pex-sql-engines` | `COLUMNAR` / `TIMESERIES` / `FULLTEXT` / `SPATIAL` | special storage engines |

This module itself ships **at least one always-available dialect** (ANSI),
so a PEX SQL deploy works with only `pex-sql-core` + `pex-sql-dialects`.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 8](https://img.shields.io/badge/tests-8-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-base`

## Features

### Pluggable dialect SPI

- `SqlDialect` — the contract: `type()`, `execute(sql, db, registry)`,
  `registerFunctions(registry)`, `engine(db)`
- `SqlDialectRegistry` — ServiceLoader discovery, idempotent, lookup
  fail-fast with an actionable error (names the missing module)
- `DialectDatabase` — the consumer-facing router; resolves the dialect at
  construction (fail-fast) and registers its functions before the first
  statement; holds **no compile-time dependency on any specific dialect**

### Default ANSI dialect

`AnsiSqlDialect` (this module) delegates to the pex-sql-core standard
engine — ISO/IEC 9075 (SQL:2016) foundation surface.

## Usage

```java
// ANSI — always available
try (var db = new InMemoryDatabase();
     var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.ANSI)) {
    dialectDb.execute("SELECT * FROM t LIMIT 5");
}

// Oracle — available when pex-sql-dialect-oracle is on the classpath
try (var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.ORACLE)) {
    dialectDb.execute("SELECT NVL(name, 'x') FROM t WHERE ROWNUM <= 5");
}
```

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.sql.dialects` | `SqlDialect` (SPI), `SqlDialectRegistry`, `DialectDatabase`, `DialectFunctionRegistry`, `AnsiSqlDialect`, `DialectsPlugin` |

## Test Coverage

- SqlDialectRegistryTest — SPI contract: default availability, fail-fast
  message, test registration
- DialectDatabaseTest — router: ANSI execution, fail-fast construction,
  no-engine for parser dialects, empty function registry for ANSI

Cross-dialect feature matrix: [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/doc/COMPLIANCE.md).

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)
