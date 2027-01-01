# PEX Test Patterns

The "test *patterns*" tier of the documentation model — how PEX tests are
written so they stay green under CI load and so coverage stays stable.
Root guide: [AGENTS.md](../AGENTS.md) (Testing section).

## 1. Synchronization

- `CountDownLatch` / `CompletableFuture` for all async verification —
  **never** `Thread.sleep(N)` as the primary wait.
- Verify the latch actually fired (assert `await` returned true) — a timed-out
  latch that is not asserted reads as a pass.
- Poll loops: 50 ms interval; budget 5 s (simple ops) / 10 s (server-side
  processing); assert the condition, not the elapsed time.

## 2. Timing branches — clock seam, not sleep

Timing branches (thresholds, backoffs, staleness windows, window expiry in
streaming SQL, session staleness) are pinned with an EXPLICIT clock seam:
a package-private `LongSupplier` / timestamp injection the test controls.

Why: a `Thread.sleep` is only a LOWER bound on elapsed time. Under CI load the
overshoot (50 ms+) inflates whatever the sleep "samples" and can push a
threshold past a fixed budget, flipping the branch on one platform only.

Pattern:

```java
// production: package-private seam
static volatile LongSupplier clock = System::currentTimeMillis;

// test:
FakeClock clock = new FakeClock(0);
PexX.setClock(clock);
clock.advance(THRESHOLD + 1);   // deterministically cross the boundary
```

## 3. Wait budgets ride the load regime

A test's wait budgets must outlast the regime its worker actually runs in,
never a presumed "load-free micro-suite". Under `--parallel` full-reactor load
the whole machine can stall for seconds; a budget shorter than the regime
fails under load instead of detecting a hang.

- Default latch budget for engine/DB operations: **10 s** (CI-safe).
- A client-side detector must OUTLAST the server's legitimate per-exchange
  worst case (the client-outlasts-server rule).
- Fast-fail negative budgets (closed connections, syntax errors) assert the
  fail-fast contract and stay at their fast values (< 1 s).

## 4. Pin tests for coverage stability

Real-time E2E paths with wall-clock deadlines cross the TIMEOUT branch instead
of the SUCCESS branch under CI load — the covered-line set shifts between runs
and flips the Coverage Gate on byte-identical code.

Diagnosis when the gate flips with unchanged code: the module moved a few %
against the previous run = variance, not a regression. Fix:

1. add a DETERMINISTIC PIN TEST that exercises BOTH arms of the flipping branch
   (expired-deadline injection, closed/stalled peers, guaranteed-elapse
   budgets) — into the EXISTING test class where possible (a new class is
   justified only where the branch has zero coverage);
2. **do NOT** lower the floor (ratchet) and **do NOT** widen budgets.

## 5. Test scope

- Unit tests use ONLY PEX components: in-memory `InMemoryDatabase`,
  self-contained grammars from `grammar/`, no external services.
- Cross-module integration lives in `pex-integration-tests` (the in-project interop role).
- Demo code (`pex-demos`, `**/demo/**`) is OUT of the coverage scope.
- Every module with tests declares JUnit + SLF4J test dependencies (Maven
  compile fails otherwise — structural rule).
