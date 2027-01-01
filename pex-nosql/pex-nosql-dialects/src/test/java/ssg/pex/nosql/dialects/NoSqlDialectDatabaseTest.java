package ssg.pex.nosql.dialects;

import org.junit.jupiter.api.Test;
import ssg.pex.nosql.InMemoryNoSqlDatabase;
import ssg.pex.nosql.NoSqlException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Router-level tests for {@link NoSqlDialectDatabase}: pluggable resolution,
 * fail-fast construction, and default-dialect behavior.
 */
class NoSqlDialectDatabaseTest {

    @Test
    void coreDialectExposesTheCollectionApi() {
        try (var dialect = new NoSqlDialectDatabase(NoSqlDialect.CORE)) {
            InMemoryNoSqlDatabase db = (InMemoryNoSqlDatabase) dialect.backend();
            db.createCollection("users");
            assertThat(dialect.getDatabase().collectionExists("users")).isTrue();
            assertThat(dialect.getDatabase()).isSameAs(db);
            assertThat(dialect.dialect()).isEqualTo(NoSqlDialect.CORE);
        }
    }

    @Test
    void coreDialectExecuteDirectsToTheCollectionApi() {
        try (var dialect = new NoSqlDialectDatabase(NoSqlDialect.CORE)) {
            assertThatThrownBy(() -> dialect.execute("insert one"))
                    .isInstanceOf(NoSqlException.class)
                    .hasMessageContaining("collection API");
        }
    }

    @Test
    void constructorFailsFastWhenDialectModuleIsAbsent() {
        assertThatThrownBy(() -> new NoSqlDialectDatabase(NoSqlDialect.MONGODB))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("pex-nosql-dialect-mongodb");
    }

    @Test
    void closeDropsBackendCollections() {
        var dialect = new NoSqlDialectDatabase(NoSqlDialect.CORE);
        InMemoryNoSqlDatabase db = (InMemoryNoSqlDatabase) dialect.backend();
        db.createCollection("users");
        dialect.close();
        assertThat(db.collectionExists("users")).isFalse();
    }
}
