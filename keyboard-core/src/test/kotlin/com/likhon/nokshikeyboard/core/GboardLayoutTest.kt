package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.layout.LayoutFactory
import com.likhon.nokshikeyboard.core.model.Key
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.KeyStyle
import com.likhon.nokshikeyboard.core.model.KeyboardLayout
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Gboard's "বাংলা (বাংলাদেশ)" (v1.0.3, update list #1) as on Likhon's sister's phone:
 * alphabetical rows (vowels, then the consonants in varnamala order), delete at the end of
 * row 5. Row 5's last three keys are ্‌য, ক্ষ, ঁ (zooms, not the earlier "ঋ" reading).
 * Long-press is from her screen recording: a consonant offers its vowel-sign forms, a vowel
 * offers the whole vowel row. SHIFT is derived (vowel signs; next letter in the row).
 */
class GboardLayoutTest {

    private val factory = LayoutFactory(LayoutId.entries, numberRow = false)

    private fun gboard(shifted: Boolean = false, page: KeyboardPage = KeyboardPage.LETTERS, field: FieldInfo = FieldInfo.DEFAULT) =
        factory.build(LayoutId.GBOARD, page, shifted, field)

    private fun KeyboardLayout.labels(row: Int) = rows[row].keys.map { it.label }
    private fun KeyboardLayout.hints(row: Int) = rows[row].keys.map { it.hint }
    private fun KeyboardLayout.key(label: String): Key = rows.flatMap { it.keys }.first { it.label == label }

    @Test fun `letters match the sister's screenshot`() {
        val l = gboard()
        assertEquals(listOf("অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"), l.labels(0))
        assertEquals(listOf("ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ"), l.labels(1))
        assertEquals(listOf("ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন"), l.labels(2))
        assertEquals(listOf("⇧", "প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ"), l.labels(3))
        assertEquals(listOf("স", "হ", "ড়", "ঢ়", "য়", "ৎ", "্য", "ক্ষ", "ঁ", "⌫"), l.labels(4))
    }

    @Test fun `shifted letters are the vowel signs and the next letter in each row`() {
        val l = gboard(shifted = true)
        assertEquals(listOf("া", "ি", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ"), l.labels(0))
        assertEquals(listOf("খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ", "ং"), l.labels(1))
        assertEquals(listOf("ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন", "ং"), l.labels(2))
        assertEquals(listOf("⇧", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ", "স"), l.labels(3))
        assertEquals(listOf("হ", "ড়", "ঢ়", "য়", "ৎ", "্য", "ক্ষ", "ঁ", "ঃ", "⌫"), l.labels(4))
    }

    @Test fun `corners show the shifted letter, except the three keys that do not shift`() {
        val l = gboard()
        assertEquals(listOf("া", "ি", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ"), l.hints(0))
        assertEquals(listOf("খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ", "ং"), l.hints(1))
        assertEquals(listOf("ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন", "ং"), l.hints(2))
        assertEquals(listOf(null, "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ", "স"), l.hints(3))
        // Row 5 shifts like the others: each key shifts to the next letter in its
        // row (স→হ, …, ৎ→্‌য, ্‌য→ক্ষ, ক্ষ→ঁ, ঁ→ঃ), so every key shows a corner letter.
        assertEquals(listOf("হ", "ড়", "ঢ়", "য়", "ৎ", "্য", "ক্ষ", "ঁ", "ঃ", null), l.hints(4))
    }

    @Test fun `the bare sign keys type the sign, with no dotted circle anywhere`() {
        assertEquals(KeyAction.Text("্য"), gboard().key("্য").action)
        assertEquals(KeyAction.Text("ঁ"), gboard().key("ঁ").action)
        assertEquals(KeyAction.Text("ক্ষ"), gboard().key("ক্ষ").action)
        // No popup ever types a dotted circle either.
        val typed = (gboard().rows + gboard(shifted = true).rows).flatMap { it.keys }
            .flatMap { k -> listOf(k.action) + k.popup.map { it.action } }
            .filterIsInstance<KeyAction.Text>().map { it.text }
        assertTrue(typed.none { '◌' in it })
    }

    @Test fun `holding a consonant offers its vowel-sign forms`() {
        val na = gboard().key("ণ").popup.map { it.label }
        assertEquals(listOf("ণা", "ণি", "ণী", "ণু", "ণূ", "ণে", "ণৈ", "ণো", "ণৌ"), na.takeLast(9))
        val ka = gboard().key("ক").popup.map { it.label }
        assertTrue("কা" in ka && "কৌ" in ka)
        // The phala letters ride along, as on National/Probhat.
        val ra = gboard().key("র").popup.map { it.label }
        assertTrue("্র" in ra && "র্" in ra)
        assertTrue("্য" in gboard().key("য").popup.map { it.label })
        assertTrue("ৎ" in gboard().key("ত").popup.map { it.label })
    }

    @Test fun `holding a vowel offers the whole vowel row, and ৃ offers ঋ`() {
        val a = gboard().key("অ").popup.map { it.label }
        // The key itself (অ) is not in its own popup; the other nine vowels are.
        assertTrue(listOf("আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ").all { it in a })
        assertTrue("ঋ" in gboard(shifted = true).key("ৃ").popup.map { it.label })
        assertTrue("য" in gboard().key("্য").popup.map { it.label })
    }

    @Test fun `top row holds the Bangla digits on long-press`() {
        val row = gboard().rows[0].keys
        assertTrue("১" in row[0].popup.map { it.label })
        assertTrue("০" in row[9].popup.map { it.label })
    }

    @Test fun `the grid is 10 keys wide, shift on row 4, delete only at the end of row 5`() {
        val l = gboard()
        assertEquals(11.5f, l.units, 0.001f)
        assertEquals(10f, l.rows[0].units)
        assertEquals(10f, l.rows[2].units)
        assertEquals(11.5f, l.rows[3].units, 0.001f)
        assertEquals(10.5f, l.rows[4].units, 0.001f)
        // Exactly one delete key in the whole layout, at row 5's far right (v2.0.0).
        val deletes = l.rows.flatMap { it.keys }.filter { it.action == KeyAction.Delete }
        assertEquals(1, deletes.size)
        assertEquals(KeyAction.Delete, l.rows[4].keys.last().action)
        val space = l.rows[5].keys.first { it.style == KeyStyle.SPACE }
        assertEquals(3f, space.width)
        assertEquals("বাংলা", space.label)
    }

    @Test fun `bottom row matches Gboard - comma, emoji, space, cursor, danda, enter`() {
        val bottom = gboard().rows[5].keys
        assertEquals(listOf("?১২৩", ",", "😊", "বাংলা", "⇄", "।", "↵"), bottom.map { it.label })
        assertEquals(KeyAction.MoveCursor(1), bottom[4].action)
        assertEquals(KeyAction.MoveCursor(-1), bottom[4].longPress)
    }

    @Test fun `symbols, number pad and labels are the Bangla ones, like the National layout`() {
        assertEquals("?১২৩", gboard().rows[5].keys[0].label)
        assertEquals("কখগ", gboard(page = KeyboardPage.SYMBOLS).rows.last().keys[0].label)
        val symbols = gboard(page = KeyboardPage.SYMBOLS).rows.flatMap { it.keys }
        assertTrue(symbols.any { it.action == KeyAction.Text("১") })
    }

    @Test fun `a number row shows Bangla digits above the letters`() {
        val withRow = LayoutFactory(LayoutId.entries, numberRow = true).build(LayoutId.GBOARD, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT)
        assertEquals("১২৩৪৫৬৭৮৯০".map { it.toString() }, withRow.labels(0))
        assertTrue(withRow.rows[1].keys[0].popup.none { it.label == "১" })
    }

    @Test fun `gboard is off by default but can be turned on, and is a fixed Bangla layout`() {
        assertTrue(LayoutId.GBOARD !in LayoutId.DEFAULT_ENABLED)
        assertTrue(LayoutId.GBOARD.isFixedBangla)
        assertEquals(LayoutId.GBOARD, LayoutId.fromStorageKey("bn-gboard"))
        assertEquals("বাংলা (বাংলাদেশ)", LayoutId.GBOARD.displayName)
        assertEquals("বাংলা", LayoutId.GBOARD.spaceLabel)
    }
}
