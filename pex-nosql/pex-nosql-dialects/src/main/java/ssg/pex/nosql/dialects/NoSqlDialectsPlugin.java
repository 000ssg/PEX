package ssg.pex.nosql.dialects;

import ssg.pex.spi.PexPlugin;
import ssg.pex.spi.PluginContext;

/**
 * PEX plugin that registers NoSQL dialect support (core, MongoDB, Cassandra).
 *
 * <p>{@link #initialize(PluginContext)} triggers ServiceLoader discovery of
 * {@link NoSqlDialectProvider} implementations so the {@code NoSqlDialectDatabase}
 * router resolves dialects on first use.
 *
 * <p>Load order {@code 240} places nosql-dialects after nosql-core ({@code 210})
 * and sql-dialects ({@code 230}).
 */
public class NoSqlDialectsPlugin implements PexPlugin {

    @Override
    public String name() {
        return "nosql-dialects";
    }

    @Override
    public int loadOrder() {
        return 240;
    }

    @Override
    public void initialize(PluginContext ctx) {
        NoSqlDialectRegistry.instance().discover();
    }
}
