pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases/") { name = "KikuGie Releases" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.7"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// One node per release jar. Each node compiles against the oldest game version of its
// range; the range itself lives in versions/<node>/gradle.properties.
stonecutter {
    create(rootProject) {
        versions("1.21", "1.21.2", "1.21.5", "1.21.6", "1.21.9", "1.21.11", "26.1", "26.2", "26.3", "26.4")
        vcsVersion = "26.4"
    }
}

rootProject.name = "BedrockPlayerModel"
