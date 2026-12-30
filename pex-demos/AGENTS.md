# pex-demos — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Runnable demos of every PEX capability (simple queries, dialect comparison,
streaming, NoSQL, OLAP, benchmark, tools). Each demo is a `main`-class
scenario; `DemoRunner` executes them and `runAllDemos` (Gradle) is the one
command to exercise the full surface.

## Package Structure

- `ssg.pex.demo` — DemoRunner
- `ssg.pex.demo.{simple,nosql,olap,streaming,benchmark,tools}` — one demo per scenario
- `ssg.pex.Pex` — full-API demonstration (single `main`, all capabilities)

## Module Invariants

- Demos are OUT of the coverage scope (root build excludes `**/demo/**`)
  and excluded from install — they exist to be RUN, not shipped.
- A demo must be self-contained (in-memory data, no external services) and
  exit 0 on success — `runAllDemos` is the smoke gate for a full build.
- Demo code must use only public APIs — if a demo needs a package-private
  hook, that is a missing public API: add it in the capability module.

## Testing

- No unit tests in this module (smoke coverage via `runAllDemos`).
