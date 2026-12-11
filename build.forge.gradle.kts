import net.neoforged.moddevgradle.legacyforge.tasks.RemapJar

plugins {
    id("net.neoforged.moddev.legacyforge")
    id("guikit.platform-convention")
}

val forgeVersion = "${stonecutter.current.version}-${stonecutter.properties["deps.loader"]}"
val modId = stonecutter.properties["mod.id"]

legacyForge {
    version = forgeVersion

    parchment {
        minecraftVersion = stonecutter.current.version
        mappingsVersion = stonecutter.properties["minecraft.parchment"]
    }

    runs {
        register("client") {
            client()
            gameDirectory = layout.projectDirectory.dir("runs/client")
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

val refmap: Provider<RegularFile> = mixin.add(sourceSets.main.get(), "guikit.refmap.json")
mixin.config("guikit.mixins.json")

dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")

    // ModDev adds the refmap to the JAR, but runClient loads unpacked classes.
    val client = legacyForge.runs.getByName("client")
    client.additionalRuntimeClasspathConfiguration.extendsFrom(configurations.getByName("shadowCommon"))
    add(client.additionalRuntimeClasspathConfiguration.name, files(refmap.map { it.asFile.parentFile }))
}

tasks.jar {
    manifest.attributes("MixinConfigs" to "guikit.mixins.json")
}

val shadowJar = tasks.named<Jar>("shadowJar")
val reobfJar = tasks.named<RemapJar>("reobfJar") {
    input.set(shadowJar.flatMap { it.archiveFile })
}
publishMods.file.set(reobfJar.flatMap { it.archiveFile })
