package ssg.pex.sql.dialects;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Contract tests for the pluggable {@link SqlDialect} SPI registry.
 *
 * <p>This module's test classpath deliberately carries only the default
 * ANSI dialect, so the "module not on classpath" arm of the SPI is testable
 * here without every dialect jar.
 */
class SqlDialectRegistryTest {

    private static final SqlDialectRegistry REGISTRY = SqlDialectRegistry.instance();

    @AfterEach
    void restoreClasspathState() {
        // Drop test-registered entries; the next lookup re-runs
        // ServiceLoader discovery, restoring exactly the classpath state.
        REGISTRY.clearForTesting();
        REGISTRY.discover();
    }

    @Test
    void ansiDialectIsAlwaysAvailable() {
        assertThat(REGISTRY.has(DialectDatabase.DialectType.ANSI)).isTrue();
        assertThat(REGISTRY.dialect(DialectDatabase.DialectType.ANSI))
                .isInstanceOf(AnsiSqlDialect.class);
    }

    @Test
    void availableTypesContainAtLeastAnsi() {
        Set<DialectDatabase.DialectType> available = REGISTRY.available();
        assertThat(available).contains(DialectDatabase.DialectType.ANSI);
        assertThat(REGISTRY.all()).anySatisfy(
                d -> assertThat(d.type()).isEqualTo(DialectDatabase.DialectType.ANSI));
    }

    @Test
    void missingModuleTypeFailsFastWithActionableMessage() {
        assertThatThrownBy(() -> REGISTRY.dialect(DialectDatabase.DialectType.ORACLE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No SqlDialect registered for ORACLE")
                .hasMessageContaining("pex-sql-dialect-oracle");
    }

    @Test
    void testRegistrationOverridesClasspathDiscovery() {
        REGISTRY.registerForTesting(new SqlDialect() {
            @Override
            public DialectDatabase.DialectType type() {
                return DialectDatabase.DialectType.ORACLE;
            }

            @Override
            public ssg.pex.result.Result<Object> execute(
                    String sql, ssg.pex.sql.dbms.InMemoryDatabase db,
                    DialectFunctionRegistry registry) {
                return ssg.pex.result.Result.success("stub");
            }
        });
        assertThat(REGISTRY.has(DialectDatabase.DialectType.ORACLE)).isTrue();
        assertThat(REGISTRY.dialect(DialectDatabase.DialectType.ORACLE).type())
                .isEqualTo(DialectDatabase.DialectType.ORACLE);
    }
}
