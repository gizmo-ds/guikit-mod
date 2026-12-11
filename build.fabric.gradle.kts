plugins {
    id("dev.kikugie.loom-back-compat")
    id("guikit.platform-convention")
}

repositories {
    maven("https://maven.terraformersmc.com/") {
        name = "TerraformersMC"
        content { includeModule("com.terraformersmc", "modmenu") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.loader"]}")

    val modMenu = "com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}"
    modCompileOnly(modMenu) { isTransitive = false }
    modLocalRuntime(modMenu) { isTransitive = false }

    if (sc.current.parsed < "26.1") {
        val parchmentVersion = sc.properties["minecraft.parchment"]
        @Suppress("UnstableApiUsage")
        mappings(loom.layered {
            officialMojangMappings()
            parchment("org.parchmentmc.data:parchment-${sc.current.version}:$parchmentVersion@zip")
        })

        // Dependency remapping removes Mod Menu's nested Fabric API modules.
        val fabricApiVersion = sc.properties["deps.fabric_api"]
        val resourceLoader = if (sc.current.parsed < "1.21.9") "v0" else "v1"
        for (module in listOf(
            "fabric-resource-loader-$resourceLoader",
            "fabric-screen-api-v1",
            "fabric-key-binding-api-v1",
            "fabric-lifecycle-events-v1",
        )) {
            modLocalRuntime(fabricApi.module(module, fabricApiVersion))
        }
    }
}

loom {
    runConfigs.removeIf { it.name == "server" }
    runConfigs.configureEach {
        runDirectory = layout.projectDirectory.dir("runs/$name")
        preferGradleTask = true
        generateRunConfig = true
    }

    mods {
        create(sc.properties["mod.id"]) { sourceSet(sourceSets.main.get()) }
    }
}

if (sc.current.parsed < "26.1") {
    val shadowJar = tasks.named<Jar>("shadowJar")
    val remapJar = tasks.named<AbstractArchiveTask>("remapJar") {
        setProperty("inputFile", shadowJar.flatMap { it.archiveFile })
    }
    publishMods.file.set(remapJar.flatMap { it.archiveFile })
}
