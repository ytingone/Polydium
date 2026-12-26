package org.polyfrost.polydium.client

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import me.shedaniel.clothconfig2.api.ConfigBuilder
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.lang.reflect.Modifier
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path

class PolydiumConfigTest {
    @TempDir
    lateinit var dir: Path

    private val file get() = dir.resolve("polydium.json")
    private val backup get() = dir.resolve("polydium.json.bak")
    private val toggles = PolydiumConfig.categories.values.flatten()
    private val original = toggles.associate { it.field to it.field.get() }
    private val frames = PolydiumToggles.framesInFlight

    @AfterEach
    fun restore() {
        for ((field, value) in original) field.set(value)
        PolydiumToggles.framesInFlight = frames
    }

    @Test
    fun `Cloth Config can load basic math when opening the screen`() {
        ConfigBuilder::class.java.classLoader.loadClass("me.shedaniel.math.Rectangle")
    }

    @Test
    fun `every configurable boolean has a screen entry`() {
        val hidden = setOf(
            "skipItemQuadStack",
            //? if >= 26.1
            "preciseFrameLimiter", "opaqueItemCutout",
            //? if >= 1.21.4
            "singlePassTextShadow",
            //? if < 1.21.8
            //"guiItemBake", "guiItemGlint", "occlusionCulling",
            //? if < 1.21.10
            //"hideLevelLoadingScreen", "debugEntryCache", "deferredSky", "particleTickOverlap", "particleParallelExtract",
            //? if < 1.21.11
            //"animatedSpriteOrder", "captureFriendlyBorderless", "earlyAcquire", "glLazyFramebufferUnbind",
            //? if < 26.2
            //"backgroundVertexCopy", "modelInstancing",
            //? if < 26.3
            //"skyMainPass", "glNvidiaBufferStorage",
        )
        val fields = PolydiumToggles::class.java.fields
            .filter { it.type == Boolean::class.java && Modifier.isStatic(it.modifiers) && !Modifier.isFinal(it.modifiers) }
            .map { it.name }
        assertEquals(fields.toSet() - hidden, toggles.map { it.field.name }.toSet())
    }

    @Test
    fun `all exposed toggles save and reload independently of their reset defaults`() {
        PolydiumConfig.read(file)
        val defaults = JsonParser.parseString(Files.readString(file)).asJsonObject
        assertTrue(defaults["particleSectionCull"].asBoolean)
        assertFalse(defaults.has("skipItemQuadStack"))
        assertEquals(toggles.size, defaults.entrySet().count { it.value.asJsonPrimitive.isBoolean })
        for (toggle in toggles) {
            assertEquals(toggle.default, defaults[toggle.field.name].asBoolean)
            toggle.field.set(!toggle.default)
        }
        PolydiumConfig.write(file)
        for (toggle in toggles) toggle.field.set(toggle.default)
        PolydiumConfig.read(file)
        for (toggle in toggles) assertEquals(!toggle.default, toggle.field.get(), toggle.title)
        assertFalse(Files.exists(backup))
    }

    @Test
    fun `OneConfig keys load with a one-time backup and unrelated settings survive saves`() {
        val legacy = """{"particleSectionCull":false,"hideTitleFade":"bad","unknown":42}"""
        Files.writeString(file, legacy)
        PolydiumConfig.read(file)
        assertFalse(PolydiumToggles.particleSectionCull)
        assertTrue(PolydiumToggles.hideTitleFade)
        assertEquals(legacy, Files.readString(backup))
        PolydiumToggles.particleSectionCull = true
        PolydiumConfig.write(file)
        PolydiumConfig.read(file)
        assertTrue(PolydiumToggles.particleSectionCull)
        assertEquals(42, JsonParser.parseString(Files.readString(file)).asJsonObject["unknown"].asInt)
        assertEquals(legacy, Files.readString(backup))
    }

    @Test
    fun `saving preserves unknown fields added after loading including null values`() {
        PolydiumConfig.read(file)
        val root = JsonParser.parseString(Files.readString(file)).asJsonObject
        val extra = JsonParser.parseString("""{"mode":null,"limit":42}""")
        root.add("futureSetting", extra)
        Files.writeString(file, root.toString())
        PolydiumConfig.write(file)
        assertEquals(extra, JsonParser.parseString(Files.readString(file)).asJsonObject["futureSetting"])
    }

    @Test
    fun `saving before loading backs up OneConfig settings only once`() {
        val legacy = """{"particleSectionCull":false,"unknown":42}"""
        Files.writeString(file, legacy)
        PolydiumConfig.write(file)
        assertEquals(legacy, Files.readString(backup))
        assertEquals(42, JsonParser.parseString(Files.readString(file)).asJsonObject["unknown"].asInt)

        Files.writeString(file, """{"particleSectionCull":true}""")
        PolydiumConfig.write(file)
        assertEquals(legacy, Files.readString(backup))
    }

    @Test
    fun `saving leaves unrelated temporary files untouched`() {
        val existing = dir.resolve("polydium.json.tmp")
        Files.writeString(existing, "previous attempt")
        PolydiumConfig.write(file)
        assertEquals("previous attempt", Files.readString(existing))
        assertEquals(setOf(file, existing), Files.list(dir).use { it.toList().toSet() })
    }

    @Test
    fun `a blocked backup prevents overwriting OneConfig settings`() {
        val legacy = """{"particleSectionCull":false}"""
        Files.writeString(file, legacy)
        Files.createDirectory(backup)
        assertThrows<FileAlreadyExistsException> { PolydiumConfig.write(file) }
        assertEquals(legacy, Files.readString(file))
    }

    @Test
    fun `Vulkan frame limits are applied only on versions with the backport`() {
        Files.writeString(file, """{"framesInFlight":9}""")
        PolydiumConfig.read(file)
        PolydiumConfig.write(file)
        val saved = JsonParser.parseString(Files.readString(file)).asJsonObject
        //? if >= 1.21.11 && < 26.2 {
        /*assertEquals(4, PolydiumToggles.framesInFlight)
        assertEquals(4, saved["framesInFlight"].asInt)
        *///?} else {
        assertEquals(frames, PolydiumToggles.framesInFlight)
        assertEquals(9, saved["framesInFlight"].asInt)
        //?}
    }

    @Test
    fun `saving cannot overwrite malformed JSON`() {
        Files.writeString(file, "{")
        assertThrows<JsonParseException> { PolydiumConfig.write(file) }
        assertEquals("{", Files.readString(file))
        assertFalse(Files.exists(backup))
    }

    @Test
    fun `saving cannot overwrite an empty file or a non-object JSON root`() {
        for (invalid in listOf("", "null", "[]", "false", "42", "\"text\"")) {
            Files.writeString(file, invalid)
            assertThrows<IllegalStateException> { PolydiumConfig.write(file) }
            assertEquals(invalid, Files.readString(file))
            assertFalse(Files.exists(backup))
        }
    }
}
