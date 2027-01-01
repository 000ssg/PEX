package ssg.pex.nosql.dialects;

/**
 * Supported NoSQL dialect types.
 */
public enum NoSqlDialect {
    /**
     * Default document dialect — always available. Backed by the pex-nosql-core
     * in-memory document store, driven through its collection API (the NoSQL
     * analog of the ANSI SQL default dialect in pex-sql-dialects).
     */
    CORE,
    /** MongoDB document-oriented API. */
    MONGODB,
    /** Apache Cassandra wide-column CQL API. */
    CASSANDRA
}
