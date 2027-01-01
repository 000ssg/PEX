description = "Special storage engines (columnar, time-series, full-text, spatial) as pluggable SqlDialect implementations; available when this module is on the classpath."

dependencies {
    implementation(project(":pex-sql:pex-sql-core"))
    implementation(project(":pex-sql:pex-sql-dialects"))
    implementation(project(":pex-base"))
}
