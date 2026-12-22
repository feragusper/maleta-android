pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "maleta-android"

include(":app")
include(":features:detail:data")
include(":features:detail:domain")
include(":features:detail:presentation")
include(":features:search:data")
include(":features:search:domain")
include(":features:search:presentation")
include(":libraries:cache")
include(":libraries:design")
include(":libraries:destination:data")
include(":libraries:destination:domain")
include(":libraries:navigation")
include(":libraries:network")
include(":libraries:outcome:domain")
include(":libraries:outcome:presentation")
include(":libraries:testing")
