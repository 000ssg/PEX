rootProject.name = "pex"

// Top-level flat modules
include("pex-base")
include("pex-arithmetics")
include("pex-converter")
include("pex-tools")
include("pex-integration-tests")

// Parent aggregator projects (Maven pom-style)
include(":pex-sql")
include(":pex-nosql")

// Nested sub-modules (children of parent aggregators)
include("pex-sql:pex-sql-core")
include("pex-sql:pex-sql-olap")
include("pex-sql:pex-sql-streaming")
include("pex-sql:pex-sql-dialects")

include("pex-sql:pex-sql-dialect-oracle")
include("pex-sql:pex-sql-dialect-mssql")
include("pex-sql:pex-sql-dialect-mysql")
include("pex-sql:pex-sql-dialect-postgresql")
include("pex-sql:pex-sql-engines")
include("pex-sql:pex-sql-dialects-integration-tests")

include("pex-nosql:pex-nosql-core")
include("pex-nosql:pex-nosql-dialects")

include("pex-nosql:pex-nosql-dialect-mongodb")
include("pex-nosql:pex-nosql-dialect-cassandra")
include("pex-nosql:pex-nosql-dialects-integration-tests")

// Demo module
include("pex-demos")
