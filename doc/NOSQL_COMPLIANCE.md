# PEX NoSQL Compliance — Index

Per-dialect compliance detail (standard → grammar → implementation →
limitations) lives in each dialect module; the cross-dialect feature matrix
lives in the integration-tests module.

## Matrix home

- [pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md](pex-nosql/pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md) —
  the cross-dialect feature support matrix (MONGODB × CASSANDRA) and query
  operator coverage. Proven by
  `./gradlew :pex-nosql:pex-nosql-dialects-integration-tests:test`.

## Per-dialect compliance

| Dialect | Compliance detail |
|---------|-------------------|
| Default (CORE) | [pex-nosql-dialects/doc/COMPLIANCE.md](pex-nosql/pex-nosql-dialects/doc/COMPLIANCE.md) |
| MongoDB | [pex-nosql-dialect-mongodb/doc/COMPLIANCE.md](pex-nosql/pex-nosql-dialect-mongodb/doc/COMPLIANCE.md) |
| Cassandra | [pex-nosql-dialect-cassandra/doc/COMPLIANCE.md](pex-nosql/pex-nosql-dialect-cassandra/doc/COMPLIANCE.md) |

## Grammar artifacts

Each pex-nosql module ships EBNF grammar files alongside its implementation.
These are the authoritative specification of the supported syntax; parsers
and builders must be kept in sync with them.

| File | Module | Description |
|------|--------|-------------|
| `nosql-query.ebnf` | pex-nosql-core | Filter document operators, dot-notation field paths |
| `nosql-operations.ebnf` | pex-nosql-core | CRUD operations, update operators, aggregation pipeline stages |
| `mongodb.ebnf` | pex-nosql-dialect-mongodb | `MongoQuery`/`MongoUpdate`/`MongoPipeline` builder DSL, `MongoCollection` API |
| `cassandra.ebnf` | pex-nosql-dialect-cassandra | CQL: CREATE KEYSPACE/TABLE, INSERT/SELECT/UPDATE/DELETE, batches, TTL, types |

> **Rule**: whenever a new query operator, CQL statement, or
> MongoQuery/MongoUpdate method is added to the implementation, the
> corresponding `.ebnf` file must be updated in the same commit.
