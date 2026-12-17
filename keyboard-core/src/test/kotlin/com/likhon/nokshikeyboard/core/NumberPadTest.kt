package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.field.EnterAction
import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.field.FieldKind
import com.likhon.nokshikeyboard.core.gesture.GestureAction
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.model.Panel
import com.likhon.nokshikeyboard.core.model.ToolbarItem
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The number pad in any field (user request, 2026-11-21: "a dedicated number pad"). */
class NumberPadTest {
    private val editor = FakeEditor()
    private val controller = KeyboardController(editor, clock = { 10_000L }).apply {
        updateSettings(KeyboardSettings())
        onStartInput(FieldInfo.DEFAULT, restarting = false) // an ordinary text field
    }
    private val state get() = controller.state.value
    private fun labels() = state.layout.rows.flatMap { r -> r.keys.map { it.label } }

    @Test fun `the number pad opens in an ordinary text field and closes again`() {
        assertEquals(KeyboardPage.LETTERS, state.page)
        controller.onKey(KeyAction.ToggleNumberPad)
        assertEquals(KeyboardPage.NUMBER, state.page)
        assertTrue("digits 0-9 on the pad", ('0'..'9').all { it.toString() in labels() })
        controller.onKey(KeyAction.Text("4"))
        controller.onKey(KeyAction.Text("2"))
        assertEquals("42", editor.text.toString())
        controller.onKey(KeyAction.ToggleNumberPad)
        assertEquals(KeyboardPage.LETTERS, state.page)
    }

    @Test fun `digits commit as ASCII in number phone and date fields even on the Avro layout`() {
        // Regression (17 Dec 2026): in recharge/banking amount fields the Avro layout turned
        // digits into Bangla composing text, which those fields' input filters reject, so
        // nothing was typed. Pad keys must commit plain ASCII at once in these fields.
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        for ((kind, typed, expected) in listOf(
            Triple(FieldKind.NUMBER, listOf("1", "0", "0", ".", "5"), "100.5"),
            Triple(FieldKind.PHONE, listOf("+", "8", "8", "0", "1"), "+8801"),
            Triple(FieldKind.DATETIME, listOf("1", "7", "/", "1", "2"), "17/12"),
        )) {
            editor.text.setLength(0)
            controller.onStartInput(FieldInfo(kind = kind), restarting = false)
            typed.forEach { controller.onKey(KeyAction.Text(it)) }
            assertEquals("$kind", expected, editor.text.toString())
            assertEquals("$kind: nothing left composing", null, editor.composingText)
        }
    }

    @Test fun `password PIN and raw fields commit plain text even after switching to Avro`() {
        // A PIN box is often a text-password field; it opens in English, but switching layout
        // inside it must not turn digits into composing text. Raw (no input type) likewise.
        for (field in listOf(
            FieldInfo(kind = FieldKind.TEXT, isPassword = true),
            FieldInfo(kind = FieldKind.NUMBER, isPassword = true),
            FieldInfo(kind = FieldKind.RAW),
        )) {
            editor.text.setLength(0)
            controller.onStartInput(field, restarting = false)
            controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
            listOf("1", "2", "3", "4").forEach { controller.onKey(KeyAction.Text(it)) }
            assertEquals("$field", "1234", editor.text.toString())
            assertEquals("$field: nothing composing", null, editor.composingText)
        }
    }

    @Test fun `digits commit as ASCII in a no-suggestions text field`() {
        // OTP/code boxes are often plain text fields with a digits filter the keyboard cannot
        // see; they ask for no suggestions, and their digits must not compose either.
        controller.onStartInput(FieldInfo(kind = FieldKind.TEXT, noSuggestions = true), restarting = false)
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        listOf("9", "8", "7").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("987", editor.text.toString())
        assertEquals(null, editor.composingText)
    }

    @Test fun `a digit after a composing word in a no-suggestions field keeps the word`() {
        // Claude review 17 Dec 2026: Avro "ami" is composing as আমি; pressing "5" must
        // finish that word, not replace it — commitText replaces a live composing region.
        controller.onStartInput(FieldInfo(kind = FieldKind.TEXT, noSuggestions = true), restarting = false)
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        listOf("a", "m", "i").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("আমি", editor.composingText)
        controller.onKey(KeyAction.Text("5"))
        assertEquals("আমি5", editor.text.toString())
        assertEquals(null, editor.composingText)
    }

    @Test fun `force-ascii text field commits plain ascii even on the Avro layout`() {
        controller.onStartInput(FieldInfo(kind = FieldKind.TEXT, forceAscii = true), restarting = false)
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        listOf("a", "1", "2").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("a12", editor.text.toString())
        assertEquals(null, editor.composingText)
    }

    @Test fun `bangla digit keys land as ascii in number and code fields`() {
        // National layout digit keys send Bangla digits; a 0-9 filter would drop them.
        controller.onStartInput(FieldInfo(kind = FieldKind.NUMBER), restarting = false)
        listOf("১", "০", "০").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("100", editor.text.toString())
        editor.text.setLength(0)
        controller.onStartInput(FieldInfo(kind = FieldKind.TEXT, noSuggestions = true), restarting = false)
        listOf("৯", "৮").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("98", editor.text.toString())
        assertEquals(null, editor.composingText)
    }

    @Test fun `delete in a number field deletes the digit and the selection`() {
        controller.onStartInput(FieldInfo(kind = FieldKind.NUMBER), restarting = false)
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        listOf("1", "0", "0").forEach { controller.onKey(KeyAction.Text(it)) }
        controller.onKey(KeyAction.Delete)
        assertEquals("10", editor.text.toString())
        editor.selection = 0 to 2
        controller.onKey(KeyAction.Delete)
        assertEquals("", editor.text.toString())
    }

    @Test fun `moving from composing text to a number field carries nothing over`() {
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        controller.onKey(KeyAction.Text("a"))
        controller.onKey(KeyAction.Text("m"))
        // Same view, new field kind: arrives as a restart (Compose/WebView hosts).
        editor.text.setLength(0)
        editor.finishComposing()
        controller.onStartInput(FieldInfo(kind = FieldKind.NUMBER), restarting = true)
        controller.onKey(KeyAction.Text("5"))
        assertEquals("5", editor.text.toString())
        assertEquals(null, editor.composingText)
        controller.onKey(KeyAction.Delete)
        assertEquals("", editor.text.toString())
    }

    @Test fun `done action fires from a number field`() {
        controller.onStartInput(
            FieldInfo(kind = FieldKind.NUMBER, enterAction = EnterAction.DONE),
            restarting = false,
        )
        controller.onKey(KeyAction.Text("7"))
        controller.onKey(KeyAction.Enter)
        assertEquals(listOf(EnterAction.DONE), editor.editorActions)
        assertEquals("7", editor.text.toString())
    }

    @Test fun `it opens over an open panel`() {
        controller.onKey(KeyAction.ShowPanel(Panel.EMOJI))
        assertEquals(Panel.EMOJI, state.panel)
        controller.onKey(KeyAction.ToggleNumberPad)
        assertEquals(Panel.NONE, state.panel)
        assertEquals(KeyboardPage.NUMBER, state.page)
    }

    @Test fun `it opens from the symbols page too`() {
        controller.onKey(KeyAction.SwitchPage(KeyboardPage.SYMBOLS))
        controller.onKey(KeyAction.ToggleNumberPad)
        assertEquals(KeyboardPage.NUMBER, state.page)
    }

    @Test fun `holding ?123 opens the number pad, in English and Bangla`() {
        for (layout in listOf(LayoutId.ENGLISH, LayoutId.NATIONAL, LayoutId.AVRO)) {
            controller.onKey(KeyAction.SelectLayout(layout))
            controller.onKey(KeyAction.SwitchPage(KeyboardPage.LETTERS))
            val pageKey = state.layout.rows.last().keys.first()
            assertEquals("$layout: the ?123 key", KeyAction.SwitchPage(KeyboardPage.SYMBOLS), pageKey.action)
            assertEquals("$layout: hold for the pad", KeyAction.ToggleNumberPad, pageKey.longPress)
        }
    }

    @Test fun `it is in the top bar and can be a gesture`() {
        assertTrue(ToolbarItem.NUMBER_PAD in ToolbarItem.DEFAULT)
        assertEquals(ToolbarItem.NUMBER_PAD, ToolbarItem.fromStorageKey("numpad"))
        assertEquals(listOf(KeyAction.ToggleNumberPad), GestureAction.NUMBER_PAD.toKeyActions(null, LayoutId.ENGLISH))
    }
}
