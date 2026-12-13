import com.github.jengelman.gradle.plugins.shadow.ShadowBasePlugin
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.attributes.java.TargetJvmVersion
import tools.jackson.core.io.JsonStringEncoder

plugins {
    `java-library`
    `maven-publish`
    id("me.modmuss50.mod-publish-plugin")
}

// The full Shadow plugin would also register our custom shadowJar task.
pluginManager.apply(ShadowBasePlugin::class.java)

val sc = extensions.getByType<StonecutterBuildExtension>()
val minecraftVersion = sc.current.version
val modLoader = sc.current.project.substringAfterLast('-')
val modProperties = sc.properties

val javaVersion = when {
    sc.current.parsed >= "26.1" -> 25
    sc.current.parsed >= "1.20.5" -> 21
    else -> 17
}
val modId = modProperties["mod.id"]
val modName = modProperties["mod.name"]
val modVersion = modProperties["mod.version"]
val iconName = "${modId}_icon.png"

fun escapeString(value: String) = String(JsonStringEncoder.getInstance().quoteAsCharArray(value))
val escapedModName = escapeString(modName)

// Reapply the active Stonecutter version after changing mod.id or mod.name in YAML.
sc.swaps["mod_id"] = "\"${escapeString(modId)}\""
sc.swaps["mod_name"] = "\"$escapedModName\""

group = modProperties["mod.group"]
version = modVersion

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

base.archivesName = "$modId-${project.name}"

repositories {
    mavenCentral()
    val guilRepo = if (modProperties["deps.guil"].endsWith("-SNAPSHOT")) "snapshots" else "releases"
    maven("https://maven.aika.dev/$guilRepo/") {
        content { includeGroup("dev.aika.guil") }
    }
    if (sc.current.parsed < "26.1") {
        maven("https://maven.parchmentmc.org/") {
            content { includeGroup("org.parchmentmc.data") }
        }
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:${modProperties["deps.junit_bom"]}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion
}

tasks.withType<Jar>().configureEach {
    if (this is ShadowJar) return@configureEach

    from(rootProject.file("LICENSE-GUIL"))
    inputs.property("modId", modId)
    for (name in listOf("LICENSE", "NOTICE", "LICENSE.txt", "NOTICE.txt")) {
        from(rootProject.file(name)) {
            rename { "$modId-$it" }
        }
        from(rootProject.file(".custom/$name")) {
            duplicatesStrategy = DuplicatesStrategy.EXCLUDE
            rename { "$modId-$it" }
        }
    }
}

@Suppress("UnstableApiUsage")
val shadowCommon = configurations.dependencyScope("shadowCommon")
@Suppress("UnstableApiUsage")
val shadowClasspath = configurations.resolvable("shadowClasspath") {
    extendsFrom(shadowCommon.get())
    attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
    attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, javaVersion)
}
if (modLoader == "fabric") {
    configurations.implementation { extendsFrom(shadowCommon.get()) }
} else {
    // FML loads plain libraries before Mixin. Keep GUIL in the mod just as in the published JAR.
    configurations.compileOnly { extendsFrom(shadowCommon.get()) }
    configurations.testImplementation { extendsFrom(shadowCommon.get()) }
    val unpackGuil = tasks.register<Sync>("unpackGuil") {
        from(shadowClasspath.map { files -> files.map { zipTree(it) } })
        include("dev/aika/guil/**")
        into(layout.buildDirectory.dir("guil"))
    }
    sourceSets.create("bundled") { output.dir(unpackGuil) }
}
dependencies.add(shadowCommon.name, "dev.aika.guil:guil-graph:${modProperties["deps.guil"]}")

val needsRemap = modLoader == "forge" || (modLoader == "fabric" && sc.current.parsed < "26.1")
// Use the loader's JAR so its manifest and nested mod dependencies carry over.
val modArchive = tasks.jar.flatMap { it.archiveFile }
val modContents = modArchive.map { zipTree(it) }
val shadowJar = tasks.register<ShadowJar>("shadowJar") {
    group = "build"
    description = "Bundles the mod JAR with its shadowCommon dependencies."
    configurations.set(shadowClasspath.map { listOf(it) })
    archiveClassifier = if (needsRemap) "dev-shadow" else ""
    from(modContents) { exclude("META-INF/MANIFEST.MF") }
    manifest.from(modContents.map { it.matching { include("META-INF/MANIFEST.MF") }.singleFile })
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/INDEX.LIST")
    mergeServiceFiles()
    filesMatching("META-INF/services/**") { duplicatesStrategy = DuplicatesStrategy.INCLUDE }
}

if (needsRemap) {
    shadowJar.configure { destinationDirectory = layout.buildDirectory.dir("devlibs") }
} else {
    tasks.jar { destinationDirectory = layout.buildDirectory.dir("devlibs") }
    publishMods.file.set(shadowJar.flatMap { it.archiveFile })
    tasks.assemble { dependsOn(shadowJar) }
    for (configuration in listOf(configurations.apiElements, configurations.runtimeElements)) {
        configuration.configure {
            outgoing.artifacts.clear()
            outgoing.artifact(shadowJar)
        }
    }
}

val publishDryRun = providers.gradleProperty("publishMods.dryRun").getOrElse("true").toBooleanStrictOrNull()
    ?: error("publishMods.dryRun must be 'true' or 'false'")
// The published loader JAR already includes GUIL. A second transitive copy would duplicate its classes.
publishing {
    publications.create<MavenPublication>("guikit") {
        artifactId = base.archivesName.get()
        artifact(publishMods.file) { extension = "jar" }
        artifact(tasks.named("sourcesJar"))
    }
    repositories.maven {
        name = "localBuild"
        url = rootProject.layout.buildDirectory.dir("maven").get().asFile.toURI()
    }
}

val curseId = modProperties["mod.curseProjectId"].trim()
val modrinthId = modProperties["mod.modrinthProjectId"].trim()
val curseToken = providers.environmentVariable("CURSEFORGE_TOKEN").orElse(providers.gradleProperty("CURSEFORGE_TOKEN"))
val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN").orElse(providers.gradleProperty("MODRINTH_TOKEN"))
val snapshot = modVersion.endsWith("-SNAPSHOT", ignoreCase = true)
val changelogFile = rootProject.layout.projectDirectory.file("CHANGELOG.md")

publishMods {
    dryRun.set(publishDryRun)
    type.set(if (snapshot) ALPHA else STABLE)
    version.set("$modVersion+$minecraftVersion-$modLoader")
    displayName.set("$modVersion $modLoader $minecraftVersion")
    modLoaders.add(modLoader)
    changelog.set(providers.fileContents(changelogFile).asText.orElse("").map {
        releaseNotes(it, modVersion, snapshot)
    })

    curseforge {
        projectId.set(curseId)
        if (!publishDryRun) accessToken.set(curseToken)
        minecraftVersions.add(minecraftVersion)
        client.set(true)
        changelogType.set("markdown")
    }
    modrinth {
        projectId.set(modrinthId)
        if (!publishDryRun) accessToken.set(modrinthToken)
        minecraftVersions.add(minecraftVersion)
        environment.set(CLIENT_ONLY)
        if (modLoader == "fabric") optional("modmenu")
    }
}

val publishCurseforge = tasks.named("publishCurseforge") {
    if (!publishDryRun) doFirst {
        check(curseId.matches(Regex("[1-9][0-9]*"))) { "Set mod.curseProjectId in stonecutter.properties.yaml" }
        check(modrinthId.matches(Regex("[0-9a-zA-Z]{8}"))) { "Set mod.modrinthProjectId in stonecutter.properties.yaml" }
        check(!curseToken.orNull.isNullOrBlank()) { "Missing CURSEFORGE_TOKEN" }
        check(!modrinthToken.orNull.isNullOrBlank()) { "Missing MODRINTH_TOKEN" }
    }
}

tasks.named("publishModrinth") {
    dependsOn(publishCurseforge)
    // Wait for the whole selected batch without pulling in unselected targets.
    mustRunAfter(rootProject.subprojects.map { "${it.path}:publishCurseforge" })
    val graph = gradle.taskGraph
    doFirst {
        // --continue can leave failed siblings in the graph, and -x can remove a prerequisite.
        val batch = graph.allTasks.filter { it.name == "publishCurseforge" || it.name == "publishModrinth" }
        for ((target, publications) in batch.groupBy { it.path.substringBeforeLast(':') }) {
            val upload = publications.singleOrNull { it.name == "publishCurseforge" }
            check(upload != null && upload.state.didWork && upload.state.failure == null) {
                "Cannot publish to Modrinth until $target:publishCurseforge succeeds"
            }
        }
    }
}

val descriptorByLoader = mapOf(
    "fabric" to "fabric.mod.json",
    "forge" to "META-INF/mods.toml",
    "neoforge" to "META-INF/neoforge.mods.toml",
)
val descriptorPath = descriptorByLoader.getValue(modLoader)
val generateModMetadataFile = tasks.register<GenerateModMetadata>("generateModMetadataFile") {
    group = "build"
    description = "Generates the mod descriptor for $modLoader."

    template = rootProject.layout.projectDirectory.file("src/main/templates/$descriptorPath")
    descriptor = layout.buildDirectory.file("generated/guikit/resources/$descriptorPath")
    metadata = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "license" to modProperties["mod.license"],
        "icon" to iconName,
        "description" to modProperties["mod.description"],
        "minecraftVersion" to minecraftVersion,
        "javaVersion" to javaVersion.toString(),
        "loaderVersion" to modProperties["deps.loader"],
    )
    authors = modProperties.raw("mod.authors").to<List<String>>()
    includeNeoForgeIcon = modLoader == "neoforge" && sc.current.parsed >= "26.1"
}

val customIcon = rootProject.file(".custom/assets/icon.png")
val modIcon = customIcon.takeIf { it.isFile } ?: rootProject.file("assets/icon.png")

tasks.processResources {
    if (sc.current.parsed < "1.21.6") {
        filesMatching("guikit.mixins.json") {
            filter { line -> line.takeUnless { it.trimStart().startsWith("\"Surface") } }
        }
    }
    if (modLoader == "forge") {
        inputs.property("modName", modName)
        filesMatching("pack.mcmeta") {
            expand(mapOf("modName" to escapedModName))
        }
    } else {
        exclude("pack.mcmeta")
        // Only LegacyForge needs a runtime refmap for SRG names.
        filesMatching("guikit.mixins.json") {
            filter { line -> line.takeUnless { it.trimStart().startsWith("\"refmap\"") } }
        }
    }
    inputs.property("iconName", iconName)
    from(modIcon) {
        rename { iconName }
    }
    from(generateModMetadataFile.flatMap { it.descriptor }) {
        into(descriptorPath.substringBeforeLast('/', ""))
    }
}
