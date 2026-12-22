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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "UniversalTracker"

include(":app")

include(":core:model")
include(":core:ui")
include(":core:database")
include(":core:backup")
include(":core:network")
include(":core:security")

include(":feature:auth")
include(":feature:dashboard")
include(":feature:tasks")
include(":feature:expenses")
include(":feature:habits")
include(":feature:goals")
include(":feature:notes")
include(":feature:settings")
