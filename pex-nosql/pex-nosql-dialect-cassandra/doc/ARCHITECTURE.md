# pex-nosql-dialect-cassandra — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

The Cassandra CQL dialect — string-based CQL parsing and execution plus the
`CassandraDatabase`/`CassandraSession` API on the pex-nosql-core store,
exposed through the pluggable `NoSqlDialectProvider` SPI.

## Design

```mermaid
flowchart LR
    A[CQL string] --> B[CqlParser]
    B --> C[CqlExecutor]
    C --> D[pex-nosql-core<br/>operator evaluators]
    S[CassandraSession] --> C
    P[CassandraDialectProvider<br/>SPI, NoSqlDialect.CASSANDRA] --> S
    R[NoSqlDialectRegistry<br/>ServiceLoader discovery] --> P
```

### Key decisions

- **CQL as a string dialect** — `CqlParser` produces the same operator
  structures the MongoDB builders emit; parse errors carry the offending
  token position in the `Result` failure.
- **Pluggable provider** — `CassandraDialectProvider` registers the dialect
  via `META-INF/services/ssg.pex.nosql.dialects.NoSqlDialectProvider`.
- **Backend shape** — `CassandraDatabase` wraps the core store
  (`underlying()`); it is not itself a `NoSqlDatabase`, so the router
  exposes it untyped via `backend()` and resolves `getDatabase()` through
  the provider.
