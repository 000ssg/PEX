description = "MSSQL / Transact-SQL dialect (TOP, CROSS APPLY, ...). Pluggable SqlDialect implementation; available when this module is on the classpath."

dependencies {
    implementation(project(":pex-sql:pex-sql-core"))
    implementation(project(":pex-sql:pex-sql-dialects"))
    implementation(project(":pex-base"))
}
