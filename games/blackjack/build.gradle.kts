plugins {
    id("io.github.nxckywhxte.card.game.engine.java-conventions")
    id("io.github.nxckywhxte.card.game.engine.architecture-guard")
}

dependencies {
    implementation(project(":core-api"))
    implementation(project(":engine-runtime"))
    implementation(project(":rules-support"))

    testImplementation(project(":testing-kit"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}