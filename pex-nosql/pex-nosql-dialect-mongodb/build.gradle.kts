description = "MongoDB document dialect (fluent query/update/pipeline API). Pluggable NoSqlDialectProvider implementation; available when this module is on the classpath."

dependencies {
    implementation(project(":pex-nosql:pex-nosql-core"))
    implementation(project(":pex-nosql:pex-nosql-dialects"))
    implementation(project(":pex-base"))
}
