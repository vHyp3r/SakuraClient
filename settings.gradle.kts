pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("fabric-loom") version "1.12.1"
    }
}

rootProject.name = "sakura-subseries"

include(
    "core",
    "modules-legit",
    "modules-ghost",
    "modules-anarchy-bedrock",
    "modules-anarchy-java",
    "modules-modern-bedrock",
    "modules-modern-java",
    "platform-java",
    "platform-bedrock",
)
