rootProject.name = "card-game-engine"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

include(
    "core-api",
    "engine-runtime",
    "rules-support",
    "testing-kit",
    "games:blackjack",
    "games:uno",
    "games:durak"
)