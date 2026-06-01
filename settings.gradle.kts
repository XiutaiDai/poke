pluginManagement {
    repositories {
        // Original repos first (for full coverage), Aliyun mirrors as fallback for speed
        google()
        mavenCentral()
        gradlePluginPortal()

        maven(url = "https://maven.aliyun.com/repository/google")
        maven(url = "https://maven.aliyun.com/repository/gradle-plugin")
        maven(url = "https://maven.aliyun.com/repository/public")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Original repos first for full coverage, Aliyun mirrors as fallback
        google()
        mavenCentral()

        maven(url = "https://maven.aliyun.com/repository/google")
        maven(url = "https://maven.aliyun.com/repository/public")
    }
}

rootProject.name = "PokeQuiz"
include(":app")