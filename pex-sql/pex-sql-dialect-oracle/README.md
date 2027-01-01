# pex-sql-dialect-oracle

Oracle SQL dialect for PEX: hierarchical queries (CONNECT BY), ROWNUM, DUAL, sequences, global temporary tables, and the Oracle function set (NVL, NVL2, DECODE, TO_CHAR, TO_NUMBER, SYSDATE, MONTHS_BETWEEN, ADD_MONTHS, TRUNC, REGEXP_LIKE, REGEXP_SUBSTR). Ships as a pluggable `SqlDialect` implementation — the Oracle surface is available when this module is on the classpath.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 40](https://img.shields.io/badge/tests-40-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-sql-dialects`
- `pex-base`

## Features

- Hierarchical queries: `CONNECT BY` / `START WITH`
- `ROWNUM` pseudo-column, `SELECT ... FROM DUAL`
- Sequences and `GLOBAL TEMPORARY TABLE`
- Functions: `NVL`, `NVL2`, `DECODE`, `TO_CHAR`, `TO_NUMBER`, `SYSDATE`, `MONTHS_BETWEEN`, `ADD_MONTHS`, `TRUNC`, `REGEXP_LIKE`, `REGEXP_SUBSTR`
- Anonymous PL/SQL-style blocks (parsed, structural)

## Usage

```java
try (var db = new InMemoryDatabase();
     var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.ORACLE)) {
    var r = dialectDb.execute("SELECT NVL(name, 'x') FROM t WHERE ROWNUM <= 5");
}
```


## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.sql.dialects.oracle` | OracleDialect (SPI), OracleParser, OracleExecutor, OracleFunctions, OracleNodes |

## Test Coverage

- OracleDialectTest — golden parse + function-table + end-to-end execution

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)

