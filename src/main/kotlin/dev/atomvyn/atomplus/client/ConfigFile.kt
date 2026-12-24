package dev.atomvyn.atomplus.client

import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.atomvyn.atomplus.client.config.Slider
import dev.atomvyn.atomplus.client.config.Switch
import org.slf4j.LoggerFactory
import java.lang.reflect.Field
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/** Reads the options of [holder] from a JSON file and writes them back. Every option is read on its own, so one bad value costs only itself. */
class ConfigFile(private val file: Path, holder: Class<*>) {
    private val logger = LoggerFactory.getLogger("atomplus/config")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    // An option without an annotation does nothing on this Minecraft version
    private val fields: List<Field> = holder.declaredFields.filter {
        it.isAnnotationPresent(Switch::class.java) || it.isAnnotationPresent(Slider::class.java)
    }

    // Options of other Minecraft versions sharing this file stay in it
    private val others = LinkedHashMap<String, JsonElement>()

    fun load() {
        others.clear()
        if (!Files.exists(file)) return
        val json = try {
            JsonParser.parseString(Files.readString(file)).asJsonObject
        } catch (e: Exception) {
            keepBroken(e)
            return
        }
        val names = fields.mapTo(HashSet()) { it.name }
        for ((name, value) in json.entrySet()) if (name !in names) others[name] = value
        for (field in fields) {
            val value = json.get(field.name) ?: continue
            if (!read(field, value)) logger.warn("Ignoring {} = {} in {}", field.name, value, file)
        }
    }

    private fun read(field: Field, value: JsonElement): Boolean {
        if (!value.isJsonPrimitive) return false
        val text = value.asString.trim()
        if (field.type == java.lang.Boolean.TYPE) {
            field.setBoolean(null, text.lowercase().toBooleanStrictOrNull() ?: return false)
            return true
        }
        val number = text.toDoubleOrNull()?.takeIf { it.isFinite() } ?: return false
        val range = field.getAnnotation(Slider::class.java)
        field.setInt(null, (if (range == null) number else number.coerceIn(range.min.toDouble(), range.max.toDouble())).toInt())
        return true
    }

    private fun keepBroken(cause: Exception) {
        val copy = file.resolveSibling("${file.fileName}.broken")
        try {
            Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING)
            logger.warn("Could not read {}, using defaults. The old file is kept as {}", file, copy, cause)
        } catch (e: Exception) {
            logger.warn("Could not read {}, using defaults", file, cause)
        }
    }

    fun save() {
        val json = JsonObject()
        for (field in fields) {
            if (field.type == java.lang.Boolean.TYPE) json.addProperty(field.name, field.getBoolean(null))
            else json.addProperty(field.name, field.getInt(null))
        }
        others.forEach(json::add)
        try {
            val text = gson.toJson(json)
            if (Files.exists(file) && Files.readString(file) == text) return
            Files.createDirectories(file.toAbsolutePath().parent)
            // Written next to the file first, so a crash never leaves half of it
            val temporary = file.resolveSibling("${file.fileName}.tmp")
            Files.writeString(temporary, text)
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        } catch (e: Exception) {
            logger.warn("Could not save {}", file, e)
        }
    }
}
