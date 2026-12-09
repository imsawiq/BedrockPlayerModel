import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.task.RemapJarTask

plugins {
    `java-library`
    id("net.fabricmc.fabric-loom-remap") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
}

// Minecraft ships unobfuscated from 26.1 on, so those targets need no remapping.
val isUnobfuscated = sc.current.parsed >= "26.1"
pluginManager.apply(if (isUnobfuscated) "net.fabricmc.fabric-loom" else "net.fabricmc.fabric-loom-remap")
val loom = extensions.getByType<LoomGradleExtensionAPI>()

val modId = property("mod.id").toString()
val javaVersion = if (isUnobfuscated) 25 else 21
val minecraftLabel = property("mc.label").toString()

group = property("mod.group").toString()
version = "${property("mod.version")}+mc$minecraftLabel"

base {
    archivesName = modId
}

dependencies {
    add("minecraft", "com.mojang:minecraft:${sc.current.version}")
    if (!isUnobfuscated) {
        add("mappings", loom.officialMojangMappings())
    }

    val modConfiguration = if (isUnobfuscated) "implementation" else "modImplementation"
    add(modConfiguration, "net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    add(modConfiguration, "net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
}

loom.runConfigs.all {
    runDirectory = rootProject.file("run")
}

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion
}

tasks.processResources {
    val expansions = mapOf(
        "version" to project.version.toString(),
        "minecraft" to project.property("mc.predicate").toString(),
        "loader" to project.property("deps.fabric_loader_min").toString(),
        "java" to javaVersion.toString(),
    )
    inputs.properties(expansions)
    filteringCharset = "UTF-8"
    filesMatching("fabric.mod.json") {
        expand(expansions)
    }
}

// Mod Menu is optional at runtime; its two API interfaces are compiled from a local copy
// so no per-version Mod Menu build is needed. The copy must never end up in our jar.
listOf("jar", "sourcesJar").forEach { name ->
    tasks.named<Jar>(name) {
        exclude("com/terraformersmc/**")
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE.txt")) {
        rename { "LICENSE_$modId" }
    }
}

val productionJar = if (isUnobfuscated) tasks.named<Jar>("jar") else tasks.named<RemapJarTask>("remapJar")

tasks.register<Copy>("collectJar") {
    group = "build"
    description = "Copies this target's release jar into build/release at the project root."
    from(productionJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("release"))
}
