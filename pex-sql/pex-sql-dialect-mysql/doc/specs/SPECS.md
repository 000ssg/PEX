# pex-sql-dialect-mysql — Spec References

Authoritative documents for the MySQL dialect surface. Standards are
**referenced, not vendored** — the files in this folder point at the
upstream documents; the in-module EBNF below is the only grammar artifact
PEX ships for this dialect.

## Upstream references

- ISO/IEC 9075 (SQL:2016), Part 2: Foundation — base SQL surface via pex-sql-core
- MySQL 8.0 Reference Manual — https://dev.mysql.com/doc/refman/8.0/en/

## Grammar artifact (in-module)

[mysql.ebnf](../../src/main/resources/grammar/mysql.ebnf)

## Notes

The base SQL surface targets ISO/IEC 9075 (SQL:2016) as implemented by pex-sql-core; MySQL extensions layer on top.
