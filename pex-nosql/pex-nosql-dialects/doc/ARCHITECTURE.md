# pex-nosql-dialects — Architecture

Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

`pex-nosql-dialects` provides the dialect front-ends for pex-nosql-core:
the MongoDB fluent API and the CQL (Cassandra) string dialect.

## Design

```mermaid
flowchart TD
    M[MongoQuery / MongoUpdate / MongoPipeline<br/>fluent builders] --> C[pex-nosql-core<br/>operator evaluators]
    CQL[CqlParser<br/>CQL string dialect] --> C
    C --> S[Document Store]
```

### Key decisions

- **1:1 builder → operator mapping** — every fluent method emits exactly
  one documented core operator structure; the builder never short-circuits
  to engine internals. A mapping without a corresponding core operator is a
  bug, not a feature.
- **CQL as a string dialect** — `CqlParser` produces the same operator
  structures the MongoDB builders do; parse errors carry the offending token
  position in the `Result` failure.
- **New dialect = new package** — the core engine stays dialect-free (see
  [pex-nosql-core architecture](../pex-nosql-core/doc/ARCHITECTURE.md)).

## Testing

Builder → operator-structure equality tests, CQL parse round-trips, and
end-to-end execution through the in-memory store. Cross-dialect feature
matrix: root [doc/NOSQL_COMPLIANCE.md](../../../doc/NOSQL_COMPLIANCE.md).
