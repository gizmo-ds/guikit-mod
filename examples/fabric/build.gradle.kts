plugins {
    id("net.fabricmc.fabric-loom") version "1.19.7"
}

version = "1.0.0"
java.toolchain.languageVersion = JavaLanguageVersion.of(25)

repositories {
    maven("../../build/maven") { content { includeGroup("dev.aika.guil") } }
    maven("https://maven.terraformersmc.com/") { content { includeGroup("com.terraformersmc") } }
}

dependencies {
    minecraft("com.mojang:minecraft:26.3")
    implementation("net.fabricmc:fabric-loader:0.20.1")
    implementation("dev.aika.guil:guikit-26.3-fabric:0.1.0-SNAPSHOT")
    implementation("com.terraformersmc:modmenu:21.0.3") { isTransitive = false }
}

loom {
    runConfigs.named("client") { runDirectory = layout.projectDirectory.dir("runs/client") }
}
