package ssg.pex.sql.dialects.mysql;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;
import ssg.pex.sql.dialects.DialectDatabase;
import ssg.pex.sql.dialects.DialectFunctionRegistry;
import ssg.pex.sql.dialects.SqlDialect;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * MySQL dialect: REPLACE INTO, ON DUPLICATE KEY, IF, IFNULL, LOCATE, DATE_FORMAT, backtick identifiers.
 *
 * <p>Pluggable via the {@code SqlDialect} SPI (ServiceLoader discovery):
 * this module is on the classpath iff the mysql dialect is available to
 * {@code DialectDatabase}.
 */
public final class MysqlDialect implements SqlDialect {

    private final Map<InMemoryDatabase, MysqlExecutor> executors = new IdentityHashMap<>();

    @Override
    public DialectDatabase.DialectType type() {
        return DialectDatabase.DialectType.MYSQL;
    }

    private MysqlExecutor executor(InMemoryDatabase db) {
        return executors.computeIfAbsent(db, MysqlExecutor::new);
    }

    @Override
    public Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry) {
        return executor(db).execute(sql, registry);
    }

    @Override
    public void registerFunctions(DialectFunctionRegistry registry) {
        MysqlFunctions.register(registry);
    }
}
