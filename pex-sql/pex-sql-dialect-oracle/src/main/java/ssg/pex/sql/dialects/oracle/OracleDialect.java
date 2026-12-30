package ssg.pex.sql.dialects.oracle;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;
import ssg.pex.sql.dialects.DialectDatabase;
import ssg.pex.sql.dialects.DialectFunctionRegistry;
import ssg.pex.sql.dialects.SqlDialect;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Oracle dialect: CONNECT BY / START WITH, ROWNUM, NVL, DECODE, TO_CHAR, REGEXP_LIKE, sequences, temporary tables.
 *
 * <p>Pluggable via the {@code SqlDialect} SPI (ServiceLoader discovery):
 * this module is on the classpath iff the oracle dialect is available to
 * {@code DialectDatabase}.
 */
public final class OracleDialect implements SqlDialect {

    private final Map<InMemoryDatabase, OracleExecutor> executors = new IdentityHashMap<>();

    @Override
    public DialectDatabase.DialectType type() {
        return DialectDatabase.DialectType.ORACLE;
    }

    private OracleExecutor executor(InMemoryDatabase db) {
        return executors.computeIfAbsent(db, OracleExecutor::new);
    }

    @Override
    public Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry) {
        return executor(db).execute(sql, registry);
    }

    @Override
    public void registerFunctions(DialectFunctionRegistry registry) {
        OracleFunctions.register(registry);
    }
}
