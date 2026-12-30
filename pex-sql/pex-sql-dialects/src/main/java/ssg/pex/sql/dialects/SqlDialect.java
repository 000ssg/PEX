package ssg.pex.sql.dialects;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;

import java.util.ServiceLoader;

/**
 * SPI for pluggable SQL dialects and special storage engines.
 *
 * <p>Implementations live in per-dialect modules ({@code pex-sql-dialect-oracle},
 * {@code pex-sql-dialect-mssql}, {@code pex-sql-dialect-mysql},
 * {@code pex-sql-dialect-postgresql}, {@code pex-sql-engines}) and are
 * discovered at runtime via {@link ServiceLoader}. A dialect is available
 * iff its module's jar is on the classpath — this shared module carries no
 * compile-time dependency on any specific dialect.
 *
 * <p>Registration goes through the plugin SPI: {@code DialectsPlugin}
 * triggers discovery when the plugin system initializes (see
 * {@link SqlDialectRegistry#discover()}).
 */
public interface SqlDialect {

    /** Identity of this dialect / engine. */
    DialectDatabase.DialectType type();

    /**
     * Parse and execute SQL using this dialect.
     *
     * @param sql        the SQL text
     * @param db         the in-memory database
     * @param registry   this dialect's function registry (already populated
     *                   by {@link #registerFunctions(DialectFunctionRegistry)}
     *                   unless the implementation is engine-like and ignores it)
     */
    Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry);

    /**
     * Register this dialect's functions into the given registry.
     * Engine-like implementations have no functions and use the default no-op.
     */
    default void registerFunctions(DialectFunctionRegistry registry) {}

    /**
     * The engine instance for engine-like dialects (columnar, time-series,
     * full-text, spatial) bound to the given database; {@code null} for
     * parser-based dialects. Implementations cache one engine instance per
     * database (engines are stateful).
     */
    default Object engine(InMemoryDatabase db) { return null; }
}
