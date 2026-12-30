# pex-tools — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Developer tooling: railroad-diagram grammar visualizer (BNF + native
ANTLR4), BNF↔ANTLR converter, grammar documentation generator.

## Package Structure

- `ssg.pex.tools.visualizer` — GrammarVisualizerApp, RailroadDiagramRenderer, SvgExporter
- `ssg.pex.tools.converter` — BnfToAntlrConverter (+ `antlr` sub-package)
- `ssg.pex.tools.docgen` — grammar documentation generation

## Module Invariants

- The visualizer/renderer is a pure function of the `Grammar` model —
  rendering must not mutate the grammar; SVG output is deterministic
  (golden-testable).
- BNF↔ANTLR conversion is lossless for the supported subset; unsupported
  constructs surface as a typed `Failure`, never as silently-dropped rules.
- Generated HTML docs land in `doc/grammar/` — regeneration is a build
  step, manual edits to generated files are not permitted.

## Testing

- Converter round-trip tests (BNF → ANTLR → BNF for the supported subset),
  SVG export golden tests, docgen output structure tests.
