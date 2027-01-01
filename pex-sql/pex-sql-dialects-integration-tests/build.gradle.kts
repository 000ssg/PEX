description = "Cross-dialect integration tests (feature compliance, real-world scenarios, pluggability/discovery). Test-only module: no main code, excluded from the publish lifecycle."

dependencies {
    implementation(project(":pex-sql:pex-sql-core"))
    implementation(project(":pex-sql:pex-sql-dialects"))
    implementation(project(":pex-sql:pex-sql-dialect-oracle"))
    implementation(project(":pex-sql:pex-sql-dialect-mssql"))
    implementation(project(":pex-sql:pex-sql-dialect-mysql"))
    implementation(project(":pex-sql:pex-sql-dialect-postgresql"))
    implementation(project(":pex-sql:pex-sql-engines"))
    implementation(project(":pex-base"))
}
