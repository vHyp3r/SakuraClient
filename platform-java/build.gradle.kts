// This project is a loader shape, not a finished Fabric mod.
//
// To turn it into a real mod, add the Fabric Loom plugin and the Minecraft dependency here:
//
//   plugins { id("fabric-loom") version "1.9-SNAPSHOT" }
//   dependencies {
//       minecraft("com.mojang:minecraft:1.21.4")
//       mappings("net.fabricmc:yarn:1.21.4+build.8:v2")
//       modImplementation("net.fabricmc:fabric-loader:0.16.9")
//       modImplementation("net.fabricmc.fabric-api:fabric-api:0.110.0+1.21.4")
//   }
//
// Then replace the javac compile in build.sh with ./gradlew build. The bridge class in
// src/main/java/io/sakura/subseries/platform/java/JavaBridge.java is the only file that needs
// the Minecraft classpath.

plugins {
    java
}

dependencies {
    api(project(":core"))
}
