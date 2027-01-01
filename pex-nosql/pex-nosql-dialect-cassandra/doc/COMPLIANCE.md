# pex-nosql-dialect-cassandra — Spec Compliance

Four-layer compliance view: **standard** → **grammar** → **implementation** →
**limitations**. The cross-dialect feature matrix (MONGODB × CASSANDRA)
lives in [pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md)
(tested by `NoSqlFeatureComplianceTest`); the test count for this module
lives in the README `Tests` shield.

## Standard targeted

Apache Cassandra CQL (current stable) — data model (keyspace/table/
partition key) and the CQL statement set, as documented in the Apache
Cassandra documentation. The base store is the pex-nosql-core in-memory
engine.

## Grammar artifact

[cassandra.ebnf](../../src/main/resources/grammar/cassandra.ebnf) — the
EBNF for the CQL subset this dialect implements. It is a documentation
artifact (the parser is hand-written); where the two disagree, the tests
in this module are the source of truth.

## Implementation status

See the CASSANDRA column of the cross-dialect matrix in
[pex-nosql-dialects-integration-tests](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md).

## Implementation limitations

- In-memory wide-column simulation — no wire-level Cassandra, no
  clustering-key-aware consistency, no real prepared-statement round-trip.
- CQL subset: `$nin` / `$exists` / `$regex`-style query operators are not
  expressible in CQL (see the matrix).
- `replaceOne` is partial (CQL `INSERT`-only replacement semantics).
