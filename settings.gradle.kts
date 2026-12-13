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
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2") {
            content {
                includeGroup("com.google.code.findbugs")
            }
        }
        mavenCentral()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        maven("https://raw.githubusercontent.com/guardianproject/gpmaven/master")
    }
}

rootProject.name = "AdShield"
include(":app")
