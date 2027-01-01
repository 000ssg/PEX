# pex-nosql-dialects — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

The pluggable NoSQL dialect layer: `NoSqlDialectProvider` SPI +
ServiceLoader registry + the `NoSqlDialectDatabase` router + the default
CORE document dialect. Vendor dialects (mongodb, cassandra) live in their
own modules and register through the SPI.

## Package Structure

- `ssg.pex.nosql.dialects` — `NoSqlDialectProvider`, `NoSqlDialectRegistry`,
  `NoSqlDialect`, `NoSqlDialectDatabase`, `DefaultNoSqlDialectProvider`,
  `NoSqlDialectsPlugin`

## Module Invariants

- **No compile-time vendor imports** — this module must never import from
  `pex-nosql-dialect-*`. A new import is a pluggability regression.
- **Fail-fast construction** — `new NoSqlDialectDatabase(MONGODB)` without
  `pex-nosql-dialect-mongodb` on the classpath throws `IllegalStateException`
  naming the missing module.
- **At least one dialect always ships here** — `DefaultNoSqlDialectProvider`
  (CORE) is the default; removing it breaks the "works with core + dialects
  only" deploy.
- **1:1 builder → operator mapping** (enforced in the dialect modules) —
  every fluent method emits exactly one documented core operator structure;
  the core engine stays dialect-free.
- Dialect discovery is triggered by the plugin SPI
  (`NoSqlDialectsPlugin.initialize`) and lazily by the first registry lookup.

## Testing

- SPI contract tests (registry discovery, fail-fast message, test hooks)
  and router tests for the CORE default. Per-dialect suites live in the
  dialect modules; cross-dialect compliance in
  [pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/).
