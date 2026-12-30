import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.testing.Test

plugins {
    `java-library`
    // The jacoco plugin on the root project puts the plugin classes on the
    // classpath for the subproject configuration below.
    id("jacoco")
}

// Centralize version constants from gradle.properties (using non-deprecated API for Gradle 9.x)
val pexVersion = property("pexVersion") as String
val junitVersion = property("junitVersion") as String
val junitPlatformVersion = property("junitPlatformVersion") as String
val mockitoVersion = property("mockitoVersion") as String
val assertjVersion = property("assertjVersion") as String
val slf4jVersion = property("slf4jVersion") as String

group = "ssg"
version = pexVersion

subprojects {
    apply(plugin = "java-library")

    group = "ssg"
    version = rootProject.version

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.compilerArgs.add("--enable-preview")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
        jvmArgs("--enable-preview")
        // Disable parallel test execution
        maxParallelForks = 1
        dependsOn(tasks.named("jar"))
    }

    repositories {
        mavenLocal()
        mavenCentral()
    }

    dependencies {
        "implementation"("org.slf4j:slf4j-api:$slf4jVersion")
        "testImplementation"("org.slf4j:slf4j-simple:$slf4jVersion")
        "testImplementation"("org.junit.jupiter:junit-jupiter:$junitVersion")
        "testImplementation"("org.mockito:mockito-core:$mockitoVersion")
        "testImplementation"("org.mockito:mockito-junit-jupiter:$mockitoVersion")
        "testImplementation"("org.assertj:assertj-core:$assertjVersion")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher:$junitPlatformVersion")
    }
}


// ── JaCoCo coverage (unify_0_2_0 Phase 3 — lego-flow pattern) ────────
// The standard plugin attaches ONLY with -PenableCoverage=true (CI coverage
// runs + local measurement), so normal builds pay zero instrumentation cost.
// Local:  ./gradlew test -PenableCoverage=true jacocoTestReport jacocoCoverageGate
val enableCoverage = findProperty("enableCoverage")?.toString() == "true"

val coverageParentProjects = setOf("pex-sql", "pex-nosql")

if (enableCoverage) {
    subprojects.forEach { subproject ->
        if (subproject.name in coverageParentProjects) return@forEach
        subproject.apply(plugin = "jacoco")
        subproject.extensions.configure<org.gradle.testing.jacoco.plugins.JacocoPluginExtension> {
            toolVersion = "0.8.14"
        }
        subproject.tasks.withType<Test> {
            configure<org.gradle.testing.jacoco.plugins.JacocoTaskExtension> {
                includes = listOf("ssg.pex.*")
                excludes = listOf("*.demo.*", "*.examples.*")
            }
        }
        subproject.tasks.withType<org.gradle.testing.jacoco.tasks.JacocoReport> {
            reports.xml.required = true
            classDirectories.setFrom(
                subproject.fileTree(subproject.layout.buildDirectory.dir("classes/java/main")) {
                    exclude("**/demo/**", "**/examples/**")
                }
            )
        }
    }
}

// Per-module LINE coverage floors. 80 % default; modules below 80 % in the
// unify_0_2_0 baseline get a ratcheted baseline floor (next lower 5 % step)
// that leaves room to climb toward the 80 % uniform target. Raise an entry
// here once the module's coverage climbs. Override any floor:
// -PcoverageFloorOverride=0.90
// Baseline (2026-12-30, JaCoCo 0.8.14, JDK 25): modules measured below 80 %
// get a ratcheted floor at the next lower 5 % step (room to climb); the rest
// ride the 80 % default. The Phase 4B dialect split (per-dialect modules)
// re-baselined the dialect modules on 2026-12-31 — per-module reports no
// longer count tests that run in another module (compliance suites moved to
// the dialects-integration-tests modules), so split modules start lower.
// History: doc/plans/coverage/WIP_COVERAGE.md.
val coverageFloors: Map<String, Double> = mapOf(
    "pex-arithmetics" to 0.40,                  // baseline 44.98 %
    "pex-converter" to 0.75,                    // baseline 77.22 %
    "pex-sql/pex-sql-olap" to 0.75,             // baseline 77.36 %
    "pex-sql/pex-sql-dialect-mssql" to 0.65,    // split baseline 66.08 %
    "pex-sql/pex-sql-dialect-oracle" to 0.65,   // split baseline 67.89 %
    "pex-nosql/pex-nosql-dialect-mongodb" to 0.60  // split baseline 60.87 %
)
// Aggregate ratcheted at the baseline (79.97 % after moving the Pex.java demo
// class to pex-demos); raise to 0.80 once Phase 4 lifts module coverage.
val coverageAggregateFloor = 0.75
val coverageFloorOverride = findProperty("coverageFloorOverride")?.toString()?.toDoubleOrNull()

tasks.register("jacocoCoverageGate") {
    group = "verification"
    description = "Fail if any module's line coverage is below its per-module floor"
    if (enableCoverage) {
        dependsOn(subprojects.filter { it.name !in coverageParentProjects }.map { it.tasks.named("jacocoTestReport") })
    }
    doLast {
        val lineCounter = Regex("<counter type=\"LINE\" missed=\"(\\d+)\" covered=\"(\\d+)\"")
        var totalM = 0L
        var totalC = 0L
        var analyzed = 0
        val failures = mutableListOf<String>()
        // Out of scope: pex-demos (demo apps, excluded from instrumentation).
        // pex-integration-tests carries no main code — its 0/0 report is
        // skipped by the missed+covered check below.
        val outOfScope = setOf("pex-demos")
        val missing = mutableListOf<String>()
        logger.lifecycle("Per-module line coverage (floors; 80 % default, baseline floors in coverageFloors):")
        subprojects.filter { it.name !in coverageParentProjects }.sortedBy { it.path }.forEach { p ->
            if (p.name in outOfScope) return@forEach
            val xml = p.layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml").get().asFile
            if (!xml.exists()) {
                missing.add(p.path)
                logger.lifecycle("${p.path.padEnd(40)}  NO REPORT — exec data missing")
                return@forEach
            }
            // the LAST LINE counter in the document is the root (module total)
            var root: MatchResult? = null
            for (m in lineCounter.findAll(xml.readText())) root = m
            if (root == null) return@forEach
            val missed = root.groupValues[1].toLong()
            val covered = root.groupValues[2].toLong()
            if (missed + covered == 0L) return@forEach
            val rate = covered.toDouble() / (missed + covered)
            val relDir = rootProject.projectDir.toPath().relativize(p.projectDir.toPath()).toString().replace('\\', '/')
            val floor = coverageFloorOverride ?: (coverageFloors[relDir] ?: 0.80)
            totalM += missed
            totalC += covered
            analyzed++
            val ok = rate + 1e-9 >= floor
            if (!ok) failures.add("${p.path} (${String.format("%.1f", rate * 100)} % < floor ${String.format("%.0f", floor * 100)} %)")
            logger.lifecycle("${p.path.padEnd(40)}  ${String.format("%6.1f", rate * 100)} %   floor ${String.format("%3.0f", floor * 100)} %   ${if (ok) "ok" else "BELOW"}")
        }
        val inScope = subprojects.filter { it.name !in coverageParentProjects && it.name !in outOfScope }.size
        val aggRate = if (totalM + totalC > 0) totalC.toDouble() / (totalM + totalC) else 0.0
        val aggFloor = coverageFloorOverride ?: coverageAggregateFloor
        logger.lifecycle("${"AGGREGATE (${analyzed} of $inScope modules)".padEnd(40)}  ${String.format("%6.1f", aggRate * 100)} %   floor ${String.format("%3.0f", aggFloor * 100)} %   ${if (aggRate + 1e-9 >= aggFloor) "ok" else "BELOW"}")
        if (analyzed == 0) throw GradleException("coverage-gate: no module reports found — run with -PenableCoverage=true and exec files in place")
        if (missing.isNotEmpty()) {
            throw GradleException("coverage-gate: exec data missing for ${missing.size} module(s): " + missing.joinToString(", "))
        }
        if (failures.isNotEmpty() || aggRate + 1e-9 < aggFloor) {
            throw GradleException("coverage gate failed: " + failures.joinToString("; ") + if (aggRate + 1e-9 < aggFloor) " aggregate ${String.format("%.1f", aggRate * 100)} % < ${String.format("%.0f", aggFloor * 100)} %" else "")
        }
        logger.lifecycle("coverage-gate: PASS")
    }
}

// ── Maven Publish — for publishing to local repo or GitHub Packages ──
val parentAggregatorProjects = setOf("pex-sql", "pex-nosql")

// Non-published modules: built and tested in the reactor, but never deployed
// to GitHub Packages. pex-demos = usage examples; pex-integration-tests = cross-module
// integration tests (its jar is empty by design — no main code).
val nonPublishedProjects = setOf("pex-demos", "pex-integration-tests", "pex-sql-dialects-integration-tests", "pex-nosql-dialects-integration-tests")

subprojects.forEach { subproject ->
    if (subproject.name in nonPublishedProjects) return@forEach
    subproject.plugins.apply("maven-publish")
    
    subproject.configure<PublishingExtension> {
        publications.create("maven", MavenPublication::class.java) {
            // For parent aggregator projects, publish as POM
            if (subproject.name in parentAggregatorProjects) {
                pom {
                    packaging = "pom"
                }
            } else {
                from(subproject.components.getByName("java"))
            }
            
            groupId = subproject.group.toString()
            artifactId = subproject.name
            version = subproject.version.toString()
            
            pom {
                name.set(subproject.name)
                description.set(subproject.description ?: "PEX ${subproject.name} module")
                url.set("https://github.com/000ssg/PEX")
                
                licenses {
                    license {
                        name.set("MIT")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                developers {
                    developer {
                        id.set("000ssg")
                        name.set("Sergey Sidorov")
                    }
                }
                scm {
                    connection.set("scm:git:git@github.com:000ssg/PEX.git")
                    developerConnection.set("scm:git:git@github.com:000ssg/PEX.git")
                    url.set("https://github.com/000ssg/PEX")
                }
            }
        }
        
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/000ssg/PEX")
                credentials {
                    username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_ACTOR") ?: "000ssg"
                    password = project.findProperty("gpr.key") as String? ?: System.getenv("PACKAGE_PAT") ?: System.getenv("GITHUB_TOKEN")
                }
            }
        }
    }
}
