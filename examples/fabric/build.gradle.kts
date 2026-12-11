plugins {
    id("net.fabricmc.fabric-loom") version "1.19.7"
}

version = "1.0.0"
java.toolchain.languageVersion = JavaLanguageVersion.of(25)

repositories {
    maven("../../build/maven") { content { includeGroup("dev.aika.guil") } }
    maven("https://maven.terraformersmc.com/") { content { includeGroup("com.terraformersmc") } }
    maven("https://maven.blamejared.com/") { content { includeGroup("mezz.jei"); includeGroup("net.mezzdev.config") } }
    maven("https://maven.shedaniel.me/") { content { includeGroup("me.shedaniel"); includeGroup("me.shedaniel.cloth") } }
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
}

dependencies {
    minecraft("com.mojang:minecraft:26.3")
    implementation("net.fabricmc:fabric-loader:0.20.1")
    implementation("dev.aika.guil:guikit-26.3-fabric:0.1.0-SNAPSHOT")
    implementation("com.terraformersmc:modmenu:21.0.3") { isTransitive = false }

    val jei = "31.25.0.136"
    val rei = "26.3.824"
    compileOnly("mezz.jei:jei-26.3-common-api:$jei") { isTransitive = false }
    compileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:$rei") { isTransitive = false }
    compileOnly("me.shedaniel.cloth:basic-math:0.6.1")

    val viewer = providers.gradleProperty("viewer").orNull
    if (viewer != null) {
        runtimeOnly("net.fabricmc.fabric-api:fabric-api:0.166.2+26.3")
        when (viewer) {
            "jei" -> {
                runtimeOnly("mezz.jei:jei-26.3-fabric:$jei") { isTransitive = false }
                runtimeOnly("net.mezzdev.config:mezz_config-26.3-fabric:0.7.1") { isTransitive = false }
            }
            "rei" -> runtimeOnly("me.shedaniel:RoughlyEnoughItems-fabric:$rei")
            else -> error("Expected -Pviewer=jei or -Pviewer=rei")
        }
    }
}

loom {
    runConfigs.named("client") { runDirectory = layout.projectDirectory.dir("runs/client") }
}
