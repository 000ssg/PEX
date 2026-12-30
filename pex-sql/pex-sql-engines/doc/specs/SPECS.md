# pex-sql-engines — Spec References

The engines model storage-engine features; the references below are the
semantic references each engine's behavior is modeled on. Standards are
**referenced, not vendored**.

## Upstream references

- ISO/IEC 9075 (SQL:2016), Part 2: Foundation — aggregate semantics via pex-sql-core
- ISO/IEC 13249 (SQL/MM) — spatial semantics reference
- ClickHouse / TimescaleDB documentation — time-series sampling semantics reference
- MySQL full-text documentation — MATCH/AGAINST, CONTAINS semantics reference

## Notes

The engines are PEX's in-memory simulations of these features; where a
documented vendor behavior is not simulated, it is listed in
[doc/COMPLIANCE.md](../COMPLIANCE.md) under limitations.
