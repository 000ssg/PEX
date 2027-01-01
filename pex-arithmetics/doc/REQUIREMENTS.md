# pex-arithmetics — Requirements & Change History

Append-only, commit-based history. Newest entry at the BOTTOM. Current state
lives in [README.md](../README.md) and [doc/ARCHITECTURE.md](ARCHITECTURE.md)
(+ [doc/COMPLIANCE.md](COMPLIANCE.md) where present) — this file holds
history only (run IDs, dates, iteration records).

---

## Commit: unify_0_2_0 — discipline unification (2026-12-30)

### Change
- Added module `AGENTS.md` + `CLAUDE.md` symlink; `CODE_OVERVIEW.md` renamed to `doc/ARCHITECTURE.md`.
- Seeded this file as the module's append-only history (root project docs
  consolidated into `doc/`; documentation principles cloned from lego-flow).

### References
- root `doc/REQUIREMENTS.md` — global entry for the same commit
- `doc/plans/unify_0_2_0-WIP.md` — effort decisions log

## Coverage policy (unify_0_2_0 Phase 3/4)

- Per-module LINE coverage floor: root `build.gradle.kts` `coverageFloors` — this module: **40 %** (ratcheted baseline — baseline 44.98 %).
- Measured opt-in: `./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate`.
- Ledger: root `doc/plans/coverage/WIP_COVERAGE.md`.

## Commit: Phase 4 test work — plugin/dispatch/coercion suite (2027-01-01)

### Changes
- 39 in-module tests added (288 → 327; README Tests badge) — the flagged
  "biggest gap — Phase 4 test work target":
  - `ArithmeticsPluginTest` (3): plugin metadata, `initialize()`
    registration (node handlers + functions + grammar), provider caching.
  - `ArithmeticHandlerProviderTest` (17): every dispatch branch through a
    real `ExecutionEngine` (plugin service-loaded) — all arithmetic/
    comparison/logical/bitwise/unary operators, both short-circuit arms,
    Integer vs Long vs Double operand dispatch, TYPE_ERROR/UNSUPPORTED_OP
    arms, handler static-compute edge arms (overflow promotion, IEEE
    Infinity, division by zero).
  - `ArithmeticHandlerDirectTest` (11): the `handle(node, ctx)` arms the
    dispatcher does not route to (int/float handlers are called through
    their static compute methods) using a real `ExecutionContext` wired to
    the engine — Integer/Float operands via the `int()`/`float()`
    conversion functions, defensive HANDLER_ERROR arms through the
    registered dispatcher, math-function error arms via direct
    `NativeFunction` invocation (the engine validates arity first),
    `NumericPromotion` error arms, `RadixLiteralNode` default-radix arm.
  - `ArithmeticTypeCoercionTest` (8): full branch matrix of the four
    coercion methods incl. failure arms.
- Coverage: 44.98 % → 93.16 % LINE; floor ratcheted 40 % → 90 % in root
  `build.gradle.kts` `coverageFloors`. The 11 remaining missed lines are
  unreachable defensive arms (documented in the ledger's re-measurement
  section).
- `BooleanHandlerTest` (pre-existing) tests `ArithmeticTypeCoercion`, not
  the handler — the handler's `handle()` arms are covered by
  `ArithmeticHandlerDirectTest` now.
