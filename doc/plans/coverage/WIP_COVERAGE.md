# Coverage Ledger — unify_0_2_0

Append-only record of coverage baselines, floor ratchets, and pin tests.
The live floors are in root `build.gradle.kts` → `coverageFloors`; this
ledger explains WHY each floor is where it is. Per-module coverage policy
entries live in each module's `doc/REQUIREMENTS.md`.

Policy (mirrors lego-flow): per-module LINE floor, 80 % default; modules
measured below 80 % in the baseline get a ratcheted floor at the next lower
5 % step so they have room to climb. Aggregate LINE floor 80 %. `pex-demos`
out of scope (demo apps). Missing exec data hard-fails the gate. A
zero-headroom floor plus E2E timing variance flips the gate — the fix is
pin tests (doc/AGENTS_test_patterns.md §4), never lowering the floor.

## Baseline (unify_0_2_0, JDK 25, JaCoCo 0.8.14)

Measured: `./gradlew test -PenableCoverage=true jacocoTestReport` (fresh run).

| module | line % | floor | note |
|--------|--------|-------|------|
| pex-base | 84.27 | 80 (default) | |
| pex-arithmetics | 44.98 | 40 | biggest gap — Phase 4 test work target |
| pex-converter | 77.22 | 75 | |
| pex-sql-core | 81.94 | 80 (default) | |
| pex-sql-olap | 77.36 | 75 | |
| pex-sql-streaming | 87.28 | 80 (default) | |
| pex-sql-dialects | 78.72 | 75 | |
| pex-nosql-core | 85.92 | 80 (default) | |
| pex-nosql-dialects | 73.32 | 70 | |
| pex-tools | 85.54 | 80 (default) | |
| pex-all | 0/0 | — | no main code after `Pex.java` moved to pex-demos (WIP D-6); gate skips 0/0 |
| pex-demos | — | — | out of scope (demo apps) |
| **aggregate** | **79.97** | **75** | ratchet to 80 when module floors climb (WIP D-7) |

## Split re-baseline (Phase 4B, 2026-12-31)

The dialect split changed the module set. Per-module JaCoCo reports only
count tests executed INSIDE the module — the cross-dialect compliance suites
now run in the `*-dialects-integration-tests` modules, so the dialect
modules' numbers drop relative to the monolith baseline (the compliance
tests no longer cover their code in-place). Re-measured with the same
command (JDK 25, JaCoCo 0.8.14):

| module | line % | floor | note |
|--------|--------|-------|------|
| pex-base | 84.27 | 80 (default) | unchanged |
| pex-arithmetics | 44.98 | 40 | unchanged |
| pex-converter | 77.22 | 75 | unchanged |
| pex-sql-core | 81.94 | 80 (default) | unchanged |
| pex-sql-olap | 77.36 | 75 | unchanged |
| pex-sql-streaming | 87.28 | 80 (default) | unchanged |
| pex-sql-dialects | 80.00 | 80 (default) | shared SPI/router/ANSI only; NEW: SqlDialectRegistryTest + DialectDatabaseTest |
| pex-sql-dialect-oracle | 67.89 | 65 | split baseline |
| pex-sql-dialect-mssql | 66.08 | 65 | split baseline |
| pex-sql-dialect-mysql | 89.09 | 80 (default) | split |
| pex-sql-dialect-postgresql | 80.22 | 80 (default) | split |
| pex-sql-engines | 84.59 | 80 (default) | split |
| pex-sql-dialects-integration-tests | 0/0 | — | test-only; gate skips |
| pex-nosql-core | 85.97 | 80 (default) | unchanged (TTL seam tests moved with the dialects) |
| pex-nosql-dialects | 85.00 | 80 (default) | shared SPI/router/CORE default; NEW: NoSqlDialectRegistryTest + NoSqlDialectDatabaseTest |
| pex-nosql-dialect-mongodb | 60.87 | 60 | split baseline |
| pex-nosql-dialect-cassandra | 81.12 | 80 (default) | split |
| pex-nosql-dialects-integration-tests | 0/0 | — | test-only; gate skips |
| pex-tools | 85.54 | 80 (default) | unchanged |
| pex-integration-tests | 0/0 | — | test-only; gate skips |
| pex-demos | — | — | out of scope (demo apps) |
| **aggregate (17 in-scope modules)** | **79.96** | **75** | gate PASS (measured 80.0 % at the gate — rounding); ratchet to 80 when module floors climb (D-7) |

## Floor history

| date | module | old → new | reason |
|------|--------|-----------|--------|
| 2026-12-30 | (all) | — → baseline | initial baseline; 80 % default, below-80 % modules ratcheted to next lower 5 % step; aggregate 75 % (D-7) |
| 2026-12-31 | pex-sql-dialects | 75 → 80 (default) | split re-baseline: shared module now 80.00 % |
| 2026-12-31 | pex-nosql-dialects | 70 → 80 (default) | split re-baseline: shared module now 85.00 % |
| 2026-12-31 | pex-sql-dialect-oracle (new) | — → 65 | split baseline 67.89 % (compliance tests moved to the integration-tests module) |
| 2026-12-31 | pex-sql-dialect-mssql (new) | — → 65 | split baseline 66.08 % (same) |
| 2026-12-31 | pex-nosql-dialect-mongodb (new) | — → 60 | split baseline 60.87 % (same) |

## Pin tests

Timing-flipping branches discovered by measurement; each pin test exercises
BOTH arms of the branch deterministically.

| branch | module | pin test | commit |
|--------|--------|----------|--------|
| TTL expiry (`clock() > expiry`, lazy read-time check in `InMemoryCollection`) | pex-nosql-core | clock seam `setTtlClockForTesting`; 6 tests pin both arms: `InMemoryCollectionTest.ttlExpiresDocument`/`ttlNotExpired` (1ms past / 1ms before the deadline), `CassandraFeatureTest.insertWithTtl`, `NoSqlFeatureComplianceTest` × 4 (`documentWithTtlIsReturnedBeforeExpiry`, `documentExpiredByTtlIsNotReturned`, `nonExpiredDocumentsAreNotAffected`, `cassandraTtlViaInsertUsing`) — no `Thread.sleep` remains in the suite | Phase 4 commit |
