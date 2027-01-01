# pex-sql-dialect-oracle — Spec References

Authoritative documents for the Oracle dialect surface. Standards are
**referenced, not vendored** — the files in this folder point at the
upstream documents; the in-module EBNF below is the only grammar artifact
PEX ships for this dialect.

## Upstream references

- ISO/IEC 9075 (SQL:2016), Part 2: Foundation — base SQL surface via pex-sql-core
- Oracle Database SQL Language Reference — https://docs.oracle.com/en/database/oracle/oracle-database/

## Grammar artifact (in-module)

[oracle.ebnf](../../src/main/resources/grammar/oracle.ebnf)

## Notes

The base SQL surface targets ISO/IEC 9075 (SQL:2016) as implemented by pex-sql-core; Oracle extensions layer on top.
