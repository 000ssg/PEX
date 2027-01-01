# pex-sql-dialect-mysql

MySQL 8 dialect for PEX: ON DUPLICATE KEY UPDATE, REPLACE INTO, SHOW TABLES/DATABASES, DESCRIBE, and the MySQL function set (IF, IFNULL, LOCATE, DATE_FORMAT, LPAD/RPAD, ...). Ships as a pluggable `SqlDialect` implementation.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 35](https://img.shields.io/badge/tests-35-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-sql-dialects`
- `pex-base`

## Features

- `ON DUPLICATE KEY UPDATE`, `REPLACE INTO`
- `SHOW TABLES`, `SHOW DATABASES`, `DESCRIBE`/`DESC`
- Functions: `IF`, `IFNULL`, `LOCATE`, `DATE_FORMAT`, `LPAD`/`RPAD`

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
| `ssg.pex.sql.dialects.mysql` | MysqlDialect (SPI), MysqlParser, MysqlExecutor, MysqlFunctions, MysqlNodes |

## Test Coverage

- MysqlDialectTest — golden parse + function-table + end-to-end execution

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)

