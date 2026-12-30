# pex-nosql-dialects — Spec Compliance

Four-layer compliance view: **standard** → **grammar** → **implementation** →
**limitations**, per the documentation principles.

## Standard targeted (this module)

The default dialect (CORE) is PEX's own document query/update language as
implemented by the pex-nosql-core in-memory store — there is no external
standard for it (see [doc/specs/SPECS.md](specs/SPECS.md)). This module
contributes no document syntax of its own; the compliance surface is the
router/SPI (all dialects resolve and route identically) plus the CORE
default.

## Grammar artifacts

- CORE surface: `nosql-query.ebnf`, `nosql-operations.ebnf` in
  [pex-nosql-core](../pex-nosql-core/src/main/resources/grammar/)
- Dialect extensions: `mongodb.ebnf` / `cassandra.ebnf` in their dialect
  modules

## Per-dialect compliance (index)

| Dialect | Compliance detail |
|---------|-------------------|
| MongoDB | [pex-nosql-dialect-mongodb/doc/COMPLIANCE.md](../pex-nosql-dialect-mongodb/doc/COMPLIANCE.md) |
| Cassandra | [pex-nosql-dialect-cassandra/doc/COMPLIANCE.md](../pex-nosql-dialect-cassandra/doc/COMPLIANCE.md) |
| Cross-dialect matrix | [pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md](../pex-nosql-dialects-integration-tests/doc/COMPLIANCE.md) |

## Implementation limitations

- In-memory simulations — no wire-level MongoDB or Cassandra.
