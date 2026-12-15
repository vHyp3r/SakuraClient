import org.gradle.api.JavaVersion
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure

plugins {
    id("fabric-loom") version "1.12.1"
    id("java-library")
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
}

val modId = "sakura-subseries"
val modName = "Sakura SubSeries"
val modVersion = "0.1.0"
val minecraftVersion = "1.21.4"

val yarnMappings = "net.fabricmc:yarn:1.21.4+build.8:v2"
val fabricApiVersion = "0.119.4+1.21.4"

dependencies {
    minecraft("com.mojang:minecraft:${minecraftVersion}")
    mappings(yarnMappings)
    modImplementation("net.fabricmc:fabric-loader:0.19.2")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${fabricApiVersion}")

    // Compile against core and module catalogs.
    implementation(project(":core"))
    implementation(project(":modules-legit"))
    implementation(project(":modules-ghost"))
    implementation(project(":modules-anarchy-bedrock"))
    implementation(project(":modules-anarchy-java"))
    implementation(project(":modules-modern-bedrock"))
    implementation(project(":modules-modern-java"))
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-serial"))
}

tasks.processResources {
    inputs.property("version", modVersion)
    filesMatching("fabric.mod.json") {
        expand("version" to modVersion)
    }
}

tasks.named("build").configure {
    doLast {
        println("Mod jar: build/libs/" + project.name + "-" + modVersion + ".jar")
    }
}
