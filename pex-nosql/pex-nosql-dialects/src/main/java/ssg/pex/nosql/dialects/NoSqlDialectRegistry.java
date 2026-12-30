package ssg.pex.nosql.dialects;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime registry of discovered {@link NoSqlDialectProvider} implementations.
 *
 * <p>Populated via {@link ServiceLoader}: one entry per dialect jar on the
 * classpath. Discovery is idempotent and lazy — the first lookup triggers
 * it. Tests may override entries or clear the registry for isolation
 * (see {@link #registerForTesting(NoSqlDialectProvider)} /
 * {@link #clearForTesting()}).
 */
public final class NoSqlDialectRegistry {

    private static final NoSqlDialectRegistry INSTANCE = new NoSqlDialectRegistry();

    private final Map<NoSqlDialect, NoSqlDialectProvider> providers = new ConcurrentHashMap<>();
    private volatile boolean discovered;

    private NoSqlDialectRegistry() {}

    public static NoSqlDialectRegistry instance() {
        return INSTANCE;
    }

    /** Discovers all {@code NoSqlDialectProvider} implementations on the classpath (idempotent). */
    public synchronized void discover() {
        if (discovered) return;
        for (NoSqlDialectProvider p : ServiceLoader.load(NoSqlDialectProvider.class)) {
            providers.putIfAbsent(p.type(), p);
        }
        discovered = true;
    }

    /**
     * Resolves the provider for the given dialect, discovering if needed.
     *
     * @throws IllegalStateException if no provider of that dialect is on the classpath
     */
    public NoSqlDialectProvider provider(NoSqlDialect dialect) {
        discover();
        NoSqlDialectProvider p = providers.get(dialect);
        if (p == null) {
            throw new IllegalStateException(
                "No NoSqlDialectProvider registered for " + dialect
                    + " — add the matching module to the classpath "
                    + "(e.g. pex-nosql-dialect-mongodb for MONGODB, "
                    + "pex-nosql-dialect-cassandra for CASSANDRA)");
        }
        return p;
    }

    /** Whether a provider of the given dialect is on the classpath. */
    public boolean has(NoSqlDialect dialect) {
        discover();
        return providers.containsKey(dialect);
    }

    /** All currently available providers. */
    public Collection<NoSqlDialectProvider> all() {
        discover();
        return List.copyOf(providers.values());
    }

    /** Dialects of all currently available providers. */
    public Set<NoSqlDialect> available() {
        discover();
        return Set.copyOf(providers.keySet());
    }

    /** Test hook: override/insert a provider without ServiceLoader discovery. */
    void registerForTesting(NoSqlDialectProvider p) {
        providers.put(p.type(), p);
    }

    /** Test hook: clear all entries and force re-discovery on next lookup. */
    void clearForTesting() {
        providers.clear();
        discovered = false;
    }
}
