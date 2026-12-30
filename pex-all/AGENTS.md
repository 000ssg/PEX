# pex-all — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Cross-module integration module: depends on every PEX capability module and
runs the integration test suite across combinations (arithmetic in SQL,
converter over SQL ASTs, NoSQL through the plugin registry, …). This is
PEX's in-project interop role — there is no external reference
implementation, so `pex-all` is where module-to-module contracts are
verified.

## Package Structure

- `ssg.pex` — integration entry (`Pex` facade)
- `src/test/java` — the cross-module integration tests (the module's reason
  to exist)

## Module Invariants

- Integration tests must be latch/condition-based and deterministic —
  this suite runs under the full-reactor CI load regime (see
  [doc/AGENTS_test_patterns.md](../doc/AGENTS_test_patterns.md) §3).
- A failing `pex-all` test is a CONTRACT violation between two modules —
  the fix goes to the module that broke the contract, not a test relaxation.
- This module has no production code of its own beyond the facade — do not
  add logic here that belongs in a capability module.

## Testing

- The whole module is tests. Counts live in the README `Tests` badge only.
