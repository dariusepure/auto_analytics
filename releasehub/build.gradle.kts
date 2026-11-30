plugins {
    id("java-library")
    id("application")
}

group = "com.dariusepure"
version = "1.0.0" // Independent version for ReleaseHub tool

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

application {
    mainClass.set("com.dariusepure.releasehub.ReleaseManagerApp")
}

dependencies {
    // Include JAR files wherever placed in releasehub module (root libs/ or package libs/)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(fileTree(mapOf("dir" to "src/main/java/com/dariusepure/releasehub/libs", "include" to listOf("*.jar"))))
}

tasks.register<Jar>("fatJar") {
    group = "build"
    description = "Creates a standalone executable JAR containing all dependencies"
    archiveBaseName.set("ReleaseHub")
    archiveVersion.set("1.0.0")
    archiveClassifier.set("standalone")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes["Main-Class"] = "com.dariusepure.releasehub.ReleaseManagerApp"
        attributes["Implementation-Title"] = "ReleaseHub"
        attributes["Implementation-Version"] = "1.0.0"
    }

    val dependencies = configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }
    from(dependencies)
    with(tasks.jar.get())
}
