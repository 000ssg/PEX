package ssg.pex.sql.dialects.engines;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;
import ssg.pex.sql.dialects.DialectDatabase;
import ssg.pex.sql.dialects.DialectFunctionRegistry;
import ssg.pex.sql.dialects.SqlDialect;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Spatial engine (ST_Distance, ST_Contains).
 *
 * <p>Engine-like {@code SqlDialect}: one stateful engine instance per
 * database, exposed via {@code DialectDatabase.engine()}.
 */
public final class SpatialDialect implements SqlDialect {

    private final Map<InMemoryDatabase, SpatialEngine> engines = new IdentityHashMap<>();

    @Override
    public DialectDatabase.DialectType type() {
        return DialectDatabase.DialectType.SPATIAL;
    }

    private SpatialEngine engineFor(InMemoryDatabase db) {
        return engines.computeIfAbsent(db, d -> new SpatialEngine());
    }

    @Override
    public Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry) {
        return engineFor(db).execute(sql, db);
    }

    @Override
    public Object engine(InMemoryDatabase db) {
        return engineFor(db);
    }
}
