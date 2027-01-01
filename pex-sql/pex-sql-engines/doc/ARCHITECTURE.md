# pex-sql-engines — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

Stateful special storage engines, exposed as engine-like `SqlDialect`
implementations discoverable through the `SqlDialectRegistry`.

## Design

```mermaid
flowchart LR
    A[SQL string] --> B[DialectDatabase<br/>DialectType.COLUMNAR etc.]
    B --> C[SqlDialectRegistry<br/>ServiceLoader discovery]
    C --> D[Engine dialect adapters<br/>this module]
    D -->|execute| E[Stateful engine<br/>one per InMemoryDatabase]
    D -->|engine()| F[Exposed via DialectDatabase.engine()<br/>caller casts to the engine class]
```

### Key decisions

- **One engine per database** — the adapters hold
  `IdentityHashMap<InMemoryDatabase, Engine>` caches; the engine instance is
  stateful (it owns column layouts, inverted indexes, buckets) and must be
  stable across statements on the same database.
- **Engines as dialects** — the SPI is uniform (`execute` + `engine`); engine
  dialects additionally return their engine from `engine(db)`, so callers get
  typed access without the shared module importing engine classes.
- **All four engines in one jar** — the engines share no dialect-specific
  surface and are always used together in tests/demos; splitting further
  would multiply jars without a deployment boundary to justify it.
