# pex-arithmetics — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Arithmetic/function surface for PEX expressions: numeric handlers,
math/conversion/radix functions, the expression grammar, and the type/AST
extensions the engine needs to evaluate them.

## Package Structure

- `ssg.pex.arithmetics.handler` — numeric/operation node handlers
- `ssg.pex.arithmetics.grammar` — expression grammar rules (BNF)
- `ssg.pex.arithmetics.function` — function implementations (math, conversion, radix)
- `ssg.pex.arithmetics.type` — arithmetic type descriptors
- `ssg.pex.arithmetics.ast` — AST node extensions for the arithmetic surface

## Module Invariants

- Registers through the plugin SPI (`ArithmeticsPlugin`, load order 100) —
  no ad-hoc static registration.
- Functions are pure: same inputs → same `Result`, no hidden state;
  statistics are tracked via the execution engine, not here.
- Numeric coercion goes through `pex-base`'s `TypeCoercion` — do not add
  ad-hoc `double`/`BigDecimal` mixing outside it.

## Testing

- Function-table tests (per function: happy path, boundary values, error
  arms) plus grammar round-trips. All in-memory, no I/O.
