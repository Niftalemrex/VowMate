import java.net.URI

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
        maven(url = URI("https://github.com/jitsi/jitsi-maven-repo/raw/master/releases"))

        maven(url = URI("https://packages.atlassian.com/maven-public/"))

    }
}

rootProject.name = "VowMate"
include(":app")
