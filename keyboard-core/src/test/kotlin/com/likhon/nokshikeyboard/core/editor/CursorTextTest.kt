package com.likhon.nokshikeyboard.core.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The keyboard's own copy of the text before the cursor. */
class CursorTextTest {

    private var now = 0L
    private fun text() = CursorText { now }

    @Test fun `deleting inside the composing word keeps the copy`() {
        val c = text()
        c.reset(6) // cursor after "hello "
        c.fill("hello ")
        c.replace(0, "ka", stillComposing = true)
        assertEquals("hello ka", c.get(2000))
        c.delete(1) // backspace
        assertEquals("hello k", c.get(2000))
        // The shortened word is still composing: the next letter replaces it.
        c.replace(0, "ki", stillComposing = true)
        assertEquals("hello ki", c.get(2000))
    }

    @Test fun `deleting past the composing word drops the copy`() {
        val c = text()
        c.reset(6)
        c.fill("hello ")
        c.replace(0, "ka", stillComposing = true)
        c.delete(3) // reaches past the composing word
        assertNull(c.get(2000))
    }

    @Test fun `deleting with no composing word keeps the copy`() {
        val c = text()
        c.reset(6)
        c.fill("hello ")
        c.replace(0, "!", stillComposing = false)
        assertEquals("hello !", c.get(2000))
        c.delete(1)
        assertEquals("hello ", c.get(2000))
    }
}
