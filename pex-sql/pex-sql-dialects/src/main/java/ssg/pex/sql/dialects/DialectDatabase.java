package ssg.pex.sql.dialects;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;

/**
 * Wraps InMemoryDatabase with dialect-specific features.
 *
 * <p>Pluggable router: the dialect implementation is resolved at runtime
 * from {@link SqlDialectRegistry} (ServiceLoader discovery — one entry per
 * dialect jar on the classpath). This class holds no compile-time
 * dependency on any specific dialect or engine.
 *
 * <p>The default {@link DialectType#ANSI} dialect is always available
 * ({@link AnsiSqlDialect} ships in this module).
 *
 * <p>Construction is fail-fast: the dialect implementation is resolved
 * immediately (throwing {@link IllegalStateException} when the matching
 * module is not on the classpath) and its functions are registered on this
 * instance's {@link #functionRegistry()} before the first statement.
 */
public class DialectDatabase implements AutoCloseable {

    /**
     * Identity of a pluggable dialect / special engine.
     */
    public enum DialectType {
        /** Default ANSI SQL — always available (pex-sql-core engine). */
        ANSI,
        ORACLE,
        MSSQL,
        MYSQL,
        POSTGRESQL,
        COLUMNAR,
        TIMESERIES,
        FULLTEXT,
        SPATIAL
    }

    private final InMemoryDatabase db;
    private final DialectType dialect;
    private final DialectFunctionRegistry functionRegistry;
    private final SqlDialect impl;

    /**
     * @throws IllegalStateException if no dialect of the configured type is
     *         on the classpath (see {@link SqlDialectRegistry#dialect})
     */
    public DialectDatabase(InMemoryDatabase db, DialectType dialect) {
        this.db = db;
        this.dialect = dialect;
        this.functionRegistry = new DialectFunctionRegistry();
        this.impl = SqlDialectRegistry.instance().dialect(dialect);
        this.impl.registerFunctions(this.functionRegistry);
    }

    /**
     * Parse and execute SQL using the configured dialect.
     */
    public Result<Object> execute(String sql) {
        try {
            return impl.execute(sql, db, functionRegistry);
        } catch (Exception e) {
            return Result.failure("DIALECT_ERROR", e.getMessage(), e);
        }
    }

    public InMemoryDatabase db() {
        return db;
    }

    public DialectType dialect() {
        return dialect;
    }

    public DialectFunctionRegistry functionRegistry() {
        return functionRegistry;
    }

    /**
     * The engine instance for engine-like dialects (COLUMNAR, TIMESERIES,
     * FULLTEXT, SPATIAL) bound to this database; {@code null} for
     * parser-based dialects. Callers cast to the concrete engine class of
     * the matching module.
     */
    public Object engine() {
        return impl.engine(db);
    }

    @Override
    public void close() {
        db.close();
    }
}
