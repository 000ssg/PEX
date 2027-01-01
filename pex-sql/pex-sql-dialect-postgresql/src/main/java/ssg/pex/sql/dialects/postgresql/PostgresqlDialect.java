package ssg.pex.sql.dialects.postgresql;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;
import ssg.pex.sql.dialects.DialectDatabase;
import ssg.pex.sql.dialects.DialectFunctionRegistry;
import ssg.pex.sql.dialects.SqlDialect;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * PostgreSQL dialect: ON CONFLICT (upsert), RETURNING, :: casts, ILIKE, DISTINCT ON, GENERATE_SERIES, ARRAY, DO blocks.
 *
 * <p>Pluggable via the {@code SqlDialect} SPI (ServiceLoader discovery):
 * this module is on the classpath iff the postgresql dialect is available to
 * {@code DialectDatabase}.
 */
public final class PostgresqlDialect implements SqlDialect {

    private final Map<InMemoryDatabase, PostgresqlExecutor> executors = new IdentityHashMap<>();

    @Override
    public DialectDatabase.DialectType type() {
        return DialectDatabase.DialectType.POSTGRESQL;
    }

    private PostgresqlExecutor executor(InMemoryDatabase db) {
        return executors.computeIfAbsent(db, PostgresqlExecutor::new);
    }

    @Override
    public Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry) {
        return executor(db).execute(sql, registry);
    }

    @Override
    public void registerFunctions(DialectFunctionRegistry registry) {
        PostgresqlFunctions.register(registry);
    }
}
