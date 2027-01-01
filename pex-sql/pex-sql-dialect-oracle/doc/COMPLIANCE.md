# pex-sql-dialect-oracle — Spec Compliance

Four-layer compliance view per [doc/DOCUMENTATION_PRINCIPLES.md](../../../doc/DOCUMENTATION_PRINCIPLES.md):
**standard** (what the dialect claims to implement) → **grammar** (the EBNF
artifact in this module) → **implementation** (what the code does) →
**limitations** (known gaps). The cross-dialect feature matrix lives in
[pex-sql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-sql-dialects-integration-tests/doc/COMPLIANCE.md)
(tested by `SqlFeatureComplianceTest`); the test count for this module
lives in the README `Tests` shield.

## Standard targeted

Oracle Database (current stable release) — Oracle Database SQL Language Reference (https://docs.oracle.com/en/database/oracle/oracle-database/). The base SQL surface is the standard engine of pex-sql-core
(see its [doc/COMPLIANCE.md](../pex-sql-core/doc/COMPLIANCE.md)).

## Grammar artifact

[oracle.ebnf](../../src/main/resources/grammar/oracle.ebnf) — the EBNF for this dialect's
extensions. It is a documentation artifact (the parser is hand-written);
where the two disagree, the tests in this module are the source of truth.

## Dialect feature matrix

| Feature | Standard | Implemented | Status |
|---------|:--------:|:-----------:|--------|
| CONNECT BY / START WITH | ✓ | ✓ | hierarchical query over core joins |
| ROWNUM pseudo-column | ✓ | ✓ | row-position numbering |
| SELECT ... FROM DUAL | ✓ | ✓ | single-row no-table select |
| Sequences (NEXTVAL / CURRVAL) | ✓ | ✓ | in-memory sequence objects |
| GLOBAL TEMPORARY TABLE | ✓ | ✓ | session-scoped table semantics |
| NVL / NVL2 / DECODE | ✓ | ✓ | function set |
| TO_CHAR / TO_NUMBER / SYSDATE | ✓ | ✓ | function set |
| MONTHS_BETWEEN / ADD_MONTHS / TRUNC | ✓ | ✓ | date function set |
| REGEXP_LIKE / REGEXP_SUBSTR | ✓ | ✓ | regular expression functions |
| MERGE INTO | ✓ | ✓ | via pex-sql-olap |

## Implementation limitations

- Feature-simulated in-memory, not wire-level against an Oracle DBMS.
- `applyOracleFunctions()` re-executes `SELECT *` after the main query — O(N) extra evaluation (see doc/ARCHITECTURE.md).
- Dialect syntax detection is keyword-based; keywords inside string literals or comments are not excluded.
- PL/SQL blocks are parsed structurally, not executed as stored programs.
