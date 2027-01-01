package ssg.pex.nosql.dialects;

import ssg.pex.nosql.InMemoryNoSqlDatabase;
import ssg.pex.nosql.NoSqlDatabase;
import ssg.pex.nosql.NoSqlException;

/**
 * Default document dialect. Backed directly by the pex-nosql-core in-memory
 * document store, exposed through its collection API.
 *
 * <p>Ships inside this shared module itself, so at least one working dialect
 * is always available without any additional dependency — vendor dialects
 * ({@code pex-nosql-dialect-*}) layer on top.
 */
public final class DefaultNoSqlDialectProvider implements NoSqlDialectProvider {

    @Override
    public NoSqlDialect type() {
        return NoSqlDialect.CORE;
    }

    @Override
    public Object createBackend() {
        return new InMemoryNoSqlDatabase();
    }

    @Override
    public Object execute(Object command, Object backend) {
        throw new NoSqlException("NOSQL_EXEC_ERROR",
                "The core dialect is driven through the collection API — use getDatabase()");
    }

    @Override
    public NoSqlDatabase database(Object backend) {
        return (NoSqlDatabase) backend;
    }
}
