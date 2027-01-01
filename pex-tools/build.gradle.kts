import java.awt.GraphicsEnvironment

description = "PEX Tools — Visualizer, Converter, Documentation Generator"

dependencies {
    implementation(project(":pex-base"))
}

tasks.withType<Test> {
    // GUI visualizer tests require a display: every one of them
    // constructs a JFrame and fails with HeadlessException in a
    // headless JVM. The CI ubuntu jobs run under Xvfb (DISPLAY=:99 —
    // .github/workflows/ci.yml), so the full suite runs there; this
    // exclude remains the fallback for display-less environments.
    // (Silently excluding them cuts the module's LINE coverage from
    // ~85 % to ~31 % and fails the coverage gate — don't remove the
    // Xvfb step without re-calibrating the floor.)
    if (System.getenv("CI") == "true" && GraphicsEnvironment.isHeadless()) {
        exclude("**/visualizer/**")
    }
}
