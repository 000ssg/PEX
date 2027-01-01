description = "Cross-dialect integration tests for the NoSQL dialect modules (MongoDB, Cassandra, default core dialect). Test-only module: no main code, empty jar by design, excluded from the publish lifecycle."

dependencies {
    implementation(project(":pex-nosql:pex-nosql-core"))
    implementation(project(":pex-nosql:pex-nosql-dialects"))
    implementation(project(":pex-nosql:pex-nosql-dialect-mongodb"))
    implementation(project(":pex-nosql:pex-nosql-dialect-cassandra"))
}
