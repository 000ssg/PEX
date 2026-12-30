package ssg.pex.nosql.dialects;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Contract tests for the pluggable {@link NoSqlDialectProvider} SPI registry.
 *
 * <p>This module's test classpath deliberately carries only the default
 * CORE dialect, so the "module not on classpath" arm of the SPI is testable
 * here without every dialect jar.
 */
class NoSqlDialectRegistryTest {

    private static final NoSqlDialectRegistry REGISTRY = NoSqlDialectRegistry.instance();

    @AfterEach
    void restoreClasspathState() {
        // Drop test-registered entries; the next lookup re-runs
        // ServiceLoader discovery, restoring exactly the classpath state.
        REGISTRY.clearForTesting();
        REGISTRY.discover();
    }

    @Test
    void coreDialectIsAlwaysAvailable() {
        assertThat(REGISTRY.has(NoSqlDialect.CORE)).isTrue();
        assertThat(REGISTRY.provider(NoSqlDialect.CORE))
                .isInstanceOf(DefaultNoSqlDialectProvider.class);
    }

    @Test
    void availableDialectsContainAtLeastCore() {
        Set<NoSqlDialect> available = REGISTRY.available();
        assertThat(available).contains(NoSqlDialect.CORE);
        assertThat(REGISTRY.all()).anySatisfy(
                p -> assertThat(p.type()).isEqualTo(NoSqlDialect.CORE));
    }

    @Test
    void missingModuleTypeFailsFastWithActionableMessage() {
        assertThatThrownBy(() -> REGISTRY.provider(NoSqlDialect.MONGODB))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No NoSqlDialectProvider registered for MONGODB")
                .hasMessageContaining("pex-nosql-dialect-mongodb");
    }

    @Test
    void testRegistrationOverridesClasspathDiscovery() {
        REGISTRY.registerForTesting(new NoSqlDialectProvider() {
            @Override
            public NoSqlDialect type() {
                return NoSqlDialect.MONGODB;
            }

            @Override
            public Object createBackend() {
                return new ssg.pex.nosql.InMemoryNoSqlDatabase();
            }

            @Override
            public Object execute(Object command, Object backend) {
                return "stub";
            }

            @Override
            public ssg.pex.nosql.NoSqlDatabase database(Object backend) {
                return (ssg.pex.nosql.NoSqlDatabase) backend;
            }
        });
        assertThat(REGISTRY.has(NoSqlDialect.MONGODB)).isTrue();
        assertThat(REGISTRY.provider(NoSqlDialect.MONGODB).type())
                .isEqualTo(NoSqlDialect.MONGODB);
    }
}
