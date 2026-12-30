# pex-nosql-dialect-mongodb

MongoDB document dialect for PEX: the fluent Java API matching the
MongoDB driver pattern (`MongoQuery` / `MongoUpdate` / `MongoPipeline`
builders, `MongoDbDatabase` / `MongoCollection`), executed against the
pex-nosql-core in-memory document store. Ships as a pluggable
`NoSqlDialectProvider` — the MongoDB surface is available when this
module is on the classpath.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 43](https://img.shields.io/badge/tests-43-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-nosql-core`
- `pex-nosql-dialects`
- `pex-base`

## Features

- Fluent query builders: `MongoQuery.eq/gt/gte/lt/lte/in/nin/and/or/not/exists/regex...`
- Update builders: `MongoUpdate.set/unset/inc/push/pull...`
- Aggregation pipeline: `MongoPipeline.match(...).group(...).sort(...).limit(n)`
- `MongoDbDatabase` / `MongoCollection` — insert/insertMany/find/update/
  delete/aggregate over the core document store

## Usage

```java
var mongo = new MongoDbDatabase();
var users = mongo.getMongoCollection("users");
users.insertOne(Document.of("name", "Alice", "dept", "Engineering"));
var engineers = users.find(MongoQuery.eq("dept", "Engineering")).toList();
```

Or through the pluggable router:

```java
try (var dialect = new NoSqlDialectDatabase(NoSqlDialect.MONGODB)) {
    var mongo = (MongoDbDatabase) dialect.backend();
    ...
}
```

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.nosql.dialects.mongodb` | `MongoDbDialectProvider` (SPI), `MongoDbDatabase`, `MongoCollection`, `MongoQuery`, `MongoUpdate`, `MongoPipeline`, `MongodbExecutor` |

## Test Coverage

- MongoDbFeatureTest — builder → operator-structure mapping, end-to-end
  execution, TTL, indexes
- NoSqlBenchmarkTest — throughput checks over the fluent API

Cross-dialect compliance: [pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md).

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)
