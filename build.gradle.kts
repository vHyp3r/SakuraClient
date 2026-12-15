plugins {
    java
}

allprojects {
    group = "io.sakura.subseries"
    version = "0.1.0"
}

subprojects {
    apply(plugin = "java-library")

    repositories {
        mavenCentral()
    }

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-serial"))
    }
}

// Notes
//
// Portable build (no Minecraft/Fabric deps): ./build.sh
//   Compiles core + 6 module catalogs + selftest only.
//   The platform projects are not included because they depend on Minecraft / Fabric classes.
//
// Fabric mod build (needs Gradle + Maven access to Minecraft & Fabric API jars):
//   cd platform-java && ../gradlew build
//   Uses fabric-loom 1.7-SNAPSHOT against Minecraft 1.21.4.
//
// The platform-java project is wired for Fabric 1.21.4:
//   build.gradle.kts : fabric-loom + Fabric API + language-kotlin
//   fabric.mod.json : mod metadata, client entrypoint
//   mixins           : MinecraftClientMixin, ClientPlayerInteractionManagerMixin
//   JavaBridge.java  : real 1.21.4 game calls (position, rotation, attack, inventory, etc.)
