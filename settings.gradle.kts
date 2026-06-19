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
        maven { url = uri("https://repo.vosk.ai/repository/maven/") }
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MemoryOS"
include(":app")
