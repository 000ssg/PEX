// PEX Demos — usage examples and scenario demonstrations
// Excluded from Maven publish lifecycle; for reference only.

val javaRelease = "25"
val slf4jVersion = "2.0.16"

plugins { `java-library` }

group = "ssg"
version = rootProject.version

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("--enable-preview")
}

tasks.withType<JavaCompile> {
    options.release.set(javaRelease.toInt())
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs("--enable-preview")
}

// Publishing exclusion lives in the root build.gradle.kts (the publish loop
// skips this module).

dependencies {
    // PEX modules
    api(project(":pex-base"))
    api(project(":pex-arithmetics"))
    api(project(":pex-converter"))
    api(project(":pex-sql:pex-sql-core"))
    api(project(":pex-sql:pex-sql-olap"))
    api(project(":pex-sql:pex-sql-dialects"))
    api(project(":pex-sql:pex-sql-dialect-oracle"))
    api(project(":pex-sql:pex-sql-dialect-mssql"))
    api(project(":pex-sql:pex-sql-dialect-mysql"))
    api(project(":pex-sql:pex-sql-dialect-postgresql"))
    api(project(":pex-sql:pex-sql-engines"))
    api(project(":pex-sql:pex-sql-streaming"))
    api(project(":pex-nosql:pex-nosql-core"))
    api(project(":pex-nosql:pex-nosql-dialects"))
    api(project(":pex-nosql:pex-nosql-dialect-mongodb"))
    api(project(":pex-nosql:pex-nosql-dialect-cassandra"))
    api(project(":pex-tools"))

    // Logging
    implementation("org.slf4j:slf4j-api:$slf4jVersion")
    implementation("org.slf4j:slf4j-simple:$slf4jVersion")
}

tasks.register<JavaExec>("runAllDemos") {
    description = "Run all PEX demos"
    group = "verification"
    mainClass = "ssg.pex.demo.DemoRunner"
    classpath = sourceSets["main"].runtimeClasspath
}
