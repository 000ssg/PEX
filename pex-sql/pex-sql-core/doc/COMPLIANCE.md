# pex-sql-core — Spec Compliance

Current-state matrix for the CORE (dialect-free) SQL surface. The full
cross-dialect matrix lives in the root
[doc/COMPLIANCE.md](../../../doc/COMPLIANCE.md) (single home) — this page
covers only the standard SQL features owned by this module.

**Test ref**: `SqlFeatureComplianceTest` (pex-sql-dialects, CORE column) +
the per-executor unit suites. The test count lives in the README `Tests`
shield.

## SQL:2016 (base) coverage

| Spec area | Status | Test ref |
|-----------|--------|----------|
| DDL: CREATE/DROP TABLE, INDEX, VIEW, PROCEDURE, TRIGGER | ✓ | DdlExecutorTest |
| DML: INSERT / UPDATE / DELETE + constraint enforcement | ✓ | DmlExecutorTest |
| SELECT: WHERE, GROUP BY, HAVING, ORDER BY, LIMIT, DISTINCT | ✓ | QueryExecutorTest |
| JOIN: INNER (hash for equi / nested-loop for non-equi), LEFT, RIGHT, FULL, CROSS | ✓ | JoinEngineTest |
| Aggregates: COUNT, SUM, AVG, MIN, MAX, GROUP_CONCAT | ✓ | AggregateEngineTest |
| Transactions: BEGIN/COMMIT/ROLLBACK/SAVEPOINT (change-log undo) | ✓ | TransactionManagerTest |
| Built-in functions (19: string/math/date/NULL classes) | ✓ | SqlFunctionsTest |
| Correlated subqueries | ✓ | QueryExecutorTest |
| Recursive CTEs / window functions / CUBE·ROLLUP | out of module — `pex-sql-olap` | — |
| Streaming / watermarks | out of module — `pex-sql-streaming` | — |

## Known limitations (current state)

- The engine is an in-memory simulator — no wire protocol, no client/server
  interface (that is `mdb-sql`'s territory, not PEX's).
- Predicate push-down is applied in the lazy stream pipeline; partial
  application is permitted (correctness over optimality).
