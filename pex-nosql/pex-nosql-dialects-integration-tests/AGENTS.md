# pex-nosql-dialects-integration-tests — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Cross-dialect integration module: depends on the NoSQL core, the shared
dialect router, and both vendor dialect modules; runs the compliance
matrix across MONGODB and CASSANDRA.

## Package Structure

- No `src/main` — the module ships an empty jar by design
- `src/test/java` — the cross-dialect integration tests (the module's reason to exist)

## Module Invariants

- A failing test here is a CONTRACT violation between the shared router /
  registry and a dialect module — the fix goes to the module that broke the
  contract, not a test relaxation.
- The compliance matrix in [doc/COMPLIANCE.md](doc/COMPLIANCE.md) must be
  updated in the same commit as the test that proves or unproves a cell.
- This module has no main code at all — do not add logic here.

## Testing

The whole module is tests. Counts live in the README `Tests` badge only.
