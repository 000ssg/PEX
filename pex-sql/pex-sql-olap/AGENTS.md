# pex-sql-olap — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

OLAP extensions on top of pex-sql-core: 14 window functions, CTEs,
CUBE/ROLLUP, MERGE, PIVOT/UNPIVOT.

## Package Structure

- `ssg.pex.sql.olap.parser` — OLAP clause parsing (WINDOW, OVER, CTE, CUBE/ROLLUP, PIVOT)
- `ssg.pex.sql.olap.ast` — OLAP node extensions
- `ssg.pex.sql.olap.executor` — window/CTE/rollup/merge/pivot execution

## Module Invariants

- Depends on pex-sql-core for the base pipeline — OLAP nodes compose over
  the core `QueryExecutor`, they do not re-implement it.
- Window function frame semantics follow the documented default frame
  (see doc/ARCHITECTURE.md) — a frame-clause change is a public behavior
  change and goes through the module REQUIREMENTS entry.
- CTE resolution is single-scan per statement: a recursive CTE must terminate
  on the fixpoint, not on a counter.

## Testing

- Window-frame boundary tests (peer partitioning, empty frames,
  RANGE vs ROWS), CTE recursion fixpoint tests, CUBE/ROLLUP enumeration
  tests. All in-memory via the in-project database.
