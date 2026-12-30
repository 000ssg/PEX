# pex-nosql-dialect-mongodb — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

The MongoDB document dialect: fluent query/update/pipeline builders plus
`MongoDbDatabase`/`MongoCollection`, executed against the pex-nosql-core
in-memory document store. Pluggable via `NoSqlDialectProvider`.

## Package Structure

- `ssg.pex.nosql.dialects.mongodb` — the fluent builders, the database/collection API, and `MongoDbDialectProvider` (SPI)

## Module Invariants

- **1:1 builder → operator mapping** — every fluent method emits exactly
  one documented core operator structure; the builder never short-circuits
  to engine internals. A mapping without a corresponding core operator is a
  bug, not a feature.
- The dialect is resolved fail-fast at `NoSqlDialectDatabase`
  construction — a missing module is a construction error, not a
  first-command error.

## Testing

Builder → operator-structure equality tests, end-to-end execution through
the in-memory store, TTL behavior. Cross-dialect compliance in
[pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/).
