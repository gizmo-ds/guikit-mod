plugins {
    id("dev.kikugie.stonecutter")
    alias(libs.plugins.neoforged.moddev) apply false
    alias(libs.plugins.neoforged.legacyforge) apply false
}

stonecutter active file("versions/current")

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties.tags(version, loader)
    constants.match(loader, "fabric", "neoforge", "forge")
}

tasks.register("buildAll") {
    group = "build"
    description = "Builds GUIKit for every Minecraft and loader combination."
    dependsOn(stonecutter.tasks.names("build"))
}
