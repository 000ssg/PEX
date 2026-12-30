package ssg.pex.nosql.dialects;

import ssg.pex.nosql.NoSqlDatabase;

/**
 * Pluggable NoSQL dialect SPI.
 *
 * <p>Each dialect module ships one {@code NoSqlDialectProvider} registered
 * via {@code META-INF/services}; {@link NoSqlDialectRegistry} discovers them
 * with {@link java.util.ServiceLoader}. The router
 * ({@link NoSqlDialectDatabase}) holds no compile-time dependency on any
 * concrete dialect backend — backends are opaque objects created by the
 * provider; callers cast to the concrete backend class of the matching
 * module (e.g. {@code (MongoDbDatabase) dialect.backend()}).
 *
 * <p>Analogous to {@code ssg.pex.sql.dialects.SqlDialect}: SQL dialects have
 * a uniform {@code execute(String)} surface, NoSQL dialects expose
 * dialect-shaped API surfaces (fluent document API, CQL session, …), so the
 * provider owns backend creation and command dispatch.
 */
public interface NoSqlDialectProvider {

    /** Dialect identity this provider implements. */
    NoSqlDialect type();

    /** Creates a fresh dialect backend bound to a new in-memory core store. */
    Object createBackend();

    /**
     * Executes a dialect command against the given backend (as returned by
     * {@link #createBackend()}).
     */
    Object execute(Object command, Object backend);

    /** The core in-memory store behind the given backend. */
    NoSqlDatabase database(Object backend);

    /** Closes the given backend (no-op for backends without resources). */
    default void close(Object backend) {
        if (backend instanceof AutoCloseable c) {
            try {
                c.close();
            } catch (Exception ignored) {
                // closing is best-effort in the router
            }
        }
    }
}
