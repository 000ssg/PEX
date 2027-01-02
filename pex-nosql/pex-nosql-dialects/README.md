# pex-nosql-dialects

Pluggable NoSQL dialect layer for PEX: the `NoSqlDialectProvider` SPI,
the `NoSqlDialectRegistry` (ServiceLoader discovery), the
`NoSqlDialectDatabase` router, and the **default CORE document dialect**
(`DefaultNoSqlDialectProvider`, backed directly by the pex-nosql-core
in-memory document store).

Vendor dialects are **separate deployable modules** — each registers
itself through the SPI and is picked up when its jar is on the classpath:

| Module | `NoSqlDialect` | Surface |
|--------|----------------|---------|
| `pex-nosql-dialect-mongodb` | `MONGODB` | fluent document API (MongoQuery/MongoUpdate/MongoPipeline) |
| `pex-nosql-dialect-cassandra` | `CASSANDRA` | CQL string dialect (CqlParser, CassandraSession) |

This module itself ships **at least one always-available dialect** (CORE),
so a PEX NoSQL deploy works with only `pex-nosql-core` + `pex-nosql-dialects`.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.3.0-SNAPSHOT](https://img.shields.io/badge/version-0.3.0-SNAPSHOT-orange)
![Tests 8](https://img.shields.io/badge/tests-8-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-nosql-core`
- `pex-base`

## Features

### Pluggable dialect SPI

- `NoSqlDialectProvider` — the contract: `type()`, `createBackend()`,
  `execute(command, backend)`, `database(backend)`, `close(backend)`
- `NoSqlDialectRegistry` — ServiceLoader discovery, idempotent, lookup
  fail-fast with an actionable error (names the missing module)
- `NoSqlDialectDatabase` — the consumer-facing router; resolves the
  provider at construction (fail-fast) and creates the backend; exposes
  the backend untyped (`backend()`, callers cast) — no compile-time
  dependency on any vendor dialect

### Default CORE dialect

`DefaultNoSqlDialectProvider` (this module) exposes the pex-nosql-core
in-memory document store directly through its collection API — the NoSQL
analog of the ANSI SQL default dialect in pex-sql-dialects.

## Usage

```java
// CORE — always available
try (var dialect = new NoSqlDialectDatabase(NoSqlDialect.CORE)) {
    var db = (InMemoryNoSqlDatabase) dialect.backend();
    db.createCollection("users");
}

// MongoDB — available when pex-nosql-dialect-mongodb is on the classpath
try (var dialect = new NoSqlDialectDatabase(NoSqlDialect.MONGODB)) {
    var mongo = (MongoDbDatabase) dialect.backend();
    mongo.getMongoCollection("users").insertOne(Document.of("name", "Alice"));
}
```

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.nosql.dialects` | `NoSqlDialectProvider` (SPI), `NoSqlDialectRegistry`, `NoSqlDialect`, `NoSqlDialectDatabase`, `DefaultNoSqlDialectProvider`, `NoSqlDialectsPlugin` |

## Test Coverage

- NoSqlDialectRegistryTest — SPI contract: default availability, fail-fast
  message, test registration
- NoSqlDialectDatabaseTest — router: CORE collection API, execute
  redirection, fail-fast construction, close semantics

Cross-dialect feature matrix: [pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md).

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)
