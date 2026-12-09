plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4"

tasks.register("releaseAll") {
    group = "build"
    description = "Builds every supported Minecraft target and collects the jars in build/release."
    dependsOn(stonecutter.tasks.named("collectJar"))
}
