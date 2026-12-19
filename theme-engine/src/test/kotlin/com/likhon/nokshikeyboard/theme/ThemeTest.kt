package com.likhon.nokshikeyboard.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {
    @Test fun `built-in themes have unique ids and readable labels`() {
        val ids = BuiltInThemes.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        BuiltInThemes.all.forEach { t ->
            // Key labels must stay readable on the key as actually seen (see-through keys over
            // either end of a gradient): WCAG contrast of at least 3:1, the large-text level.
            listOfNotNull(t.background, t.backgroundEnd).forEach { bg ->
                val keySeen = over(t.key, bg)
                val ratio = contrast(t.text, keySeen)
                assertTrue("${t.name}: contrast %.2f".format(ratio), ratio >= 3.0)
                // Function keys (Shift, Delete, ?123…) draw their labels/icons in the
                // same text colour; Pocket Capsule and Retro 8bit shipped dark
                // function keys under dark text (1.34 / 1.96) before test 3.
                val fnRatio = contrast(t.text, over(t.functionKey, bg))
                assertTrue("${t.name}: function contrast %.2f".format(fnRatio), fnRatio >= 3.0)
            }
        }
        assertEquals(BuiltInThemes.DARK, BuiltInThemes.byId("builtin:dark"))
        assertNull(BuiltInThemes.byId("nope"))
    }

    @Test fun `exactly 160 built-in themes, and removed ones fall back to a near theme`() {
        val kept = BuiltInThemes.all + BuiltInThemes.festivals + BuiltInThemes.winter +
            BuiltInThemes.palestine + listOf(BuiltInThemes.COLOR_BLOCK)
        assertEquals(160, kept.size)
        assertEquals(kept.size, kept.map { it.id }.toSet().size)
        // The must-keeps: the default, the house theme, the flag, all winter and festival themes.
        assertTrue(BuiltInThemes.NOKSHI_BLACK in kept)
        assertTrue(BuiltInThemes.NOKSHI_KANTHA in kept)
        assertTrue(BuiltInThemes.PALESTINE_FLAG in kept)
        assertEquals(4, BuiltInThemes.winter.size)
        assertEquals(5, BuiltInThemes.festivals.size)
        // The collected themes (v4.0.5) are kept, credited, and resolve by id; the new
        // Orbit sits beside the old one under its own id.
        assertEquals(listOf("Victory 71", "Pocket Capsule", "FontBD", "Bidroho", "Cyber Neon 3D",
            "Retro 8bit", "Avocado", "Mocha Latte", "Pastel Macaron", "Orbit"),
            BuiltInThemes.collected.map { it.name })
        assertTrue(BuiltInThemes.collected.all { it in kept && BuiltInThemes.byId(it.id) == it })
        assertEquals("Collected from Borno Keyboard", BuiltInThemes.collectedCredits[BuiltInThemes.COLLECTED_VICTORY_71.id])
        assertTrue(BuiltInThemes.collected.dropLast(1).all {
            BuiltInThemes.collectedCredits[it.id] == "Collected from Borno Keyboard" })
        assertEquals("Orbit Theme collected from Orbit Board", BuiltInThemes.collectedCredits[BuiltInThemes.COLLECTED_ORBIT.id])
        assertTrue(BuiltInThemes.COLLECTED_ORBIT.id != BuiltInThemes.ORBIT.id)
        // Ten glass variants were removed for them and fall back to their base themes.
        assertEquals("builtin:grape", BuiltInThemes.byId("builtin:glass-of-grape")?.id)
        assertEquals("builtin:ruby", BuiltInThemes.byId("builtin:glass-of-ruby")?.id)
        assertEquals("builtin:cloud", BuiltInThemes.byId("builtin:glass-of-cloud")?.id)
        assertEquals("builtin:mocha", BuiltInThemes.byId("builtin:glass-of-mocha")?.id)
        // Every removed id (63 from v3.0.0, 10 from v4.0.5) resolves to its near kept theme.
        assertEquals(73, BuiltInThemes.removedFallbacks.size)
        BuiltInThemes.removedFallbacks.forEach { (removed, near) ->
            val resolved = BuiltInThemes.byId(removed)
            assertEquals(near, resolved?.id)
            assertTrue("fallback $near is not a kept theme", resolved in kept)
        }
    }

    @Test fun `collected Orbit is the pack's red grey mosaic, not near-black with blue enter`() {
        val t = BuiltInThemes.COLLECTED_ORBIT
        assertEquals(KeyPattern.ORBIT_COLLECTED, t.keyPattern)
        assertEquals(0xFF101318.toInt(), t.background)
        assertEquals(0xFFCE2810.toInt(), t.accent)
        fun bg(label: String, style: String = "CHARACTER", row: Int = 0, col: Int = 0, shift: Boolean = false) =
            OrbitCollectedPattern.colourFor(label, style, row, col, shift).background
        // Exact pack overrides: q mid-grey, w light, e slate, r red; digits likewise.
        assertEquals(OrbitCollectedPattern.MID_GREY, bg("q"))
        assertEquals(OrbitCollectedPattern.LIGHT_GREY, bg("w"))
        assertEquals(OrbitCollectedPattern.SLATE, bg("e"))
        assertEquals(OrbitCollectedPattern.RED, bg("r"))
        assertEquals(OrbitCollectedPattern.SLATE, bg("১"))
        assertEquals(OrbitCollectedPattern.RED, bg("২"))
        // Shift and Enter are red; blue is only the active-Shift colour.
        assertEquals(OrbitCollectedPattern.RED, bg("", "SHIFT"))
        assertEquals(OrbitCollectedPattern.SHIFT_ACTIVE, bg("", "SHIFT", shift = true))
        assertEquals(OrbitCollectedPattern.RED, bg("", "ENTER"))
        assertEquals(OrbitCollectedPattern.SLATE, bg("", "SPACE"))
        // Other scripts follow the mosaic by position instead of plain near-black.
        assertEquals(OrbitCollectedPattern.MID_GREY, bg("ঙ", row = 0, col = 0))
        assertEquals(OrbitCollectedPattern.LIGHT_GREY, bg("য", row = 0, col = 1))
        // The pattern survives a theme export/import round trip.
        val back = ThemeCodec.decode(ThemeCodec.encode(t.copy(id = "custom:orbit")), "custom:orbit2")
        assertEquals(KeyPattern.ORBIT_COLLECTED, back.keyPattern)
    }

    @Test fun `the default System theme is Material You in the phone's light or dark mode`() {
        assertEquals(BuiltInThemes.MATERIAL_YOU_LIGHT, BuiltInThemes.forSystem(dark = false))
        assertEquals(BuiltInThemes.MATERIAL_YOU_DARK, BuiltInThemes.forSystem(dark = true))
        assertTrue(BuiltInThemes.forSystem(false).dynamic && !BuiltInThemes.forSystem(false).dark)
        assertTrue(BuiltInThemes.forSystem(true).dynamic && BuiltInThemes.forSystem(true).dark)
    }

    @Test fun `the default theme on a fresh install is Black`() {
        assertEquals(BuiltInThemes.NOKSHI_BLACK, BuiltInThemes.DEFAULT)
        assertEquals(BuiltInThemes.NOKSHI_BLACK, BuiltInThemes.byId(KeyboardTheme.DEFAULT_ID))
    }

    @Test fun `enter and caps lock icons are readable on the accent colour`() {
        BuiltInThemes.all.forEach { t ->
            val ratio = contrast(t.onAccent, t.accent)
            assertTrue("${t.name}: accent contrast %.2f".format(ratio), ratio >= 3.0)
        }
    }

    @Test fun `key preview and long-press menu are readable`() {
        // Twilight to Glass once drew a near-white bubble under white text.
        BuiltInThemes.all.forEach { t ->
            val ratio = contrast(t.text, ThemeColors.popup(t))
            assertTrue("${t.name}: popup contrast %.2f".format(ratio), ratio >= ThemeColors.MIN_POPUP_CONTRAST)
        }
        // Even a careless custom theme gets a readable bubble.
        val odd = BuiltInThemes.LIGHT.copy(text = 0xFFFFFFFF.toInt(), key = 0x10FFFFFF, background = 0xFFF0F0F0.toInt())
        assertTrue(contrast(odd.text, ThemeColors.popup(odd)) >= ThemeColors.MIN_POPUP_CONTRAST)
    }

    private fun over(top: Int, bottom: Int) = ThemeColors.over(top, bottom)

    private fun contrast(a: Int, b: Int) = ThemeColors.contrast(a, b)

    @Test fun `json round trip`() {
        val t = BuiltInThemes.SUNSET.copy(id = "custom:7", name = "Mine", labelScale = 1.2f, boldLabels = true)
        val back = ThemeCodec.decode(ThemeCodec.encode(t), "custom:9")
        assertEquals(t.copy(id = "custom:9"), back)
    }

    @Test fun `import clamps silly values`() {
        val json = ThemeCodec.encode(BuiltInThemes.LIGHT.copy(keyRadiusDp = 99f, keyOpacity = 0f, labelScale = 5f))
        val t = ThemeCodec.decode(json, "custom:1")
        assertEquals(24f, t.keyRadiusDp)
        assertEquals(0.2f, t.keyOpacity)
        assertEquals(1.4f, t.labelScale)
    }

    @Test fun `rejects things that are not themes`() {
        assertThrows(IllegalArgumentException::class.java) { ThemeCodec.decode("hello", "custom:1") }
        assertThrows(IllegalArgumentException::class.java) { ThemeCodec.decode("{\"format\":\"other\"}", "custom:1") }
    }

    @Test fun `hex colours`() {
        assertEquals(0xFF1A73E8.toInt(), ThemeCodec.parseHex("#1A73E8"))
        assertEquals(0x801A73E8.toInt(), ThemeCodec.parseHex("801a73e8"))
        assertEquals("#FF1A73E8", ThemeCodec.hex(0xFF1A73E8.toInt()))
    }
}
