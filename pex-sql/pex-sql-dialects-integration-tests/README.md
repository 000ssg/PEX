# pex-sql-dialects-integration-tests

Cross-dialect integration test suite for the PEX SQL dialect modules.
Test-only module: no main code, empty jar by design, excluded from the
publish lifecycle. Drives the cross-dialect feature compliance matrix
across ANSI, Oracle, MSSQL, MySQL, PostgreSQL, and the four special
engines — the SQL-side counterpart of the top-level
`pex-integration-tests` module.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.3.0-SNAPSHOT](https://img.shields.io/badge/version-0.3.0-SNAPSHOT-orange)
![Tests 162](https://img.shields.io/badge/tests-162-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-sql-dialects`
- `pex-sql-dialect-oracle`
- `pex-sql-dialect-mssql`
- `pex-sql-dialect-mysql`
- `pex-sql-dialect-postgresql`
- `pex-sql-engines`

## Features

- `SqlFeatureComplianceTest` — the cross-dialect feature matrix
  (CORE × POSTGRESQL × MYSQL × ORACLE × MSSQL), home of
  [doc/COMPLIANCE.md](doc/COMPLIANCE.md)
- `RealWorldDialectTest` — realistic end-to-end queries across dialects

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.sql.dialect` | `SqlFeatureComplianceTest`, `RealWorldDialectTest` (test sources only) |

## Test Coverage

162 tests — the whole module is the test suite. Counts live in the README
`Tests` shield only.

## Documentation

- [Compliance matrix](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
