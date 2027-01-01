package ssg.pex.nosql.dialects.cassandra;

import ssg.pex.nosql.NoSqlDatabase;
import ssg.pex.nosql.NoSqlException;
import ssg.pex.nosql.dialects.NoSqlDialect;
import ssg.pex.nosql.dialects.NoSqlDialectProvider;

/**
 * Pluggable provider for the Cassandra CQL dialect — registers
 * {@link CassandraDatabase} (CqlParser + CqlExecutor + CassandraSession)
 * under {@link NoSqlDialect#CASSANDRA}.
 */
public final class CassandraDialectProvider implements NoSqlDialectProvider {

    @Override
    public NoSqlDialect type() {
        return NoSqlDialect.CASSANDRA;
    }

    @Override
    public Object createBackend() {
        return new CassandraDatabase();
    }

    @Override
    public Object execute(Object command, Object backend) {
        if (command instanceof String cql) {
            return ((CassandraDatabase) backend).executor().execute(cql);
        }
        throw new NoSqlException("NOSQL_EXEC_ERROR", "Cassandra execute() requires a CQL string");
    }

    @Override
    public NoSqlDatabase database(Object backend) {
        return ((CassandraDatabase) backend).underlying();
    }
}
