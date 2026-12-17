package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.layout.LayoutFactory
import com.likhon.nokshikeyboard.core.model.EditCommand
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.model.Panel
import com.likhon.nokshikeyboard.core.settings.KeyLook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The bottom row and letter hints of the Ridmik and Gboard looks (from screenshots of both, 2026-11-21). */
class KeyLookTest {

    private val two = listOf(LayoutId.ENGLISH, LayoutId.AVRO)

    private fun bottom(look: KeyLook, layouts: List<LayoutId> = two) =
        LayoutFactory(layouts, false, look).build(LayoutId.ENGLISH, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT).rows.last().keys

    private fun key(look: KeyLook, letter: String) =
        LayoutFactory(two, false, look).build(LayoutId.ENGLISH, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT)
            .rows.flatMap { it.keys }.first { it.label == letter }

    @Test fun `nokshi and ridmik put emoji before the comma`() {
        for (look in listOf(KeyLook.NOKSHI, KeyLook.RIDMIK)) {
            val b = bottom(look)
            assertEquals(KeyAction.ShowPanel(Panel.EMOJI), b[1].action)
            assertEquals(",", b[2].label)
            assertTrue(b.none { it.label == "Ctrl" })
        }
    }

    @Test fun `gboard puts the comma before emoji`() {
        val b = bottom(KeyLook.GBOARD)
        assertEquals(",", b[1].label)
        assertEquals(KeyAction.ShowPanel(Panel.EMOJI), b[2].action)
        assertTrue(b.none { it.label == "Ctrl" })
    }

    @Test fun `ridmik space bar shows arrows when there is a language to slide to`() {
        assertEquals("◂  English  ▸", bottom(KeyLook.RIDMIK).first { it.action == KeyAction.Space }.label)
        assertEquals("English", bottom(KeyLook.RIDMIK, listOf(LayoutId.ENGLISH)).first { it.action == KeyAction.Space }.label)
        assertEquals("English", bottom(KeyLook.NOKSHI).first { it.action == KeyAction.Space }.label)
    }

    @Test fun `ridmik letters show symbol hints and holding types them`() {
        val a = key(KeyLook.RIDMIK, "a")
        assertEquals("☰", a.hint) // long-press a selects all, in every look
        assertTrue(a.popup.isEmpty())
        assertEquals("/", key(KeyLook.RIDMIK, "m").hint)
        assertEquals("☰", key(KeyLook.NOKSHI, "a").hint)
        // The top row keeps its digits.
        assertEquals("1", key(KeyLook.RIDMIK, "q").hint)
    }

    @Test fun `long press x c a v are edit shortcuts in every look`() {
        for (look in KeyLook.entries) {
            assertEquals(KeyAction.Edit(EditCommand.CUT), key(look, "x").longPress)
            assertEquals(KeyAction.Edit(EditCommand.COPY), key(look, "c").longPress)
            assertEquals(KeyAction.Edit(EditCommand.SELECT_ALL), key(look, "a").longPress)
            assertEquals(KeyAction.Edit(EditCommand.PASTE), key(look, "v").longPress)
            for (letter in listOf("x", "c", "a", "v")) assertTrue(key(look, letter).popup.isEmpty())
        }
    }

    @Test fun `globe emoji swap is off by default and swaps when on`() {
        val off = bottom(KeyLook.NOKSHI)
        assertTrue(off.none { it.action == KeyAction.NextLayout })
        val on = LayoutFactory(two, false, KeyLook.NOKSHI, bottomGlobe = false, globeEmojiSwap = true)
            .build(LayoutId.ENGLISH, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT).rows.last().keys
        // Globe takes the emoji slot; emoji takes the globe slot after space.
        assertEquals(KeyAction.NextLayout, on[1].action)
        val space = on.indexOfFirst { it.action == KeyAction.Space }
        assertEquals(KeyAction.ShowPanel(Panel.EMOJI), on[space + 1].action)
    }
}
