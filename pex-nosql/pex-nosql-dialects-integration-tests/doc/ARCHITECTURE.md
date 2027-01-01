# pex-nosql-dialects-integration-tests — Architecture

> Part of the PEX multi-module project. See [project architecture](../../../doc/ARCHITECTURE.md) for project-wide context.

## Purpose

Test-only integration module: no main code (empty jar by design, excluded
from the publish lifecycle). It depends on the shared NoSQL dialect layer and
every vendor dialect module, and runs the cross-dialect compliance suite —
the NoSQL-side counterpart of the top-level `pex-integration-tests` module.

## Design

```mermaid
flowchart LR
    D[shared dialect layer<br/>router + registry + default dialect] --> S[This module<br/>cross-dialect test suite]
    V1[vendor dialect 1] --> S
    V2[vendor dialect 2 ...] --> S
    C[core engine] --> S
```

### Key decisions

- **Test-only** — the module ships no production code; its reason to exist
  is the compliance matrix in [doc/COMPLIANCE.md](COMPLIANCE.md), which is
  proven by the test suite in `src/test/java`.
- **Contract-violation framing** — a failing test here means the shared
  router/registry and a dialect module disagree; the fix goes to the module
  that broke the contract, never a test relaxation.
