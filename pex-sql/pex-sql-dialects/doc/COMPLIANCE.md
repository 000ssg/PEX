# pex-sql-dialects — Spec Compliance

Current-state matrix for the vendor dialect layer. The full cross-dialect
feature matrix (CORE × POSTGRESQL × MYSQL × ORACLE × MSSQL) is a single home
in the root [doc/COMPLIANCE.md](../../../doc/COMPLIANCE.md) — this page
records the dialect standard each layer targets and the module-specific
features.

**Test ref**: `SqlFeatureComplianceTest` (dialect columns) + per-dialect
unit suites. The test count lives in the README `Tests` shield.

## Dialect → standard

| Dialect | Wrapper | Standard targeted | Module-specific surface |
|---------|---------|-------------------|-------------------------|
| PostgreSQL | `DialectDatabase(POSTGRESQL)` | PostgreSQL (current stable) | RETURNING, ON CONFLICT DO NOTHING/UPDATE, ILIKE, `::` cast |
| MySQL | `DialectDatabase(MYSQL)` | MySQL 8 | ON DUPLICATE KEY UPDATE, REPLACE INTO, SHOW TABLES/DATABASES, DESCRIBE |
| Oracle | `DialectDatabase(ORACLE)` | Oracle Database | NVL, ROWNUM, DUAL, sequences, GTT, MERGE (via pex-sql-olap) |
| MSSQL | `DialectDatabase(MSSQL)` | SQL Server | TOP N, `#temp`, ISNULL, DECLARE/@variables, PRINT |

## Special engines (this module)

| Engine | Status | Test ref |
|--------|--------|----------|
| Columnar | ✓ | engines test suite |
| Time-series | ✓ | engines test suite |
| Full-text | ✓ | engines test suite |
| Spatial | ✓ | engines test suite |

## Known limitations (current state)

- Oracle function application re-executes `SELECT *` after the main query
  (O(N) extra evaluation) — documented in [doc/ARCHITECTURE.md](ARCHITECTURE.md);
  new Oracle functions must not deepen this pattern without a REQUIREMENTS
  entry.
- Coverage is feature-simulated (in-memory), not wire-level against the
  vendor DBMSs.
