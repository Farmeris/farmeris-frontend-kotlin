pluginManagement {
    repositories {
        google()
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

rootProject.name = "farmeris"
include(":app")
include(":core:common")
include(":feature:auth")
include(":feature:products")
include(":feature:maps")
include(":feature:userprofile")
include(":feature:admin")
