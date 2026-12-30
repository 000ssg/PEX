# pex-nosql-dialects — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

NoSQL dialect front-ends on pex-nosql-core: the MongoDB fluent API
(`MongoQuery`/`MongoUpdate`/`MongoPipeline`) and the CQL/Cassandra string
dialect (`CqlParser`).

## Package Structure

- `ssg.pex.nosql.dialects.mongodb` — fluent query/update/pipeline builders
- `ssg.pex.nosql.dialects.cassandra` — CqlParser + CQL node mapping

## Module Invariants

- The fluent builders emit the SAME operator structures the core evaluators
  consume — a builder method must map 1:1 to a documented core operator
  (no silent operator shortcuts).
- `CqlParser` is a string-dialect parser: parse errors carry the offending
  token position in the `Result` failure.
- New dialect = new package + mapping to core operators; the core engine
  stays dialect-free.

## Testing

- Builder → operator-structure equality tests (fluent call → expected core
  operator graph), CQL parse round-trips, and end-to-end execution through
  the in-memory store.
