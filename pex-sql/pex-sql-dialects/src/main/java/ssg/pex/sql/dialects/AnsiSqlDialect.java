package ssg.pex.sql.dialects;

import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;

/**
 * Default ANSI SQL dialect. Delegates to the standard engine of pex-sql-core
 * (recursive-descent parser + in-memory DBMS).
 *
 * <p>Ships inside this shared module itself, so at least one working dialect
 * is always available without any additional dependency — vendor dialects
 * ({@code pex-sql-dialect-*}) and special engines ({@code pex-sql-engines})
 * layer on top.
 */
public final class AnsiSqlDialect implements SqlDialect {

    @Override
    public DialectDatabase.DialectType type() {
        return DialectDatabase.DialectType.ANSI;
    }

    @Override
    public Result<Object> execute(String sql, InMemoryDatabase db, DialectFunctionRegistry registry) {
        return db.execute(sql);
    }
}
