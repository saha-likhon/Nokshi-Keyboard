package com.likhon.nokshikeyboard.core

import android.text.InputType
import com.likhon.nokshikeyboard.core.field.FieldClassifier
import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.core.tools.TextTool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Test 3 (19 Dec 2026): applying a writing tool from the editing panel.
 *
 * The first version did SELECT_ALL and read the selection back at once. On a real
 * phone the app reports the new selection asynchronously, so with nothing selected
 * the tool silently did nothing; and because the read-back was capped at 10,000
 * characters, rewriting a longer selection would have deleted everything past the
 * cap. The whole field is now read around the cursor and replaced in place, and a
 * selection that cannot be read in full is never rewritten.
 */
class TextToolApplyTest {

    private fun controllerFor(editor: FakeEditor, field: FieldInfo = FieldInfo()): KeyboardController =
        KeyboardController(editor, clock = { 10_000L }).apply {
            updateSettings(KeyboardSettings())
            onStartInput(field, restarting = false)
        }

    @Test fun `nothing selected rewrites the whole field`() {
        val editor = FakeEditor("আমি  ভালো  আছি ।")
        controllerFor(editor).onKey(KeyAction.ApplyTextTool(TextTool.REMOVE_EXTRA_SPACES))
        assertEquals("আমি ভালো আছি।", editor.text.toString())
        // The cursor is put back, not left with the whole field selected (the next
        // key press would otherwise replace everything).
        assertEquals(editor.text.length to editor.text.length, editor.selection)
    }

    @Test fun `nothing selected numbers the whole field`() {
        val editor = FakeEditor("চাল\nডাল\nতেল")
        controllerFor(editor).onKey(KeyAction.ApplyTextTool(TextTool.NUMBER_LIST))
        assertEquals("1. চাল\n2. ডাল\n3. তেল", editor.text.toString())
    }

    @Test fun `a no-change tap leaves text and selection alone`() {
        val editor = FakeEditor("আমি ভালো আছি।")
        controllerFor(editor).onKey(KeyAction.ApplyTextTool(TextTool.REMOVE_EXTRA_SPACES))
        assertEquals("আমি ভালো আছি।", editor.text.toString())
        assertNull(editor.selection)
    }

    @Test fun `a selection is rewritten and stays selected`() {
        val editor = FakeEditor("আগে  মাঝে  পরে")
        val c = controllerFor(editor)
        editor.setSelection(3, 11)
        c.onKey(KeyAction.ApplyTextTool(TextTool.REMOVE_EXTRA_SPACES))
        assertEquals("আগে মাঝে পরে", editor.text.toString())
    }

    @Test fun `a long whole field is rewritten without losing its tail`() {
        // Well past the old 10,000-character read-back cap.
        val long = (1..3000).joinToString("\n") { "লাইন  $it" }
        val editor = FakeEditor(long)
        controllerFor(editor).onKey(KeyAction.ApplyTextTool(TextTool.REMOVE_EXTRA_SPACES))
        val expected = (1..3000).joinToString("\n") { "লাইন $it" }
        assertEquals(expected, editor.text.toString())
    }

    @Test fun `a long selection is rewritten without losing its tail`() {
        val long = (1..3000).joinToString("\n") { "লাইন  $it" }
        val editor = FakeEditor(long)
        val c = controllerFor(editor)
        editor.setSelection(0, long.length)
        c.onKey(KeyAction.ApplyTextTool(TextTool.REMOVE_EXTRA_SPACES))
        val expected = (1..3000).joinToString("\n") { "লাইন $it" }
        assertEquals(expected, editor.text.toString())
    }

    @Test fun `tools do not rewrite a code box`() {
        val editor = FakeEditor("123 456")
        val field = FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = "Verification code")
        controllerFor(editor, field).onKey(KeyAction.ApplyTextTool(TextTool.NUMBER_LIST))
        assertEquals("123 456", editor.text.toString())
    }

    @Test fun `an empty field is left alone`() {
        val editor = FakeEditor("")
        controllerFor(editor).onKey(KeyAction.ApplyTextTool(TextTool.BULLET_LIST))
        assertEquals("", editor.text.toString())
    }

    @Test fun `test 4 - tool rewrite undoes and redoes`() {
        val editor = FakeEditor("চাল\nডাল")
        val c = controllerFor(editor)
        c.onKey(KeyAction.ApplyTextTool(TextTool.NUMBER_LIST))
        assertEquals("1. চাল\n2. ডাল", editor.text.toString())
        c.onKey(KeyAction.Edit(com.likhon.nokshikeyboard.core.model.EditCommand.UNDO))
        assertEquals("চাল\nডাল", editor.text.toString())
        c.onKey(KeyAction.Edit(com.likhon.nokshikeyboard.core.model.EditCommand.REDO))
        assertEquals("1. চাল\n2. ডাল", editor.text.toString())
    }
}
