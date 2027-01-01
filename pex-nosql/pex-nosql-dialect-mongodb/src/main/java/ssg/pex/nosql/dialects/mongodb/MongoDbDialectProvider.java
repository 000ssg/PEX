package ssg.pex.nosql.dialects.mongodb;

import ssg.pex.nosql.NoSqlDatabase;
import ssg.pex.nosql.NoSqlException;
import ssg.pex.nosql.dialects.NoSqlDialect;
import ssg.pex.nosql.dialects.NoSqlDialectProvider;

/**
 * Pluggable provider for the MongoDB dialect — registers the fluent
 * document API ({@link MongoDbDatabase}) under {@link NoSqlDialect#MONGODB}.
 */
public final class MongoDbDialectProvider implements NoSqlDialectProvider {

    @Override
    public NoSqlDialect type() {
        return NoSqlDialect.MONGODB;
    }

    @Override
    public Object createBackend() {
        return new MongoDbDatabase();
    }

    @Override
    public Object execute(Object command, Object backend) {
        if (command instanceof String) {
            throw new NoSqlException("NOSQL_EXEC_ERROR",
                    "MongoDB dialect does not accept raw strings; use Document commands");
        }
        throw new NoSqlException("NOSQL_EXEC_ERROR",
                "Unknown command type for MongoDB: " + command);
    }

    @Override
    public NoSqlDatabase database(Object backend) {
        return (NoSqlDatabase) backend;
    }
}
