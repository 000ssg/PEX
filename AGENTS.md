# PEX Development Guide

This document describes the development practices, patterns, and conventions used in the PEX (Parse and Execute) project.

## Quick Reference — Sub-Documentation

| Topic | Document | When to Load |
|-------|----------|-------------|
| Test patterns & anti-patterns | [doc/AGENTS_test_patterns.md](doc/AGENTS_test_patterns.md) | Writing/fixing tests, CI failures |
| Documentation principles | [doc/DOCUMENTATION_PRINCIPLES.md](doc/DOCUMENTATION_PRINCIPLES.md) | New module, docs review — the reusable tiering/ownership/formatting/verification rule set this guide's scoping sections instantiate |
| Release procedure | [doc/RELEASE_PROCEDURE.md](doc/RELEASE_PROCEDURE.md) | Cut a release / hotfix |
| Module-specific notes | `<module>/AGENTS.md` (symlinked as `<module>/CLAUDE.md`) | Before touching that module — every leaf module has one; they carry only module-specific strategic/tactical details (key interfaces, package breakdown, conventions, invariants) and reference this file for everything else. Volatile per-commit info (test counts, CI-run narratives) never goes there — the test count lives in the module `README.md` badge, run history in `doc/REQUIREMENTS.md` (see Documentation Scoping) |

---

## Project Overview

**PEX** is a parse-and-execute engine for Java built on JDK 25: BNF grammar
parsing, an AST execution engine with scoping and a `Result` monad, an
arithmetic/SQL/NoSQL function surface, AST-to-source converters (7 languages,
JIT), a SQL engine (parser, in-memory DBMS, OLAP, streaming, dialects) and a
NoSQL engine (document store, query/update/aggregation, MongoDB + CQL dialects).

- **Modules**: 21 leaves + 2 parent aggregators (`pex-sql`, `pex-nosql`) + `pex-demos`
- **JDK**: 25

---

## Development Practices

### 1. Requirements Documentation

All requirements, design decisions, and their evolution MUST be tracked in the
requirements documents (append-only, commit-based).

**Ownership rule**:
- A change to a submodule MUST update THAT submodule's `doc/REQUIREMENTS.md`. A commit touching several submodules adds an entry to EACH affected submodule's `doc/REQUIREMENTS.md`, scoped to that module's own changes (the `pex-sql`/`pex-nosql` parent aggregators have no `doc/` — the affected leaf modules are the owners).
- The top `doc/REQUIREMENTS.md` entry for a commit keeps only the summary plus REFERENCES to the submodule entries (module path + one line each) — and carries detailed information only when the change is GLOBAL (build system, CI pipeline, cross-module behavior, new modules).
- Current-state docs (README / ARCHITECTURE / COMPLIANCE / USAGE) describe the CURRENT state only — no dates, no "as of", no branch references, no "moved from X", no run-by-run narrative. History lives in git history and in the REQUIREMENTS.md documents.

### 2. Architecture Documentation

`doc/ARCHITECTURE.md` documents the **current** set of architectural decisions. Updated in place on every commit with architectural changes.

### 3. Git Commit Practices

- Stage changes: `git add <files>`
- Commit with detailed message using heredoc
- Always include `Co-Authored-By: AI assistant`
- **Update doc/REQUIREMENTS.md** with commit documentation
- **Update doc/ARCHITECTURE.md** if architectural changes were made
- **Update README.md**: reflect API changes, new features, version badges
- **NEVER run `git push` automatically** — inform the user and wait
- **NEVER change git remote, user.name, or user.email** — EVER. The only exception is temporarily switching to HTTPS for read access, then immediately restoring the original.

### 4. Documentation Rules

- **README.md, ARCHITECTURE.md, COMPLIANCE.md** describe **current state only** — no historical/versioning references
- Use Mermaid diagrams, not ASCII art
- Every README must link to its own Architecture/Requirements/Compliance docs

---

## Coding Conventions

- **JDK 25 features**: virtual threads, scoped values, structured concurrency, sealed interfaces, record patterns, pattern matching for switch
- **Dual API**: sync + async (CompletableFuture) where the API surface is asynchronous
- **Result monad**: engine APIs return `Result` — do not hide issues, throw errors
- **Plugin SPI**: capability registration goes through the plugin SPI (`PluginContext`), not ad-hoc statics
- **Resource management**: implement AutoCloseable, proper cleanup

---

## Testing

### General Rules
- Use ONLY PEX components in unit tests (in-memory databases, self-contained grammars)
- Use `CountDownLatch` for synchronization, not `Thread.sleep`
- Verify callbacks with latches, not timeouts
- Timing branches (thresholds, backoffs, staleness windows) are pinned with an EXPLICIT clock seam (package-private `LongSupplier`/timestamp injection), never with `Thread.sleep` stimuli: a sleep is only a LOWER bound on elapsed time and under CI load flips the branch on one platform only
- Wait budgets must outlast the load regime the worker actually runs in — a budget shorter than the regime fails under load instead of detecting a hang
- Coverage measurement swings with E2E timing where tests cross TIMEOUT branches; the fix is DETERMINISTIC PIN TESTS that exercise BOTH arms of the flipping branch (expired-deadline injection, closed/stalled peers), never lowering floors or widening budgets

> **Full test patterns**: See [doc/AGENTS_test_patterns.md](doc/AGENTS_test_patterns.md)

### CI Behavior
- **Build once, test per platform**: the `build` job (ubuntu) is the ONLY
  Maven Central client for the run — ONE dependency download + ONE full
  compile per pipeline run, priming the shared OS-agnostic warm cache
  (`modules-2`, `build-cache-1`, wrapper). It also resolves the two
  configurations `classes`/`testClasses` do not touch: the JaCoCo agent
  jar (`primeJacocoAgent` — registered only with `-PenableCoverage=true`)
  and every module's test runtime classpath (`resolveTestRuntime`). The
  per-platform test jobs are TEST ONLY — compile outputs restore
  FROM-CACHE from the build job, and Test tasks never enter the build
  cache (`outputs.cacheIf { false }` in `build.gradle.kts`), so every job
  runs the suite live (no `clean`/`--rerun-tasks`)
- `run-macos` label on PR enables the macOS test run (disabled by default; ubuntu is the always-on platform)
- `run-windows` label on PR enables the Windows test run (disabled by default)
- Coverage gate is **disabled by default on PRs** — runs automatically on push to `master`/`productize`, or on PR with `run-coverage` label
- Checkout line endings are pinned LF by `.gitattributes` — a CRLF checkout
  changes the warm-cache key (hashFiles) AND every build-cache input hash,
  defeating the whole warm cache on Windows
- Node.js 24 forced via `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24: true`

---

## Build System Consistency

**CRITICAL**: Two independent build systems (Maven and Gradle) with different module resolution strategies.

### Key Differences
1. **Maven root POM declares all modules** and centralizes every inter-module dep's version in one `dependencyManagement` block (child POMs declare pex deps version-less). Adding a new inter-module dependency requires a matching `dependencyManagement` entry — a version-less dep with no entry makes the entire reactor fail to load.
2. **Gradle uses settings.gradle.kts** — fully declares all modules; inter-module deps are `project(...)` references (no version-management file to update)
3. **Dependency groupId is `ssg`** — never `ssg.pex`
4. Every module present in one reactor MUST be present in the other (demo/benchmark modules included, excluded from install)

### Pre-Approved Build Commands
```bash
mvn install -DskipTests
./gradlew test
```

### Verification Checklist
- [ ] `mvn compile -DskipTests` succeeds
- [ ] `./gradlew test` succeeds
- [ ] No module references a non-`ssg` groupId for inter-module deps
- [ ] All modules with tests declare JUnit + SLF4J test dependencies
- [ ] Both reactors list the same module set

---

## Coverage Policy

- JaCoCo attaches ONLY with `-PenableCoverage=true` (Gradle) / `-Pjacoco-coverage` (Maven) — normal builds pay zero instrumentation cost.
- The Coverage Gate is a REAL gate: per-module LINE floor (80 % default, ratcheted baseline floors in root `build.gradle.kts` `coverageFloors`), aggregate floor 80 %. `pex-demos` is out of scope; missing exec data hard-fails the gate.
- Floors are ratchets calibrated to the CI measurement with a variance margin. Raise a module's floor in `build.gradle.kts` `coverageFloors` once its coverage climbs. A zero-headroom floor plus E2E timing variance flips the gate — the fix is pin tests (see Testing), never lowering the floor.
- The ledger lives in `doc/plans/coverage/WIP_COVERAGE.md`; per-module coverage policy entries go to each module's `doc/REQUIREMENTS.md`.

---

## Standard Module Structure

```
module/
  README.md                 — Overview, features, quick-start, dependency badges (Tests shield = home of the test count)
  AGENTS.md                 — Module-specific conventions (references root AGENTS.md)
  CLAUDE.md                 — Symlink: CLAUDE.md -> AGENTS.md
  pom.xml                   — Maven POM
  build.gradle.kts          — Gradle build
  doc/
    ARCHITECTURE.md         — Module purpose, Mermaid diagrams, design decisions
    COMPLIANCE.md           — Spec compliance matrix (where the module implements a spec)
    REQUIREMENTS.md         — Historical requirements tracking (append-only)
  src/main/java/
  src/test/java/
```

Every leaf module MUST have all files. New modules without these are **non-compliant** — the complete rule set (tiers, ownership, formatting, new-module checklist, verification discipline) is [doc/DOCUMENTATION_PRINCIPLES.md](doc/DOCUMENTATION_PRINCIPLES.md).

### Documentation Scoping (what each doc may hold)

- **AGENTS.md / CLAUDE.md** — strategic + important tactical only: module purpose, key interfaces, package breakdown, module-specific conventions/invariants, test *patterns*, 1–2 line tactical implications of recent fixes (with a pointer to ARCHITECTURE.md). **Never**: test counts (total or per-suite), CI run IDs / per-run narratives, dates, "as of", branch references, iteration stories.
- **README.md** — current overall info that MAY depend on commit: overview, features, quick-start, badges. The `Tests` shield is the home of the test count — update it when the count changes.
- **doc/ARCHITECTURE.md** — design decisions + distilled rationale (mechanism + invariant). No run-by-run narrative, no dates.
- **doc/REQUIREMENTS.md** — append-only history: per-commit entries, CI run numbers, iteration sequences, the "why it took N iterations" record.

### Documentation Format Rules
- **README.md**: Must include shields (Java, Maven, License, Tests, Version). Mermaid or text diagrams only — no ASCII art.
- **doc/ARCHITECTURE.md**: Mermaid diagrams (graph TD, LR, sequenceDiagram) — no ASCII art
- **doc/COMPLIANCE.md**: spec sections → status → test ref
- **doc/REQUIREMENTS.md**: Commit-based entries (append-only, historical)
- **AGENTS.md**: References root AGENTS.md with a relative link; carries no volatile per-commit info (see Documentation Scoping)

---

## Testing Guidelines for CI Reliability

### Anti-Patterns to Avoid

1. **Fixed Thread.sleep() Without Latch Verification** — Never use `Thread.sleep(N)` as the primary mechanism to wait for async operations. Always use `CountDownLatch` with generous timeouts + latch verification AFTER the operation.
2. **Insufficient Polling Timeouts** — Never use fixed timeouts < 5 seconds for operations involving executor scheduling on CI runners. Minimum 5 seconds for simple operations, 10 seconds for server-side processing. Poll every 50 ms.
3. **Warmup Requests for Subscription Readiness** — Never use extra "warmup" requests before real test operations. Use a dedicated readiness signal (callback/health check).

### Pre-Approved Build Commands

**Maven:** `mvn clean install`
**Gradle (full test suite):** `./gradlew test`

### Structural Rules

1. **Never remove parent references** from child modules.
2. **Root POM groupId is ssg**.
3. **Modules without JUnit/SLF4J test dependencies will fail Maven compile**.

### Final Verification Protocol

**Before any PR, run BOTH build systems:**

1. **Maven:** `mvn clean test`
2. **Gradle:** `./gradlew clean test`

(`clean` gives the fresh state; Test tasks never restore from the build
cache, so the suite runs live without `--rerun-tasks`.)

**NEVER report "verified" without explicitly running BOTH Maven and Gradle clean test commands.**
