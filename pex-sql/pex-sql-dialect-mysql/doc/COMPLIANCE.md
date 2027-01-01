# pex-sql-dialect-mysql — Spec Compliance

Four-layer compliance view per [doc/DOCUMENTATION_PRINCIPLES.md](../../../doc/DOCUMENTATION_PRINCIPLES.md):
**standard** (what the dialect claims to implement) → **grammar** (the EBNF
artifact in this module) → **implementation** (what the code does) →
**limitations** (known gaps). The cross-dialect feature matrix lives in
[pex-sql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-sql-dialects-integration-tests/doc/COMPLIANCE.md)
(tested by `SqlFeatureComplianceTest`); the test count for this module
lives in the README `Tests` shield.

## Standard targeted

MySQL 8 — MySQL 8.0 Reference Manual (https://dev.mysql.com/doc/refman/8.0/en/). The base SQL surface is the standard engine of pex-sql-core
(see its [doc/COMPLIANCE.md](../pex-sql-core/doc/COMPLIANCE.md)).

## Grammar artifact

[mysql.ebnf](../../src/main/resources/grammar/mysql.ebnf) — the EBNF for this dialect's
extensions. It is a documentation artifact (the parser is hand-written);
where the two disagree, the tests in this module are the source of truth.

## Dialect feature matrix

| Feature | Standard | Implemented | Status |
|---------|:--------:|:-----------:|--------|
| ON DUPLICATE KEY UPDATE | ✓ | ✓ | upsert on key conflict |
| REPLACE INTO | ✓ | ✓ | delete-then-insert upsert |
| SHOW TABLES / SHOW DATABASES | ✓ | ✓ | catalog listing |
| DESCRIBE / DESC | ✓ | ✓ | table introspection |
| IF / IFNULL / LOCATE | ✓ | ✓ | function set |
| DATE_FORMAT / LPAD / RPAD | ✓ | ✓ | function set |

## Implementation limitations

- Feature-simulated in-memory, not wire-level against a MySQL server.
- Dialect syntax detection is keyword-based.
