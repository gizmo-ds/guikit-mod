@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        maven("https://maven.kikugie.dev/releases") {
            name = "KikuGie Releases"
            content { includeGroupByRegex("dev\\.kikugie(\\..+)?") }
        }
        maven("https://maven2.fabricmc.net/") {
            name = "FabricMC"
            content { includeGroupByRegex("net\\.fabricmc(\\..+)?") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version providers.gradleProperty("stonecutter")
    id("dev.kikugie.loom-back-compat") version providers.gradleProperty("loom-back-compat")
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "guikit"

val minecraftVersions = stonecutter.properties.raw("minecraft").asMap()

stonecutter {
    create(rootProject) {
        for ((minecraft, target) in minecraftVersions) {
            val loaders = target.asMap().getValue("loaders").to<List<String>>()
            for (loader in loaders) {
                version("$minecraft-$loader", minecraft).buildscript("build.$loader.gradle.kts")
            }
        }
        vcsVersion = "26.3-fabric"
    }
}

includeBuild("build-logic")

// Loom Back Compat reads the version from project extras before the build scripts run.
run {
    val loomVersion = stonecutter.properties["loomx.loom_version"]
    gradle.lifecycle.beforeProject {
        if (name.endsWith("-fabric")) extra["loomx.loom_version"] = loomVersion
    }
}
