# pex-converter — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

AST-to-source conversion: converts a PEX AST into runnable source in 7
languages, plus a JIT compiler and the converter SPI for adding languages.

## Package Structure

- `ssg.pex.converter` — converter entry points
- `ssg.pex.converter.lang` — one converter per target language (7 languages)
- `ssg.pex.converter.mapping` — AST node → source construct mappings
- `ssg.pex.converter.spi` — ConverterProvider SPI
- `ssg.pex.converter.jit` — JitCompiler (in-memory compiled execution)

## Module Invariants

- New target language = new `lang` class + mapping + SPI registration —
  never a branch on language in shared code.
- Conversion is deterministic: same AST → same source (stable formatting),
  so converter output is regression-testable with golden strings.
- The JIT path is best-effort: a language without JIT support returns a
  typed `Failure`, it does not throw.

## Testing

- Golden-string tests per language (round-trip: source → AST → source).
- JIT tests run the compiled output in-process and assert the result.
