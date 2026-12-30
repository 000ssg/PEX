# pex-sql-dialect-postgresql — Spec References

Authoritative documents for the PostgreSQL dialect surface. Standards are
**referenced, not vendored** — the files in this folder point at the
upstream documents; the in-module EBNF below is the only grammar artifact
PEX ships for this dialect.

## Upstream references

- ISO/IEC 9075 (SQL:2016), Part 2: Foundation — base SQL surface via pex-sql-core
- PostgreSQL documentation — https://www.postgresql.org/docs/

## Grammar artifact (in-module)

[postgresql.ebnf](../../src/main/resources/grammar/postgresql.ebnf)

## Notes

The base SQL surface targets ISO/IEC 9075 (SQL:2016) as implemented by pex-sql-core; PostgreSQL extensions layer on top.
