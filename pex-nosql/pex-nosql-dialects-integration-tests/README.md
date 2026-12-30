# pex-nosql-dialects-integration-tests

Cross-dialect integration test suite for the PEX NoSQL dialect modules.
Test-only module: no main code, empty jar by design, excluded from the
publish lifecycle. Drives the cross-dialect feature compliance matrix
across the default core document dialect, MongoDB, and Cassandra — the
NoSQL-side counterpart of the top-level `pex-integration-tests` module.

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.2.0-SNAPSHOT](https://img.shields.io/badge/version-0.2.0-SNAPSHOT-orange)
![Tests 109](https://img.shields.io/badge/tests-109-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-nosql-core`
- `pex-nosql-dialects`
- `pex-nosql-dialect-mongodb`
- `pex-nosql-dialect-cassandra`

## Features

- `NoSqlFeatureComplianceTest` — the cross-dialect feature matrix
  (MONGODB × CASSANDRA), home of [doc/COMPLIANCE.md](doc/COMPLIANCE.md)

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.nosql` | `NoSqlFeatureComplianceTest` (test sources only) |

## Test Coverage

109 tests — the whole module is the test suite. Counts live in the README
`Tests` shield only.

## Documentation

- [Compliance matrix](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
