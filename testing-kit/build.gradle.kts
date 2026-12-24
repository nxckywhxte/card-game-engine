plugins {
    id("io.github.nxckywhxte.card.game.engine.java-conventions")
    id("io.github.nxckywhxte.card.game.engine.architecture-guard")
}

dependencies {
    implementation(project(":core-api"))
    implementation(project(":engine-runtime"))
    implementation(project(":rules-support"))

    implementation(platform(libs.junit.bom))
    implementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}