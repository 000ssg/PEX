# pex-sql-core — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

The complete SQL parsing and execution stack: tokenizer, recursive-descent
parser, `InMemoryDatabase` facade, query/DML/DDL executors, join/aggregate/
sort engines, transactions with undo log, 19 built-in SQL functions.

## Package Structure

- `ssg.pex.sql.grammar` — SqlTokenizer, SqlParser, SqlDialects (grammar variation constants)
- `ssg.pex.sql.ast` — sealed SqlNode hierarchy (SELECT/INSERT/UPDATE/DELETE, DDL, expressions)
- `ssg.pex.sql.dbms` — InMemoryDatabase (LRU parse cache, executeBatch), `executor` (QueryExecutor, DmlExecutor, DdlExecutor, JoinEngine, AggregateEngine, SortEngine, ExpressionEvaluator), `transaction` (TransactionManager, SAVEPOINT + change-log undo), `result`
- `ssg.pex.sql.handler` / `function` — handler + built-in function wiring

## Module Invariants

- Registers through the plugin SPI (`SqlPlugin`, load order 200).
- `InMemoryDatabase` is the single public facade — tests and callers go
  through it; the executors are internal.
- The parse cache is an LRU keyed on the normalized statement — a cache hit
  must return an equivalent (not aliased) AST.
- `QueryExecutor` is a lazy stream pipeline with predicate push-down —
  adding a new operator must preserve laziness (no eager materialization of
  unbounded streams).
- Transactions: every DML writes to the change log BEFORE applying — undo
  must be able to revert partial statements.

## Testing

- Per-executor unit suites + full-pipeline integration through
  `InMemoryDatabase` (parse → plan → execute → result).
- Transaction tests assert undo across SAVEPOINT/ROLLBACK/COMMIT boundaries.
- Feature-compliance matrix: see [doc/COMPLIANCE.md](doc/COMPLIANCE.md)
  (backed by the compliance test suite; the test count lives in the README
  badge).
