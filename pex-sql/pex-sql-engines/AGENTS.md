# pex-sql-engines — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Special storage engines (columnar, time-series, full-text, spatial) exposed
through the pluggable `SqlDialect` SPI as engine-like dialects.

## Package Structure

- `ssg.pex.sql.dialects.engines` — four engine-like `SqlDialect` adapters + the four stateful engine classes

## Module Invariants

- Engine dialects are **stateful per database**: each adapter keeps an
  `IdentityHashMap<InMemoryDatabase, Engine>` cache; `DialectDatabase.engine()`
  must return the same instance for the same database.
- Engine dialects answer `engine(db)` with the bound engine; parser-based
  dialects return `null` from `SqlDialect.engine`.
- The shared router (`pex-sql-dialects`) holds no compile-time dependency on
  this module — the engine surface exists only when this jar is on the classpath.

## Testing

- Per-engine execution tests, engine-instance identity per database, and
  `DialectDatabase` routing through all four `DialectType` values.
  Cross-module integration: [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/).
