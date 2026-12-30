# pex-sql-dialect-mssql — Spec References

Authoritative documents for the MSSQL/T-SQL dialect surface. Standards are
**referenced, not vendored** — the files in this folder point at the
upstream documents; the in-module EBNF below is the only grammar artifact
PEX ships for this dialect.

## Upstream references

- ISO/IEC 9075 (SQL:2016), Part 2: Foundation — base SQL surface via pex-sql-core
- Transact-SQL — https://learn.microsoft.com/en-us/sql/t-sql

## Grammar artifact (in-module)

[mssql.ebnf](../../src/main/resources/grammar/mssql.ebnf)

## Notes

The base SQL surface targets ISO/IEC 9075 (SQL:2016) as implemented by pex-sql-core; T-SQL extensions layer on top.
