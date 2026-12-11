import java.util.Properties

plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
    maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
}

val rootProperties = Properties().apply { file("../gradle.properties").inputStream().use(::load) }

dependencies {
    implementation("dev.kikugie.stonecutter:dev.kikugie.stonecutter.gradle.plugin:${rootProperties.getProperty("stonecutter")}")
    implementation("com.gradleup.shadow:com.gradleup.shadow.gradle.plugin:9.4.2")
    implementation("me.modmuss50.mod-publish-plugin:me.modmuss50.mod-publish-plugin.gradle.plugin:2.2.1")
    implementation("tools.jackson.core:jackson-databind:3.2.4")
    implementation("io.hotmoka:toml4j:0.7.3")

    constraints {
        implementation("org.apache.ant:ant:1.10.18") {
            because("Shadow brings in an older Ant affected by CVE-2026-78254")
        }
    }
}
