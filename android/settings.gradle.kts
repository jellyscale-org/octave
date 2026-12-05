pluginManagement {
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

rootProject.name = "octave"
include(":app-tv")
include(":app-tv:baselineprofile")
include(":catalog")
include(":contract")
include(":design")
include(":playback")
include(":player")
include(":session")
