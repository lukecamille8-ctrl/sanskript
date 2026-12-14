pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Sanskript"
include(
    ":app",
    ":ime",
    ":keyboard-view",
    ":keyboard-layouts",
    ":actions",
    ":engine-text",
    ":engine-lang",
    ":engine-math",
    ":spanel",
    ":symbols",
    ":clipboard",
    ":theme",
    ":feedback",
    ":data",
    ":network",
    ":auth",
    ":sync",
    ":a11y",
    ":tools",
    ":benchmark",
    ":testing",
    ":lint-rules"
)
