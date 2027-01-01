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

## Re-measurement (Phase 4 test work, 2027-01-01)

pex-arithmetics was the flagged "biggest gap — Phase 4 test work target"
(44.98 %). 39 in-module tests added in four new classes:
`ArithmeticsPluginTest` (3; plugin metadata, `initialize()` handler/function/
grammar registration, provider caching), `ArithmeticHandlerProviderTest`
(17; every dispatch branch through a real `ExecutionEngine` with the
plugin service-loaded — arithmetic/comparison/logical/bitwise/unary
operators, both short-circuit arms, operand-kind dispatch incl.
Integer/Long/Float vs Double, TYPE_ERROR/UNSUPPORTED_OP arms, plus the
handlers' static compute edge arms), `ArithmeticHandlerDirectTest`
(11; the `handle(node, ctx)` arms the dispatcher does not route to — the
int/float handlers are called through their static compute methods — using
a real `ExecutionContext` wired to the engine, incl. the `int()`/`float()`
conversion functions to produce Integer/Float operands, the defensive
HANDLER_ERROR arms through the registered dispatcher, math-function error
arms via direct `NativeFunction` invocation, `NumericPromotion` error arms,
the `RadixLiteralNode` default-radix arm), and `ArithmeticTypeCoercionTest`
(8; full branch matrix of the four coercion methods incl. failure arms).
Measured 44.98 % → 93.16 %; floor ratcheted 40 → 90 (next lower 5 % step).
The 11 remaining missed lines are unreachable defensive arms: the
`promotePair` IAE catch in `coerceForBinaryOp` (both operands are forced
numeric before promotion), the `ordinal()` default (guarded by `promote()`'s
up-front numeric check), the EQ/NEQ switch arms in `compareNumeric`
(EQ/NEQ early-return above the switch), the `coerceToBoolean` failure arms
(nothing the engine evaluates is a coercing failure), and the
dispatcher/provider instanceof guards (called only after the same check
upstream).

## CI measurement parity (pex-tools, 2027-01-01)

pex-tools' baseline (85.54 %, floor 80 default) was measured on a
display-equipped runner, but the ubuntu CI jobs ran HEADLESS: the module
build file excludes `**/visualizer/**` tests when `CI=true` &&
`GraphicsEnvironment.isHeadless()` — the 41 visualizer tests construct
real JFrames and fail with `HeadlessException` without a display. The
silently truncated suite covers only ~31 % of the module (the visualizer
package is 61 % of its lines), so the CI gate failed (run 143392711372:
`:pex-tools 31.2 % < floor 80 %`, aggregate `70.6 % < 75 %`) while the
same suite passes at 85.54 % with a display. Fix: the ubuntu `test` +
`coverage-gate` jobs start Xvfb (display :99, exported via GITHUB_ENV)
so CI measures the full suite — the baseline and the floor now describe
the same test set; the exclude remains the fallback for display-less
environments. Nothing re-measured: with a display the suite is
221 / 0 / 0 at 85.54 % LINE (identical to the baseline).

## Floor history

| date | module | old → new | reason |
|------|--------|-----------|--------|
| 2026-12-30 | (all) | — → baseline | initial baseline; 80 % default, below-80 % modules ratcheted to next lower 5 % step; aggregate 75 % (D-7) |
| 2026-12-31 | pex-sql-dialects | 75 → 80 (default) | split re-baseline: shared module now 80.00 % |
| 2026-12-31 | pex-nosql-dialects | 70 → 80 (default) | split re-baseline: shared module now 85.00 % |
| 2026-12-31 | pex-sql-dialect-oracle (new) | — → 65 | split baseline 67.89 % (compliance tests moved to the integration-tests module) |
| 2026-12-31 | pex-sql-dialect-mssql (new) | — → 65 | split baseline 66.08 % (same) |
| 2026-12-31 | pex-nosql-dialect-mongodb (new) | — → 60 | split baseline 60.87 % (same) |
| 2027-01-01 | pex-arithmetics | 40 → 90 | Phase 4 test work: 44.98 % → 93.16 % (39 in-module tests; see re-measurement section) |
| 2027-01-01 | (aggregate) | 75 → 80 | D-7: Phase 4 lifted module coverage — aggregate 82.2 % over 17 in-scope modules |

## Pin tests

Timing-flipping branches discovered by measurement; each pin test exercises
BOTH arms of the branch deterministically.

| branch | module | pin test | commit |
|--------|--------|----------|--------|
| TTL expiry (`clock() > expiry`, lazy read-time check in `InMemoryCollection`) | pex-nosql-core | clock seam `setTtlClockForTesting`; 6 tests pin both arms: `InMemoryCollectionTest.ttlExpiresDocument`/`ttlNotExpired` (1ms past / 1ms before the deadline), `CassandraFeatureTest.insertWithTtl`, `NoSqlFeatureComplianceTest` × 4 (`documentWithTtlIsReturnedBeforeExpiry`, `documentExpiredByTtlIsNotReturned`, `nonExpiredDocumentsAreNotAffected`, `cassandraTtlViaInsertUsing`) — no `Thread.sleep` remains in the suite | Phase 4 commit |
