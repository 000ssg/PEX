# pex-nosql-dialect-mongodb — Spec Compliance

Four-layer compliance view: **standard** → **grammar** → **implementation** →
**limitations**. The cross-dialect feature matrix (MONGODB × CASSANDRA)
lives in [pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md)
(tested by `NoSqlFeatureComplianceTest`); the test count for this module
lives in the README `Tests` shield.

## Standard targeted

MongoDB (current stable) — query operators, update operators, and the
aggregation pipeline, as documented in the MongoDB Manual. The base
document store is the pex-nosql-core in-memory engine.

## Grammar artifact

[mongodb.ebnf](../../src/main/resources/grammar/mongodb.ebnf) — the EBNF
for the document/query syntax this dialect models. It is a documentation
artifact (the fluent builders are the primary surface); where the two
disagree, the tests in this module are the source of truth.

## Implementation status

See the MONGODB column of the cross-dialect matrix in
[pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md).

## Implementation limitations

- In-memory document store — no wire-level MongoDB, no real indexing
  engine, no replica semantics.
- `replaceOne` semantics follow the core replace operator; partial
  (merge-style) replaces are not supported.
