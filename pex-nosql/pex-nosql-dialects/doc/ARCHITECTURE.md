# pex-nosql-dialects — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

The shared, pluggable NoSQL dialect layer: SPI + discovery + routing + the
default CORE document dialect. Each vendor dialect is its own deployable
module implementing the SPI.

## Design

```mermaid
flowchart LR
    P[NoSqlDialectsPlugin<br/>PexPlugin, load order 240] -->|initialize| R[NoSqlDialectRegistry]
    SL[META-INF/services<br/>one file per dialect jar] -->|ServiceLoader| R
    D[NoSqlDialectDatabase<br/>NoSqlDialect] -->|resolve at construction| R
    R -->|CORE| A[DefaultNoSqlDialectProvider<br/>this module]
    R -->|MONGODB| M[pex-nosql-dialect-mongodb]
    R -->|CASSANDRA| C[pex-nosql-dialect-cassandra]
    A --> N[pex-nosql-core<br/>in-memory document store]
```

### Key decisions

- **Pluggable provider SPI** — NoSQL dialects expose dialect-shaped API
  surfaces (fluent document API, CQL session), not a uniform
  `execute(String)` surface, so the provider owns backend creation
  (`createBackend()`) and command dispatch; the router exposes the backend
  untyped and callers cast to the concrete backend class.
- **Fail-fast construction** — `NoSqlDialectDatabase` construction resolves
  the provider and creates the backend; a missing module is a construction
  error naming the module.
- **Default dialect in the shared module** — `DefaultNoSqlDialectProvider`
  (CORE) exposes the pex-nosql-core document store through its collection
  API; at least one working dialect ships without any extra dependency.
- **Split jars, same packages** — dialect modules keep the original
  `ssg.pex.nosql.dialects.<vendor>` packages; consumers of the public API
  compile unchanged, and deployment can ship a subset of dialects.

### Dialect pattern (in the dialect modules)

- **1:1 builder → operator mapping** (MongoDB) — every fluent method emits
  exactly one documented core operator structure.
- **CQL as a string dialect** (Cassandra) — `CqlParser` produces the same
  operator structures the MongoDB builders emit; parse errors carry the
  offending token position.
