package ssg.pex.sql.dialects;

import ssg.pex.spi.PexPlugin;
import ssg.pex.spi.PluginContext;

/**
 * PEX plugin that registers SQL dialect support.
 *
 * <p>Dialects are PLUGGABLE: each dialect module provides its own
 * {@link SqlDialect} implementation, discovered via
 * {@link java.util.ServiceLoader}. This plugin is the registration entry
 * point — it triggers discovery so every dialect jar on the classpath
 * (this module's default ANSI dialect plus any {@code pex-sql-dialect-*} /
 * {@code pex-sql-engines} jars) is available to {@link DialectDatabase}.
 */
public class DialectsPlugin implements PexPlugin {

    @Override
    public String name() {
        return "sql-dialects";
    }

    @Override
    public int loadOrder() {
        return 230;
    }

    @Override
    public void initialize(PluginContext ctx) {
        SqlDialectRegistry.instance().discover();
    }
}
