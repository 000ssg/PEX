# pex-nosql-dialect-cassandra — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

The Cassandra CQL dialect: `CqlParser` + `CqlExecutor` + the
`CassandraDatabase`/`CassandraSession` API on the pex-nosql-core store.
Pluggable via `NoSqlDialectProvider`.

## Package Structure

- `ssg.pex.nosql.dialects.cassandra` — CQL parser/executor, database/session/schema API, `CassandraDialectProvider` (SPI)

## Module Invariants

- `CqlParser` is a string-dialect parser: parse errors carry the offending
  token position in the `Result` failure.
- CQL maps onto the same core operator structures the MongoDB builders
  emit — no dialect-forked execution path.
- The dialect is resolved fail-fast at `NoSqlDialectDatabase`
  construction.

## Testing

CQL parse round-trips, session end-to-end tests, prepared statements.
Cross-dialect compliance in
[pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/).
