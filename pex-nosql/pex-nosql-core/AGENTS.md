# pex-nosql-core — Module-Specific Notes

> **Project-wide conventions**: See [root AGENTS.md](../../AGENTS.md) for requirements documentation, architecture practices, git commit rules, coding conventions, testing practices, and the verification protocol.
>
> This file only covers module-specific details not covered by the root guide.

## Module Purpose

In-memory NoSQL engine: document store, `QueryEvaluator` (15 operators),
`UpdateEvaluator` (7 operators), `AggregationEngine` (10 pipeline stages).

## Package Structure

- `ssg.pex.nosql` — document model, store, QueryEvaluator, UpdateEvaluator,
  AggregationEngine (flat package by module size)

## Module Invariants

- Query/update evaluators are pure over the document model — same query +
  same documents → same result; the store is the only mutable component.
- Pipeline stages (aggregation) compose: a stage transforms a document
  stream and returns a document stream — no stage may mutate its input
  documents.
- Operator semantics follow the documented spec in
  [doc/COMPLIANCE.md](doc/COMPLIANCE.md) (MongoDB-style operators) — a
  semantic change is a public behavior change (REQUIREMENTS entry + README
  badge update where the test count moves).

## Testing

- Per-operator tests (match/no-match/boundary), per-stage pipeline tests,
  and end-to-end query → update → aggregate flows against the in-memory
  store.
