plugins {
    java
    application
}

dependencies {
    implementation(project(":core"))
    implementation(project(":modules-legit"))
    implementation(project(":modules-ghost"))
    implementation(project(":modules-anarchy-bedrock"))
    implementation(project(":modules-anarchy-java"))
    implementation(project(":modules-modern-bedrock"))
    implementation(project(":modules-modern-java"))
    implementation(project(":platform-java"))
    implementation(project(":platform-bedrock"))
}

application {
    mainClass.set("io.sakura.subseries.selftest.SelfTest")
}
