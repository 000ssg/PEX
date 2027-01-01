# pex-sql-dialect-postgresql

PostgreSQL dialect for PEX: ON CONFLICT (upsert), INSERT … RETURNING, the `::` type cast, ILIKE, DISTINCT ON, GENERATE_SERIES, ARRAY literals, DO $$ blocks, and 25+ PostgreSQL functions. Ships as a pluggable `SqlDialect` implementation.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 63](https://img.shields.io/badge/tests-63-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-sql-dialects`
- `pex-base`

## Features

- `ON CONFLICT DO NOTHING / DO UPDATE`, `INSERT ... RETURNING`
- `::` type cast, `ILIKE`, `DISTINCT ON`
- `GENERATE_SERIES`, ARRAY literals, `DO $$` blocks
- 25+ PostgreSQL functions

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
| `ssg.pex.sql.dialects.postgresql` | PostgresqlDialect (SPI), PostgresqlParser, PostgresqlExecutor, PostgresqlFunctions, PostgresqlNodes |

## Test Coverage

- PostgresqlDialectTest — golden parse + function-table + end-to-end execution

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)

