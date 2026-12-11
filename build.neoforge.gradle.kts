plugins {
    id("net.neoforged.moddev")
    id("guikit.platform-convention")
    id("neoforge-mutex")
}

val neoForgeVersion = stonecutter.properties["deps.loader"]
val modId = stonecutter.properties["mod.id"]

neoForge {
    version = neoForgeVersion

    if (stonecutter.current.parsed < "26.1") {
        parchment {
            minecraftVersion = stonecutter.current.version
            mappingsVersion = stonecutter.properties["minecraft.parchment"]
        }
    }

    runs {
        register("client") {
            client()
            gameDirectory = layout.projectDirectory.dir("runs/client")
            // Legacy FML does not discover plain libraries on the development classpath.
            if (neoForge.versionCapabilities.legacyClasspath()) {
                additionalRuntimeClasspathConfiguration.extendsFrom(configurations.getByName("shadowCommon"))
            }
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}
