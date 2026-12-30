# pex-nosql — Architecture

> Part of the PEX multi-module project. See [project architecture](../../doc/ARCHITECTURE.md) for project-wide context.
> Sub-module overviews: [pex-nosql-core](pex-nosql-core/doc/ARCHITECTURE.md) | [pex-nosql-dialects](pex-nosql-dialects/doc/ARCHITECTURE.md)

---

## Purpose

`pex-nosql` is the parent module for the NoSQL engine family. It contains no
source code itself — it aggregates two sub-modules and manages their shared
Maven/Gradle build configuration.

---

## Sub-Module Summary

| Sub-module | Description |
|------------|-------------|
| [pex-nosql-core](pex-nosql-core/doc/ARCHITECTURE.md) | Dialect-free engine: document store, `QueryEvaluator` (15 operators), `UpdateEvaluator` (7 operators), `AggregationEngine` (10 pipeline stages) |
| [pex-nosql-dialects](pex-nosql-dialects/doc/ARCHITECTURE.md) | MongoDB fluent API and CQL (Cassandra) string dialect, both mapping 1:1 onto core operators |

> Test counts: see each sub-module README `Tests` shield (the single home for the count).

---

## Dependency Hierarchy

```
pex-nosql-dialects ──► pex-nosql-core ──► pex-base
```

The core/dialects split mirrors pex-sql: the engine stays dialect-free, and
a new dialect adds a mapping package, never engine logic (see
[pex-nosql-core architecture](pex-nosql-core/doc/ARCHITECTURE.md)).
