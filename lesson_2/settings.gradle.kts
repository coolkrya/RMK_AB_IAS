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

rootProject.name = "lesson_2"
include(":app")
include(":qweqweqweqweqweqwwe")
include(":activitylifecycle")
include(":multiactivity")
include(":multiactivity2")
include(":intentfilter")
include(":toastapp")
include(":toastapp2")
include(":notificationapp")
include(":dialog")
include(":samostoytelnaya-rabota")
