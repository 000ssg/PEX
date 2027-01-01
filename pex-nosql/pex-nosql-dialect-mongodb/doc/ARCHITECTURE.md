# pex-nosql-dialect-mongodb — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

The MongoDB document dialect — fluent builders and the
`MongoDbDatabase`/`MongoCollection` API on the pex-nosql-core document
store, exposed through the pluggable `NoSqlDialectProvider` SPI.

## Design

```mermaid
flowchart LR
    A[MongoQuery / MongoUpdate / MongoPipeline<br/>fluent builders] --> C[pex-nosql-core<br/>operator evaluators]
    B[MongoDbDatabase / MongoCollection] --> C
    P[MongoDbDialectProvider<br/>SPI, NoSqlDialect.MONGODB] --> B
    R[NoSqlDialectRegistry<br/>ServiceLoader discovery] --> P
```

### Key decisions

- **1:1 builder → operator mapping** — every fluent method emits exactly
  one documented core operator structure; the builder never short-circuits
  to engine internals.
- **Pluggable provider** — `MongoDbDialectProvider` registers the dialect
  via `META-INF/services/ssg.pex.nosql.dialects.NoSqlDialectProvider`;
  the shared router (`pex-nosql-dialects`) holds no compile-time
  dependency on this module.
- **Backend shape** — `MongoDbDatabase` implements `NoSqlDatabase`
  directly; `NoSqlDialectDatabase.backend()` returns it untyped, callers
  cast.
