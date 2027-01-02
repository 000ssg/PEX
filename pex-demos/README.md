# pex-demos

Runnable usage demonstrations of every PEX capability: simple queries,
dialect comparison, NoSQL, OLAP, streaming, benchmark, tools, and the
full-API `ssg.pex.Pex` demo. Each demo is a `main`-class scenario built from
public APIs only; `DemoRunner` executes them.

For detailed design documentation see [ARCHITECTURE.md](doc/ARCHITECTURE.md).


![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.3.0-SNAPSHOT](https://img.shields.io/badge/version-0.3.0-SNAPSHOT-orange)
![Tests 0](https://img.shields.io/badge/tests-0-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Running

```bash
./gradlew :pex-demos:runAllDemos
```

## Demos

| Package | Demo |
|---------|------|
| `ssg.pex.demo.simple` | dialect comparison, simple query |
| `ssg.pex.demo.nosql` | NoSQL query + dialects |
| `ssg.pex.demo.olap` | OLAP operations |
| `ssg.pex.demo.streaming` | streaming windows |
| `ssg.pex.demo.benchmark` | performance benchmark |
| `ssg.pex.demo.tools` | grammar visualizer |
| `ssg.pex.Pex` | full-API demonstration (BNF, AST, SQL, OLAP, streaming, dialects, conversion, JIT, plugins) |

## Invariants

- Demos are excluded from publishing and from the coverage scope — they exist
  to be run, not shipped.
- Demo code uses public APIs only; a demo needing a package-private hook
  signals a missing public API in the capability module.
