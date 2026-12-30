# pex-nosql-core — Architecture

Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

`pex-nosql-core` is the dialect-free NoSQL engine: an in-memory document
store with three evaluator layers — query, update, aggregation — defined so
that any dialect front-end (MongoDB fluent API, CQL parser, …) maps onto the
same operator structures.

## Design

```mermaid
flowchart LR
    Q[QueryEvaluator<br/>15 operators] --> S[Document Store]
    U[UpdateEvaluator<br/>7 operators] --> S
    S --> A[AggregationEngine<br/>10 pipeline stages]
    D[ dialect front-ends<br/>(pex-nosql-dialects)] --> Q
    D --> U
    D --> A
```

### Key decisions

- **Operators as data** — a query/update/pipeline is an operator structure
  that the evaluators interpret. This keeps the core dialect-free: a new
  dialect adds a mapping, never new engine logic.
- **Pure evaluators, mutable store** — the evaluators are pure functions
  over (operator, documents); the store is the only mutable component, which
  makes every evaluator regression-testable without shared state.
- **Stream-composed pipeline** — aggregation stages transform document
  streams and never mutate input documents, so stages compose and a long
  pipeline stays lazy where the source is a stream.

## Testing

Per-operator unit tests (match/no-match/boundary) and end-to-end flows
through the in-memory store. Compliance matrix:
[doc/COMPLIANCE.md](COMPLIANCE.md).
