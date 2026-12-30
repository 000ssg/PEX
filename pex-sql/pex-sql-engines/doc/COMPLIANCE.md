# pex-sql-engines — Spec Compliance

Four-layer compliance view: **standard** → **grammar** → **implementation** →
**limitations**. The engines model storage features that have no single
upstream standard each; the table below records the semantics each engine
targets. Cross-module tests: `SpecialEngineTest` (this module) and
`SqlFeatureComplianceTest` (pex-sql-dialects-integration-tests).

## Standard targeted

| Engine | Semantics modeled | Reference |
|--------|-------------------|-----------|
| Columnar | Vectorized GROUP BY / aggregation over column-oriented storage | SQL:2016 Part 2 (aggregates); columnar execution is an implementation strategy, not a standard |
| Time-series | `SAMPLE BY` / `FILL` time-bucket queries | Vendor time-series SQL (ClickHouse `SAMPLE`, TimescaleDB `time_bucket`) as semantic reference |
| Full-text | `MATCH ... AGAINST`, `CONTAINS`/`FREETEXT` | MySQL full-text documentation as semantic reference |
| Spatial | `ST_Distance`, `ST_Contains`, `ST_Intersects` on 2D geometries | ISO/IEC 13249 (SQL/MM) Part 3 as semantic reference |

## Grammar artifact

No dedicated EBNF — the engines extend the core pex-sql-core grammar
(see `pex-sql-core/src/main/resources/grammar/`) with engine-specific
clause forms.

## Implementation status

| Engine | Status | Test ref |
|--------|:------:|----------|
| Columnar | ✓ | `SpecialEngineTest` |
| Time-series | ✓ | `SpecialEngineTest` |
| Full-text | ✓ | `SpecialEngineTest` |
| Spatial | ✓ | `SpecialEngineTest` |

## Implementation limitations

- In-memory simulations of the storage engines — no real columnar layout,
  no real inverted-index persistence, no real geometry library.
- Spatial support is 2D only (points, boxes, simple polygons).
