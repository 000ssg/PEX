# pex-nosql-dialect-mongodb — Spec References

Authoritative documents for the MongoDB dialect surface. Standards are
**referenced, not vendored**.

## Upstream references

- **MongoDB Manual** — document model, query/update/aggregation operators:
  https://www.mongodb.com/docs/manual/
- MongoDB Query Syntax: https://www.mongodb.com/docs/manual/reference/query-syntax/
- MongoDB Aggregation Pipeline: https://www.mongodb.com/docs/manual/core/aggregation-pipeline/

## Grammar artifact (in-module)

[mongodb.ebnf](../../src/main/resources/grammar/mongodb.ebnf)

## Notes

The dialect models the MongoDB driver's fluent surface over PEX's own
in-memory document store (pex-nosql-core); the core's query language is
PEX's own — its grammar artifacts live in
`pex-nosql-core/src/main/resources/grammar/`.
