description = "PEX All — Integration tests"

description = "PEX All — Integration tests"

dependencies {
    implementation(project(":pex-base"))
    implementation(project(":pex-arithmetics"))
    implementation(project(":pex-converter"))
    implementation(project(":pex-sql:pex-sql-core"))
    implementation(project(":pex-sql:pex-sql-olap"))
    implementation(project(":pex-sql:pex-sql-streaming"))
    implementation(project(":pex-sql:pex-sql-dialects"))
    implementation(project(":pex-sql:pex-sql-dialect-oracle"))
    implementation(project(":pex-sql:pex-sql-dialect-mssql"))
    implementation(project(":pex-sql:pex-sql-dialect-mysql"))
    implementation(project(":pex-sql:pex-sql-dialect-postgresql"))
    implementation(project(":pex-sql:pex-sql-engines"))
    implementation(project(":pex-nosql:pex-nosql-core"))
    implementation(project(":pex-nosql:pex-nosql-dialects"))
    implementation(project(":pex-nosql:pex-nosql-dialect-mongodb"))
    implementation(project(":pex-nosql:pex-nosql-dialect-cassandra"))
}
