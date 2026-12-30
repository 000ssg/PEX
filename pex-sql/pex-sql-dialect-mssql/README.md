# pex-sql-dialect-mssql

Microsoft SQL Server (Transact-SQL) dialect for PEX: TOP N, `#temp` tables, ISNULL, DECLARE/@variables, PRINT, CROSS APPLY, CONVERT, DATEDIFF, STUFF, FORMAT, OFFSET/FETCH. Ships as a pluggable `SqlDialect` implementation.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 32](https://img.shields.io/badge/tests-32-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-sql-dialects`
- `pex-base`

## Features

- `SELECT TOP N`, `#temp` table convention
- `ISNULL`, `CONVERT`, `DATEDIFF`, `STUFF`, `FORMAT`
- `DECLARE` / @variables, `PRINT`
- `CROSS APPLY`, `OFFSET ... FETCH`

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
| `ssg.pex.sql.dialects.mssql` | MssqlDialect (SPI), MssqlParser, MssqlExecutor, MssqlFunctions, MssqlNodes |

## Test Coverage

- MssqlDialectTest — golden parse + function-table + end-to-end execution

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)

