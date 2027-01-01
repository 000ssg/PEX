# pex-nosql-dialect-cassandra

Apache Cassandra CQL dialect for PEX: `CqlParser` (CQL string parsing),
`CqlExecutor`, `CassandraDatabase` / `CassandraSession` (keyspace + table
model), `CassandraSchema`, prepared statements — executed against the
pex-nosql-core in-memory store. Ships as a pluggable `NoSqlDialectProvider`
— the CQL surface is available when this module is on the classpath.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 32](https://img.shields.io/badge/tests-32-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-nosql-core`
- `pex-nosql-dialects`
- `pex-base`

## Features

- CQL parsing: `CREATE TABLE`, `INSERT`, `SELECT`, `UPDATE`, `DELETE`,
  `TRUNCATE`, `DROP`, prepared statements
- Keyspace + table model with session-scoped schema
- `CassandraResultSet` row access

## Usage

```java
try (var db = new CassandraDatabase()) {
    var session = db.session();
    session.execute("CREATE TABLE ks.t (id UUID PRIMARY KEY, val TEXT)");
    session.execute("INSERT INTO ks.t (id, val) VALUES (uuid(), 'x')");
    var rows = session.execute("SELECT * FROM ks.t").rows();
}
```

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.nosql.dialects.cassandra` | `CassandraDialectProvider` (SPI), `CassandraDatabase`, `CassandraSession`, `CassandraSchema`, `CassandraResultSet`, `CqlParser`, `CqlExecutor`, `PreparedStatement` |

## Test Coverage

- CassandraFeatureTest — CQL parse round-trips, session operations,
  prepared statements, TTL.

Cross-dialect compliance: [pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md).

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)
