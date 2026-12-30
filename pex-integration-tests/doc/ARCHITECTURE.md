# pex-integration-tests — Architecture

> Part of the PEX multi-module project. See [project architecture](../../doc/ARCHITECTURE.md) for project-wide context.

---

## Purpose

Cross-module integration tests: end-to-end suites spanning pex-base,
pex-arithmetics, pex-converter, and all pex-sql / pex-nosql sub-modules.
The module carries **no main code** — its jar is empty by design; the
full-API usage demonstration (`ssg.pex.Pex`) lives in `pex-demos`.

It depends on every capability module, which makes it the natural home for
cross-module contract tests and keeps the dependency graph a strict DAG
(no capability module may depend on pex-integration-tests).

---

## Integration Test Classes

| Test Class | Count | What It Tests |
|------------|-------|---------------|
| CrossModulePluginLoadingTest | 8 | ServiceLoader discovers all 6 plugins; load-order sorting |
| EndToEndArithmeticsTest | 12 | BNF grammar → parse → execute arithmetic expressions |
| EndToEndSqlTest | 13 | SQL CREATE/INSERT/SELECT via InMemoryDatabase |
| EndToEndConverterTest | 10 | AST → target language source, all 7 languages |
| JitRoundTripTest | 5 | AST → Java source → compile → load → execute → verify result |
| FullPipelineTest | 5 | BNF parse → AST → execute → convert → JIT |
| ComplexIntegrationTest | 31 | cross-module interactions, stress edge cases, full pipeline |
| RealWorldIntegrationTest | 16 | SQL streaming, OLAP, dialect cross-module, converter+SQL |
| SqlSubModulesIntegrationTest | 22 | OlapDatabase, streaming, dialect integration |
| **Total** | **118** | |

---

## Key Decision: No Main Code

`pex-integration-tests` intentionally contains no reusable library code. Any functionality
that needs to be shared across modules belongs in `pex-base` (core) or the
appropriate domain module. Runnable usage demonstrations belong in
`pex-demos` — that placement keeps demo code out of published module jars
and out of the coverage scope.

Because the module has no main code, it is a 0/0 line-coverage measurement:
the coverage gate skips it (see root `build.gradle.kts`).
