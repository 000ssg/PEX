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

## Floor history

| date | module | old → new | reason |
|------|--------|-----------|--------|
| 2026-12-30 | (all) | — → baseline | initial baseline; 80 % default, below-80 % modules ratcheted to next lower 5 % step; aggregate 75 % (D-7) |

## Pin tests

Timing-flipping branches discovered by measurement; each pin test exercises
BOTH arms of the branch deterministically.

| branch | module | pin test | commit |
|--------|--------|----------|--------|
| (none yet) | | | |
