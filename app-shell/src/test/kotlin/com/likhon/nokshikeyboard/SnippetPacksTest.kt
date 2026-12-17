package com.likhon.nokshikeyboard

import com.likhon.nokshikeyboard.clipboard.SnippetPack
import com.likhon.nokshikeyboard.data.SnippetCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SnippetPacksTest {
    private val all = SnippetPack.entries.flatMap { it.items }

    @Test fun `shortcuts are unique, start with @ and have no spaces`() {
        val shortcuts = all.map { it.shortcut }
        assertEquals(shortcuts.size, shortcuts.toSet().size)
        assertTrue(shortcuts.all { it.startsWith("@") && it.length >= 3 && it.none(Char::isWhitespace) })
    }

    @Test fun `texts are unique and not blank`() {
        assertTrue(all.all { it.text.isNotBlank() && it.title.isNotBlank() })
        assertEquals(all.size, all.map { it.text }.toSet().size)
    }

    @Test fun `the Islamic pack has salam and its answer`() {
        val texts = SnippetPack.ISLAMIC.items.map { it.text }
        assertTrue("আসসালামু আলাইকুম" in texts)
        assertTrue("ওয়ালাইকুম আসসালাম" in texts)
        assertTrue(SnippetPack.ISLAMIC.items.all { it.category == SnippetCategory.ISLAMIC })
    }

    @Test fun `the Sanatani pack is the one merged category, 36 items, no separate Sanskrit pack`() {
        assertEquals(36, SnippetPack.SANATANI.items.size)
        assertTrue(SnippetPack.SANATANI.items.all { it.category == SnippetCategory.SANATANI })
        assertTrue(SnippetPack.entries.none { it.name == "SANSKRIT" })
        val shortcuts = SnippetPack.SANATANI.items.map { it.shortcut }
        assertTrue("@gayatri" in shortcuts && "@maha" in shortcuts && "@krishna" in shortcuts)
        assertTrue("@sarve" in shortcuts && "@tamaso" in shortcuts && "@guru" in shortcuts)
        val texts = SnippetPack.SANATANI.items.map { it.text }
        assertTrue("ওঁ ভূর্ভুবঃ স্বঃ। তৎ সবিতুর্বরেণ্যং ভর্গো দেবস্য ধীমহি। ধিয়ো যো নঃ প্রচোদয়াৎ॥" in texts)
        assertTrue("হরে কৃষ্ণ হরে কৃষ্ণ, কৃষ্ণ কৃষ্ণ হরে হরে।" in texts)
        // The dropped Devanagari twins are gone: no old @om / @mrityunjay shortcut remains.
        assertTrue("@om" !in shortcuts && "@mrityunjay" !in shortcuts)
    }

    @Test fun `Devanagari text is suggested as Sanatani, not a separate category`() {
        assertEquals(SnippetCategory.SANATANI, SnippetCategory.suggest("ॐ नमः शिवाय"))
        assertEquals(SnippetCategory.SANATANI, SnippetCategory.suggest("ওঁ নমঃ শিবায়।"))
    }

    @Test fun `new snippets with an Islamic greeting are put under Islamic`() {
        assertEquals(SnippetCategory.ISLAMIC, SnippetCategory.suggest("আলহামদুলিল্লাহ, ভালো আছি"))
        assertEquals(SnippetCategory.ISLAMIC, SnippetCategory.suggest("Eid Mubarak to you all"))
        assertEquals(SnippetCategory.REPLY, SnippetCategory.suggest("On my way"))
    }
}
