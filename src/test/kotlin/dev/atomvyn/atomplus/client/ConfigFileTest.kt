package dev.atomvyn.atomplus.client

import com.google.gson.JsonParser
import dev.atomvyn.atomplus.client.config.Slider
import dev.atomvyn.atomplus.client.config.Switch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ConfigFileTest {
    object Options {
        @Switch(title = "First")
        @JvmField
        var first = true

        @Slider(title = "Count", min = 2f, max = 4f)
        @JvmField
        var count = 2

        @Switch(title = "Last")
        @JvmField
        var last = true

        @JvmField
        var otherVersion = true
    }

    @TempDir
    lateinit var folder: Path

    private val file get() = folder.resolve("config").resolve("atomplus.json")
    private val config get() = ConfigFile(file, Options::class.java)

    private fun write(text: String) {
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }

    @BeforeEach
    fun defaults() {
        Options.first = true
        Options.count = 2
        Options.last = true
    }

    @Test
    fun `a new file holds the options of this version`() {
        config.apply { load(); save() }
        assertEquals(setOf("first", "count", "last"), JsonParser.parseString(Files.readString(file)).asJsonObject.keySet())
        assertEquals(listOf("atomplus.json"), Files.list(file.parent).use { it.map { path -> path.fileName.toString() }.toList() })
    }

    @Test
    fun `a bad value costs only itself`() {
        write("""{"first": "maybe", "count": "many", "last": false}""")
        config.load()
        assertTrue(Options.first)
        assertEquals(2, Options.count)
        assertFalse(Options.last)
    }

    @Test
    fun `numbers stay in range and options of other versions stay in the file`() {
        write("""{"first": false, "count": 99, "otherVersion": false, "removed": [1]}""")
        config.apply { load(); save() }
        assertFalse(Options.first)
        assertEquals(4, Options.count)
        val saved = JsonParser.parseString(Files.readString(file)).asJsonObject
        assertFalse(saved["otherVersion"].asBoolean)
        assertEquals(1, saved["removed"].asJsonArray.size())
        assertFalse(saved["first"].asBoolean)
    }

    @Test
    fun `an unreadable file is kept next to the new one`() {
        for (text in listOf("""{"first": false,""", "", "[]", "null")) {
            write(text)
            config.apply { load(); save() }
            assertTrue(Options.first)
            assertEquals(text, Files.readString(file.resolveSibling("atomplus.json.broken")))
            assertTrue(JsonParser.parseString(Files.readString(file)).asJsonObject["first"].asBoolean)
        }
    }
}
