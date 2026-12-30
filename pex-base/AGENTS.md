# pex-base — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

Dependency-free foundation of PEX — every other module depends on it:
`Result<T>` monad, BNF grammar model + parser + packrat engine, sealed AST
hierarchy, scope tree, execution engine with pluggable handlers, plugin SPI,
telemetry events, `GrammarLoader`.

## Package Structure

- `ssg.pex.result` — `Result`, `Success`, `Failure`, `PexError`, `BatchResult`
- `ssg.pex.bnf` — `model` (Grammar/Rule/RuleExpression), `parser` (BnfParser), `engine` (RecursiveDescentEngine, packrat memoization, left-recursion detection), `loader` (GrammarLoader), `dialect` (DialectRegistry)
- `ssg.pex.ast` — `node` (sealed AstNode, 20+ record types), `visitor` (AstVisitor, AstTransformer), SourceLocation
- `ssg.pex.scope` — ScopeTree/Scope/Variable family, VariableStore, ShadowRecord, ScopeTracer
- `ssg.pex.type` — PexType, TypeDescriptor, TypeCoercion
- `ssg.pex.exec` — ExecutionEngine (Builder + AutoCloseable, timeout guards), HandlerRegistry, FunctionRegistry, `handler` (per-node handlers + BaseHandlerProvider)
- `ssg.pex.spi` — PexPlugin, PluginContext, PluginRegistry, GrammarProvider, HandlerProvider
- `ssg.pex.telemetry` — sealed PexEvent hierarchy, PexTelemetryListener
- `ssg.pex.util` — Preconditions

## Module Invariants

- **Dependency-free**: this module must not depend on any other PEX module —
  it is the root of the dependency graph.
- `PluginRegistry` is a JVM-global singleton; classpath-isolated environments
  (OSGi, module layers) may see unexpected behavior — see
  [doc/ARCHITECTURE.md](doc/ARCHITECTURE.md) (inconsistencies section).
- Engine timeout guards bound every execution; a stalled grammar must time
  out, not hang the executor thread.
- The `Result` monad is the error-propagation contract: handlers return
  `Failure` with a typed `PexError`, they do not throw for expected errors.

## Testing

- Codec/parse round-trips are pure (no transport): BNF text → Grammar →
  parse → AST, with golden expectations.
- Engine tests drive the executor with in-memory grammars from `grammar/`
  plus latch-based timeout verification (see [doc/AGENTS_test_patterns.md](../doc/AGENTS_test_patterns.md)).
