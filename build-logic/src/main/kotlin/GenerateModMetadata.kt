import com.moandjiezana.toml.Toml
import com.moandjiezana.toml.TomlWriter
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.node.ObjectNode
import java.io.File

abstract class GenerateModMetadata : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val template: RegularFileProperty

    @get:Input
    abstract val metadata: MapProperty<String, String>

    @get:Input
    abstract val authors: ListProperty<String>

    @get:Input
    abstract val includeNeoForgeIcon: Property<Boolean>

    @get:OutputFile
    abstract val descriptor: RegularFileProperty

    @TaskAction
    fun generate() {
        val input = template.get().asFile
        val output = descriptor.get().asFile
        val values = metadata.get()
        val modAuthors = authors.get()

        output.parentFile.mkdirs()
        if (input.extension == "json") {
            generateFabric(input, output, values, modAuthors)
        } else {
            generateToml(input, output, values, modAuthors)
        }
    }

    private fun generateFabric(input: File, output: File, values: Map<String, String>, modAuthors: List<String>) {
        val mapper = ObjectMapper()
        val json = mapper.readTree(input) as ObjectNode
        for (key in listOf("id", "name", "version", "description", "license", "icon")) {
            json.put(key, values.getValue(key))
        }
        val authorsArray = json.putArray("authors")
        modAuthors.forEach { authorsArray.add(it) }

        val depends = json.get("depends") as ObjectNode
        depends.put("fabricloader", ">=${values.getValue("loaderVersion")}")
        depends.put("minecraft", values.getValue("minecraftVersion"))
        depends.put("java", ">=${values.getValue("javaVersion")}")

        mapper.writerWithDefaultPrettyPrinter().writeValue(output, json)
    }

    private fun generateToml(input: File, output: File, values: Map<String, String>, modAuthors: List<String>) {
        val template = Toml().read(input)
        val toml = template.toMap().toMutableMap()
        val modId = values.getValue("id")

        toml["license"] = values.getValue("license")
        val mod = template.getTables("mods").single().toMap().toMutableMap()
        mod["modId"] = modId
        mod["displayName"] = values.getValue("name")
        mod["version"] = values.getValue("version")
        mod["description"] = values.getValue("description")
        mod["authors"] = modAuthors.joinToString(", ")
        mod["logoFile"] = values.getValue("icon")
        if (includeNeoForgeIcon.get()) {
            mod["iconFile"] = values.getValue("icon")
        }
        toml["mods"] = listOf(mod)

        val dependencies = template.getTables("dependencies.generated-at-build-time").map { entry ->
            entry.toMap().toMutableMap().apply {
                when (get("modId")) {
                    "minecraft" -> put("versionRange", "[${values.getValue("minecraftVersion")}]")
                    "forge", "neoforge" -> put("versionRange", "[${values.getValue("loaderVersion")},)")
                }
            }
        }
        toml["dependencies"] = mapOf(modId to dependencies)

        output.writer().use { TomlWriter().write(toml, it) }
    }
}
