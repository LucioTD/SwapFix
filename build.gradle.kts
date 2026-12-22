plugins {
    java
}

group = "io.github.luciotd"
version = "1.0.0"

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    mavenCentral()
}

// Stand-ins for Paper internals: compiled against, never shipped.
val stubs: SourceSet by sourceSets.creating

dependencies {
    // Oldest affected version. Linking against it keeps one jar working on everything newer.
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly(stubs.output)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 21 // 1.21.4 to 1.21.11 run on Java 21, 26.x runs on 25
}

tasks.compileJava {
    options.compilerArgs.addAll(listOf("-g:none", "-Xlint:all"))
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filesMatching("plugin.yml") { expand(props) }
}

tasks.jar {
    // Tells Paper the jar needs no remapping, so it skips that step and stores no second copy
    // of the plugin in plugins/.paper-remapped.
    manifest.attributes("paperweight-mappings-namespace" to "mojang")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
