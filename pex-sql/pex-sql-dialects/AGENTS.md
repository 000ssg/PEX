# pex-sql-dialects — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

The pluggable SQL dialect layer: `SqlDialect` SPI + ServiceLoader registry
+ the `DialectDatabase` router + the **default ANSI dialect**. Vendor
dialects (oracle/mssql/mysql/postgresql) and special engines live in their
own modules and register through the SPI.

## Package Structure

- `ssg.pex.sql.dialects` — `SqlDialect`, `SqlDialectRegistry`, `DialectDatabase`,
  `DialectFunctionRegistry`, `AnsiSqlDialect`, `DialectsPlugin`

## Module Invariants

- **No compile-time dialect imports** — this module must never import from
  `pex-sql-dialect-*` or `pex-sql-engines`. A new import is a pluggability
  regression.
- **Fail-fast construction** — `new DialectDatabase(db, ORACLE)` without
  `pex-sql-dialect-oracle` on the classpath throws `IllegalStateException`
  naming the missing module; do not weaken this to first-statement failure.
- **At least one dialect always ships here** — `AnsiSqlDialect` is the
  default; removing it breaks the "works with core + dialects only" deploy.
- Dialect discovery is triggered by the plugin SPI (`DialectsPlugin.initialize`)
  and lazily by the first registry lookup.

## Testing

- SPI contract tests (registry discovery, fail-fast message, test hooks)
  and router tests for the ANSI default. Per-dialect suites live in the
  dialect modules; cross-dialect compliance in
  [pex-sql-dialects-integration-tests](../pex-sql-dialects-integration-tests/).
