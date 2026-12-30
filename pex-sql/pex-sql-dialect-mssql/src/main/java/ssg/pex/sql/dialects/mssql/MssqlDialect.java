package ssg.pex.sql.dialects.mssql;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;
import ssg.pex.sql.dialects.DialectDatabase;
import ssg.pex.sql.dialects.DialectFunctionRegistry;
import ssg.pex.sql.dialects.SqlDialect;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * MSSQL (Transact-SQL) dialect: TOP clause, CROSS APPLY, ISNULL, CONVERT, DATEDIFF, STUFF, FORMAT, NOLOCK hints.
 *
 * <p>Pluggable via the {@code SqlDialect} SPI (ServiceLoader discovery):
 * this module is on the classpath iff the mssql dialect is available to
 * {@code DialectDatabase}.
 */
public final class MssqlDialect implements SqlDialect {

    private final Map<InMemoryDatabase, MssqlExecutor> executors = new IdentityHashMap<>();

    @Override
    public DialectDatabase.DialectType type() {
        return DialectDatabase.DialectType.MSSQL;
    }

    private MssqlExecutor executor(InMemoryDatabase db) {
        return executors.computeIfAbsent(db, MssqlExecutor::new);
    }

    @Override
    public Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry) {
        return executor(db).execute(sql, registry);
    }

    @Override
    public void registerFunctions(DialectFunctionRegistry registry) {
        MssqlFunctions.register(registry);
    }
}
