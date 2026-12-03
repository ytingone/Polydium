package org.polyfrost.polydium.client

import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class PolydiumConfigTest {
    @Test
    fun `upgrade creates defaults and preserves earlier configs`(@TempDir dir: Path) {
        val legacy = dir.resolve("polydium.json")
        val previous = dir.resolve("polydium-1.0.0.json")
        val edited = """{ "particleSectionCull": false }"""
        Files.writeString(legacy, edited)
        Files.writeString(previous, edited)

        PolydiumConfig.load(dir, "1.1.0")

        val defaults = JsonParser.parseString(Files.readString(dir.resolve("polydium-1.1.0.json"))).asJsonObject
        assertTrue(defaults.get("particleSectionCull").asBoolean)
        assertEquals(edited, Files.readString(legacy))
        assertEquals(edited, Files.readString(previous))
    }

    @Test
    fun `existing version loads edits and preserves partial JSON with unknown keys`(@TempDir dir: Path) {
        val file = dir.resolve("polydium-1.0.0.json")
        val edited = """{ "unknown": 1, "particleSectionCull": false }"""
        Files.writeString(file, edited)
        val original = PolydiumToggles.particleSectionCull
        try {
            PolydiumToggles.particleSectionCull = true
            PolydiumConfig.load(dir, "1.0.0")

            assertFalse(PolydiumToggles.particleSectionCull)
            assertEquals(edited, Files.readString(file))
        } finally {
            PolydiumToggles.particleSectionCull = original
        }
    }
}
