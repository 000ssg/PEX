package ssg.pex.nosql.dialects;

import ssg.pex.nosql.NoSqlDatabase;
import ssg.pex.nosql.NoSqlException;

/**
 * Unified NoSQL dialect wrapper, analogous to {@code DialectDatabase} in pex-sql.
 *
 * <p>Pluggable router: the dialect backend is resolved at construction time
 * from {@link NoSqlDialectRegistry} (ServiceLoader discovery — one entry per
 * dialect jar on the classpath) and created by the matching
 * {@link NoSqlDialectProvider}. This class holds no compile-time dependency
 * on any concrete dialect backend.
 *
 * <p>Construction is fail-fast: an {@link IllegalStateException} is thrown
 * when the module for the requested dialect is not on the classpath.
 *
 * <p>The default {@link NoSqlDialect#CORE} dialect is always available
 * ({@link DefaultNoSqlDialectProvider} ships in this module).
 *
 * <p>Usage:
 * <pre>{@code
 * try (var db = new NoSqlDialectDatabase(NoSqlDialect.MONGODB)) {
 *     var mongo = (MongoDbDatabase) db.backend();
 *     mongo.getMongoCollection("users").insertOne(Document.of("name", "Alice"));
 * }
 * }</pre>
 */
public class NoSqlDialectDatabase implements AutoCloseable {

    private final NoSqlDialect dialect;
    private final NoSqlDialectProvider provider;
    private final Object backend;

    /**
     * @throws IllegalStateException if no provider of the requested dialect
     *         is on the classpath (see {@link NoSqlDialectRegistry#provider})
     */
    public NoSqlDialectDatabase(NoSqlDialect dialect) {
        this.dialect = dialect;
        this.provider = NoSqlDialectRegistry.instance().provider(dialect);
        this.backend = provider.createBackend();
    }

    /**
     * Executes a command against the dialect backend.
     * For Cassandra: pass a CQL string.
     * For MongoDB / core: use the backend's own API
     * ({@code ((MongoDbDatabase) backend()).getMongoCollection(...)}) —
     * the wrapper does not interpret document commands.
     *
     * @param command a CQL string (Cassandra) or a dialect command
     * @return result object of the backend (e.g. {@code CassandraResultSet},
     *         {@code WriteResult} / {@code FindResult})
     */
    public Object execute(Object command) {
        try {
            return provider.execute(command, backend);
        } catch (NoSqlException e) {
            throw e;
        } catch (Exception e) {
            throw new NoSqlException("NOSQL_EXEC_ERROR", e.getMessage(), e);
        }
    }

    /**
     * The dialect backend object (e.g. {@code MongoDbDatabase},
     * {@code CassandraDatabase}, {@code InMemoryNoSqlDatabase}). Callers cast
     * to the concrete backend class of the matching module.
     */
    public Object backend() {
        return backend;
    }

    /** Returns the underlying NoSqlDatabase (works for all dialects). */
    public NoSqlDatabase getDatabase() {
        return provider.database(backend);
    }

    public NoSqlDialect dialect() {
        return dialect;
    }

    @Override
    public void close() {
        provider.close(backend);
    }
}
