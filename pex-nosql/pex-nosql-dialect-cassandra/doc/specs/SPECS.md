# pex-nosql-dialect-cassandra — Spec References

Authoritative documents for the CQL dialect surface. Standards are
**referenced, not vendored**.

## Upstream references

- **Apache Cassandra documentation — CQL**:
  https://cassandra.apache.org/doc/latest/c3/cql/
- Apache Cassandra Data Model:
  https://cassandra.apache.org/doc/latest/c3/managing/data_model/

## Grammar artifact (in-module)

[cassandra.ebnf](../../src/main/resources/grammar/cassandra.ebnf)

## Notes

The dialect implements a CQL subset over PEX's own in-memory store; the
implemented statement/feature subset is recorded in
[doc/COMPLIANCE.md](../COMPLIANCE.md).
