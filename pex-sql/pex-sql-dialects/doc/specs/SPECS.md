# pex-sql-dialects — Spec References

Authoritative documents for the SQL dialect surface. Standards are
**referenced, not vendored**.

## Upstream references

- **ISO/IEC 9075 (SQL:2016)** — the ANSI/SQL:2016 standard; the target of
  the default `AnsiSqlDialect` and the base surface of every vendor dialect
- ISO/IEC 9075 (SQL:2023) — successor standard; tracked for future work

The default dialect is PEX's own recursive-descent implementation of the
SQL:2016 foundation surface in pex-sql-core; vendor dialect documents are
referenced in each dialect module's `doc/specs/SPECS.md`.

## Grammar artifacts (in-module / in-core)

- pex-sql-core: `ddl.ebnf`, `dml.ebnf`, `sql-expressions.ebnf`,
  `transactions.ebnf` (the ANSI surface)
- per dialect module: `oracle.ebnf`, `mssql.ebnf`, `mysql.ebnf`,
  `postgresql.ebnf`
