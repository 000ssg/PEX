# pex-demos — Architecture

Part of the PEX multi-module project. See [project architecture](../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

Runnable demos of every PEX capability. Each demo is a `main`-class scenario
built from public APIs only; `DemoRunner` executes them and the Gradle
`runAllDemos` task is the one-command smoke gate for the full surface.

## Design

```mermaid
flowchart LR
    R[DemoRunner / runAllDemos] --> S1[simple: dialect comparison, simple query]
    R --> S2[nosql: query, dialect]
    R --> S3[olap: operations]
    R --> S4[streaming: windows]
    R --> S5[benchmark]
    R --> S6[tools: grammar visualizer]
    R -.-> P[ssg.pex.Pex<br/>full-API demo, standalone main]
```

### Key decisions

- **Public-API-only** — a demo that needs a package-private hook signals a
  missing public API; the fix goes to the capability module.
- **Self-contained** — in-memory data, no external services; a demo exits 0
  on success.
- **Out of coverage scope** — demos are excluded from the coverage floors
  (`**/demo/**`) and from install; they exist to be run, not shipped.

## Running

```bash
./gradlew :pex-demos:runAllDemos
```
