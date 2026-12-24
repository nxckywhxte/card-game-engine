plugins {
    `kotlin-dsl`
}

group = "io.github.nxckywhxte.card.game.engine"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

gradlePlugin {
    plugins {
        register("javaConventions") {
            id = "io.github.nxckywhxte.card.game.engine.java-conventions"
            implementationClass = "io.github.nxckywhxte.card.game.engine.buildlogic.JavaConventionsPlugin"
        }
        register("architectureGuard") {
            id = "io.github.nxckywhxte.card.game.engine.architecture-guard"
            implementationClass = "io.github.nxckywhxte.card.game.engine.buildlogic.ArchitectureGuardPlugin"
        }
    }
}