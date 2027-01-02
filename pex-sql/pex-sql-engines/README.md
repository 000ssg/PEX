# pex-sql-engines

Special storage engines for PEX SQL, exposed as engine-like `SqlDialect`
implementations: **columnar** (vectorized aggregation over column-wise
tables), **time-series** (`SAMPLE BY`, `FILL`, time-bucket queries),
**full-text** (`MATCH/AGAINST`, `CONTAINS`/`FREETEXT`), and **spatial**
(`ST_Distance`, `ST_Contains`, `ST_Intersects`). Each engine type is
resolved from the `DialectDatabase` router when the corresponding
`DialectType` is requested; the stateful engine instance is bound per
database via `DialectDatabase.engine()` (callers cast to the concrete
engine class).

![Java 25](https://img.shields.io/badge/Java-25-blue?logo=openjdk)
![Version 0.3.0-SNAPSHOT](https://img.shields.io/badge/version-0.3.0-SNAPSHOT-orange)
![Tests 41](https://img.shields.io/badge/tests-41-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-green)

## Dependencies

- `pex-sql-core`
- `pex-sql-dialects`
- `pex-base`

## Features

- `ColumnarEngine` — stores tables column-wise; vectorized GROUP BY / aggregation
- `TimeSeriesEngine` — `SAMPLE BY`, `FILL`, time-bucket aggregation
- `FullTextEngine` — `MATCH ... AGAINST`, `CONTAINS`/`FREETEXT` over an inverted index
- `SpatialEngine` — `ST_*` geometric functions on 2D points/polygons

## Usage

```java
try (var db = new InMemoryDatabase();
     var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.COLUMNAR)) {
    var r = dialectDb.execute("SELECT dept, AVG(salary) FROM emp GROUP BY dept");
    var table = ((ColumnarEngine) dialectDb.engine()).getTable("emp");
}
```

## Package Structure

| Package | Contents |
|---------|----------|
| `ssg.pex.sql.dialects.engines` | `ColumnarDialect`, `TimeSeriesDialect`, `FullTextDialect`, `SpatialDialect` (SPI), `ColumnarEngine`, `TimeSeriesEngine`, `FullTextEngine`, `SpatialEngine` |

## Test Coverage

- SpecialEngineTest — all four engines: execution, engine-instance
  exposure, per-database statefulness, and the 9-value `DialectType` enum.

## Documentation

- [Architecture](doc/ARCHITECTURE.md)
- [Compliance](doc/COMPLIANCE.md)
- [Requirements history](doc/REQUIREMENTS.md)
- [Spec references](doc/specs/SPECS.md)
