# pex-nosql-core — Spec Compliance

Current-state matrix for the dialect-free NoSQL engine. The cross-dialect
feature matrix (MONGODB × CASSANDRA) is a single home in the root
[doc/NOSQL_COMPLIANCE.md](../../../doc/NOSQL_COMPLIANCE.md) — this page
covers the operator classes owned by this module.

**Test ref**: `NoSqlFeatureComplianceTest` + per-evaluator unit suites.
The test count lives in the README `Tests` shield.

## Operator classes (MongoDB-style semantics)

| Surface | Scope | Status | Test ref |
|---------|-------|--------|----------|
| Query operators (`QueryEvaluator`) | 15 operators (equality, comparison, set, element, logical, text) | ✓ | QueryEvaluatorTest |
| Update operators (`UpdateEvaluator`) | 7 operators (set, unset, inc, push, pop, pull, rename-class) | ✓ | UpdateEvaluatorTest |
| Aggregation pipeline (`AggregationEngine`) | 10 stages (match, project, group, sort, limit, skip, unwind, addFields, replaceRoot, sample-class) | ✓ | AggregationEngineTest |
| Document store (CRUD, schemaless) | insert/find/update/delete | ✓ | store test suite |

## Known limitations (current state)

- In-memory document store — no persistence, no wire protocol.
- Operator semantics follow the documented MongoDB-style behavior; where a
  vendor nuance differs it is noted in the root matrix, not here.
