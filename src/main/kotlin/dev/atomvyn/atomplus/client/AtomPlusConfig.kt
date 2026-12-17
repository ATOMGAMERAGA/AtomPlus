package dev.atomvyn.atomplus.client

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.nio.file.Files

// Plain JSON config without OneConfig: no menu, no keybind, no popups. Edit config/atomplus.json while the game is closed.
object AtomPlusConfig {
    private val logger = LoggerFactory.getLogger("atomplus/config")
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val file = FabricLoader.getInstance().configDir.resolve("atomplus.json")

    private val fields: List<Field> = AtomPlusToggles::class.java.declaredFields.filter {
        Modifier.isPublic(it.modifiers) && Modifier.isStatic(it.modifiers) && !Modifier.isFinal(it.modifiers) &&
            (it.type == java.lang.Boolean.TYPE || it.type == Integer.TYPE)
    }

    @JvmStatic
    fun preload() {
        try {
            if (Files.exists(file)) {
                val json = JsonParser.parseString(Files.readString(file)).asJsonObject
                for (field in fields) {
                    val value = json.get(field.name) ?: continue
                    if (!value.isJsonPrimitive) continue
                    when (field.type) {
                        java.lang.Boolean.TYPE -> field.setBoolean(null, value.asBoolean)
                        Integer.TYPE -> field.setInt(null, value.asInt)
                    }
                }
            }
        } catch (e: Exception) {
            logger.warn("Could not read {}, using defaults", file, e)
        }
        save()
    }

    @JvmStatic
    fun save() {
        val json = JsonObject()
        for (field in fields) {
            when (field.type) {
                java.lang.Boolean.TYPE -> json.addProperty(field.name, field.getBoolean(null))
                Integer.TYPE -> json.addProperty(field.name, field.getInt(null))
            }
        }
        try {
            Files.createDirectories(file.parent)
            Files.writeString(file, gson.toJson(json))
        } catch (e: Exception) {
            logger.warn("Could not save {}", file, e)
        }
    }
}
