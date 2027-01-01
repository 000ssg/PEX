package ssg.pex.sql.dialects;

import org.junit.jupiter.api.Test;
import ssg.pex.result.Result;
import ssg.pex.sql.dbms.InMemoryDatabase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Router-level tests for {@link DialectDatabase}: pluggable resolution,
 * fail-fast construction, and default-dialect execution.
 */
class DialectDatabaseTest {

    @Test
    void ansiDialectExecutesThroughTheCoreEngine() {
        try (var db = new InMemoryDatabase()) {
            var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.ANSI);
            Result<Object> created = dialectDb.execute("CREATE TABLE t (a INT)");
            Result<Object> inserted = dialectDb.execute("INSERT INTO t VALUES (1)");
            Result<Object> queried = dialectDb.execute("SELECT a FROM t");
            assertThat(created.isSuccess()).as("CREATE").isTrue();
            assertThat(inserted.isSuccess()).as("INSERT").isTrue();
            assertThat(queried.isSuccess()).as("SELECT").isTrue();
        }
    }

    @Test
    void ansiDialectExposesNoEngineInstance() {
        try (var db = new InMemoryDatabase()) {
            var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.ANSI);
            assertThat(dialectDb.engine()).isNull();
            assertThat(dialectDb.dialect()).isEqualTo(DialectDatabase.DialectType.ANSI);
            assertThat(dialectDb.db()).isSameAs(db);
        }
    }

    @Test
    void constructorFailsFastWhenDialectModuleIsAbsent() {
        try (var db = new InMemoryDatabase()) {
            assertThatThrownBy(() -> new DialectDatabase(db, DialectDatabase.DialectType.ORACLE))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("pex-sql-dialect-oracle");
        }
    }

    @Test
    void ansiDialectRegistersNoVendorFunctions() {
        try (var db = new InMemoryDatabase()) {
            var dialectDb = new DialectDatabase(db, DialectDatabase.DialectType.ANSI);
            assertThat(dialectDb.functionRegistry().has("NVL")).isFalse();
            assertThat(dialectDb.functionRegistry().has("DECODE")).isFalse();
        }
    }
}
