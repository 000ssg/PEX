package ssg.pex.sql.dialects;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime registry of discovered {@link SqlDialect} implementations.
 *
 * <p>Populated via {@link ServiceLoader}: one entry per dialect jar on the
 * classpath. Discovery is idempotent and lazy — the first lookup triggers
 * it. Tests may override entries or clear the registry for isolation
 * (see {@link #registerForTesting(SqlDialect)} / {@link #clearForTesting()}).
 */
public final class SqlDialectRegistry {

    private static final SqlDialectRegistry INSTANCE = new SqlDialectRegistry();

    private final Map<DialectDatabase.DialectType, SqlDialect> dialects = new ConcurrentHashMap<>();
    private volatile boolean discovered;

    private SqlDialectRegistry() {}

    public static SqlDialectRegistry instance() {
        return INSTANCE;
    }

    /** Discovers all {@code SqlDialect} implementations on the classpath (idempotent). */
    public synchronized void discover() {
        if (discovered) return;
        for (SqlDialect d : ServiceLoader.load(SqlDialect.class)) {
            dialects.putIfAbsent(d.type(), d);
        }
        discovered = true;
    }

    /**
     * Resolves the dialect for the given type, discovering if needed.
     *
     * @throws IllegalStateException if no dialect of that type is on the classpath
     */
    public SqlDialect dialect(DialectDatabase.DialectType type) {
        discover();
        SqlDialect d = dialects.get(type);
        if (d == null) {
            throw new IllegalStateException(
                "No SqlDialect registered for " + type
                    + " — add the matching module to the classpath "
                    + "(e.g. pex-sql-dialect-oracle for ORACLE, pex-sql-engines for engines)");
        }
        return d;
    }

    /** Whether a dialect of the given type is on the classpath. */
    public boolean has(DialectDatabase.DialectType type) {
        discover();
        return dialects.containsKey(type);
    }

    /** All currently available dialects. */
    public Collection<SqlDialect> all() {
        discover();
        return List.copyOf(dialects.values());
    }

    /** Types of all currently available dialects. */
    public Set<DialectDatabase.DialectType> available() {
        discover();
        return Set.copyOf(dialects.keySet());
    }

    /** Test hook: override/insert a dialect without ServiceLoader discovery. */
    void registerForTesting(SqlDialect d) {
        dialects.put(d.type(), d);
    }

    /** Test hook: clear all entries and force re-discovery on next lookup. */
    void clearForTesting() {
        dialects.clear();
        discovered = false;
    }
}
