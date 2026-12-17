package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.layout.LayoutFactory
import com.likhon.nokshikeyboard.core.model.EditCommand
import com.likhon.nokshikeyboard.core.model.Key
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.settings.KeyLook
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Corner symbols on the English letters (v4.0.4 item 4): off by default, when the C/X/V/A
 * long-press editing shortcuts work; on, every letter shows its symbol in the corner and
 * holding types it, and those shortcuts are off. The two share the same long-press.
 */
class CornerSymbolsTest {

    private val expected = mapOf(
        'q' to "1", 'w' to "2", 'e' to "3", 'r' to "4", 't' to "5",
        'y' to "6", 'u' to "7", 'i' to "8", 'o' to "9", 'p' to "0",
        'a' to "@", 's' to "#", 'd' to "$", 'f' to "%", 'g' to "&",
        'h' to "-", 'j' to "+", 'k' to "(", 'l' to ")",
        'z' to "*", 'x' to "\"", 'c' to "'", 'v' to ":", 'b' to ";",
        'n' to "!", 'm' to "?",
    )

    private fun letters(
        cornerSymbols: Boolean,
        id: LayoutId = LayoutId.ENGLISH,
        shifted: Boolean = false,
        look: KeyLook = KeyLook.NOKSHI,
        numberRow: Boolean = false,
    ): Map<Char, Key> =
        LayoutFactory(LayoutId.entries, numberRow, look, cornerSymbols = cornerSymbols)
            .build(id, KeyboardPage.LETTERS, shifted, FieldInfo.DEFAULT)
            .rows.flatMap { it.keys }
            .filter { it.label.length == 1 && it.label[0].lowercaseChar() in 'a'..'z' }
            .associateBy { it.label[0].lowercaseChar() }

    @Test fun `corner symbols are off by default`() {
        assertFalse(KeyboardSettings().cornerSymbols)
    }

    @Test fun `on - every english letter shows its corner symbol and holding types it`() {
        for (look in KeyLook.entries) {
            val keys = letters(cornerSymbols = true, look = look)
            assertEquals("$look", expected.keys, keys.keys)
            for ((letter, symbol) in expected) {
                val key = keys.getValue(letter)
                assertEquals("$look $letter hint", symbol, key.hint)
                assertEquals("$look $letter hold", KeyAction.Text(symbol), key.longPress)
                // A plain tap still types the letter itself.
                assertEquals("$look $letter tap", KeyAction.Text(letter.toString()), key.action)
                assertTrue("$look $letter popup", key.popup.isEmpty())
            }
        }
    }

    @Test fun `on - shifted letters keep the same corner symbols`() {
        val keys = letters(cornerSymbols = true, shifted = true)
        for ((letter, symbol) in expected) {
            val key = keys.getValue(letter)
            assertEquals("$letter label", letter.uppercase(), key.label)
            assertEquals("$letter hint", symbol, key.hint)
            assertEquals("$letter hold", KeyAction.Text(symbol), key.longPress)
            assertEquals("$letter tap", KeyAction.Text(letter.uppercase()), key.action)
        }
    }

    @Test fun `on - the c x v a editing shortcuts are off`() {
        val keys = letters(cornerSymbols = true)
        // Holding them types their corner symbol now, never copy/cut/paste/select-all.
        assertEquals(KeyAction.Text("@"), keys.getValue('a').longPress)
        assertEquals(KeyAction.Text("\""), keys.getValue('x').longPress)
        assertEquals(KeyAction.Text("'"), keys.getValue('c').longPress)
        assertEquals(KeyAction.Text(":"), keys.getValue('v').longPress)
        assertTrue(keys.values.none { it.longPress is KeyAction.Edit })
    }

    @Test fun `on - the mapping holds with the number row too`() {
        val keys = letters(cornerSymbols = true, numberRow = true)
        for ((letter, symbol) in expected) {
            assertEquals("$letter hint", symbol, keys.getValue(letter).hint)
            assertEquals("$letter hold", KeyAction.Text(symbol), keys.getValue(letter).longPress)
        }
    }

    @Test fun `off - the c x v a long-press shortcuts work and no corner symbol is typed`() {
        for (look in KeyLook.entries) {
            val keys = letters(cornerSymbols = false, look = look)
            assertEquals("$look a", KeyAction.Edit(EditCommand.SELECT_ALL), keys.getValue('a').longPress)
            assertEquals("$look x", KeyAction.Edit(EditCommand.CUT), keys.getValue('x').longPress)
            assertEquals("$look c", KeyAction.Edit(EditCommand.COPY), keys.getValue('c').longPress)
            assertEquals("$look v", KeyAction.Edit(EditCommand.PASTE), keys.getValue('v').longPress)
            // No letter holds to type its corner symbol while the setting is off.
            for ((letter, symbol) in expected) {
                assertTrue(
                    "$look $letter must not hold-type $symbol",
                    keys.getValue(letter).longPress != KeyAction.Text(symbol),
                )
            }
        }
    }

    @Test fun `bangla layouts are untouched whether the setting is on or off`() {
        // Avro shares the QWERTY grid with English: its keys, hints, popups and the
        // C/X/V/A shortcuts must be exactly the same in both states.
        val avroOff = LayoutFactory(LayoutId.entries, cornerSymbols = false)
            .build(LayoutId.AVRO, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT)
        val avroOn = LayoutFactory(LayoutId.entries, cornerSymbols = true)
            .build(LayoutId.AVRO, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT)
        assertEquals(avroOff, avroOn)
        val avroKeys = letters(cornerSymbols = true, id = LayoutId.AVRO)
        assertEquals(KeyAction.Edit(EditCommand.COPY), avroKeys.getValue('c').longPress)
        assertEquals(KeyAction.Edit(EditCommand.SELECT_ALL), avroKeys.getValue('a').longPress)

        for (id in listOf(LayoutId.NATIONAL, LayoutId.PROBHAT, LayoutId.GBOARD)) {
            val off = LayoutFactory(LayoutId.entries, cornerSymbols = false)
                .build(id, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT)
            val on = LayoutFactory(LayoutId.entries, cornerSymbols = true)
                .build(id, KeyboardPage.LETTERS, false, FieldInfo.DEFAULT)
            assertEquals("$id", off, on)
        }
    }

    @Test fun `the controller rebuilds the english layout when the setting flips`() {
        val editor = FakeEditor().apply { capSentences = false }
        val controller = KeyboardController(editor, clock = { 0L }).apply {
            updateSettings(KeyboardSettings(autoCapitalize = false, defaultLayout = LayoutId.ENGLISH))
            onStartInput(FieldInfo.DEFAULT, restarting = false)
            onKey(KeyAction.SelectLayout(LayoutId.ENGLISH))
        }
        fun key(label: String) = controller.state.value.layout.rows.flatMap { it.keys }
            .first { it.label.equals(label, ignoreCase = true) }

        // Off (default): shortcut on, corner symbols not drawn.
        assertFalse(controller.state.value.cornerSymbols)
        assertEquals(KeyAction.Edit(EditCommand.COPY), key("c").longPress)

        controller.updateSettings(
            KeyboardSettings(autoCapitalize = false, defaultLayout = LayoutId.ENGLISH, cornerSymbols = true),
        )
        assertTrue(controller.state.value.cornerSymbols)
        assertEquals("'", key("c").hint)
        assertEquals(KeyAction.Text("'"), key("c").longPress)
        assertEquals("@", key("a").hint)
        assertEquals(KeyAction.Text("@"), key("a").longPress)

        // Holding C types its symbol; a plain tap still types the letter.
        controller.onKey(key("c").longPress!!)
        assertEquals("'", editor.text.toString())
        controller.onKey(key("c").action)
        assertEquals("'c", editor.text.toString())

        // Back off: the shortcut returns.
        controller.updateSettings(KeyboardSettings(autoCapitalize = false, defaultLayout = LayoutId.ENGLISH))
        assertFalse(controller.state.value.cornerSymbols)
        assertEquals(KeyAction.Edit(EditCommand.COPY), key("c").longPress)
    }
}
