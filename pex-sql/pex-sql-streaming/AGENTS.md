# pex-sql-streaming — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Streaming SQL: CREATE STREAM, tumbling/hopping/sliding/session windows,
watermarks, and the `StreamSimulator` that drives them.

## Package Structure

- `ssg.pex.sql.streaming.ast` — stream DDL/DDL-clause nodes
- `ssg.pex.sql.streaming.engine` — window engines (tumbling/hopping/sliding/session), watermark logic, StreamSimulator

## Module Invariants

- Window assignment is a pure function of (event time, window params) —
  the same event must land in the same windows under any replay.
- Watermark advancement is monotonic; a late event after the watermark is
  dropped (documented behavior), never re-queued.
- `StreamSimulator` is the test/telemetry driver — production code paths
  must not depend on simulator internals.
- **Timing branches** (window expiry, watermark lag) are covered by pin
  tests with an explicit clock seam — see [doc/AGENTS_test_patterns.md](../../doc/AGENTS_test_patterns.md) §2. A wall-clock `Thread.sleep` must never be the thing that crosses a window boundary in a test.

## Testing

- Per-window-type boundary tests (event exactly on the edge, gap events,
  out-of-order arrival), watermark lag tests with injected clock,
  simulator replay determinism tests.
