package com.likhon.nokshikeyboard.core.editor

import com.likhon.nokshikeyboard.bangla.BanglaChars
import java.text.BreakIterator

/** Decides how much text one press of Backspace removes. */
object Deletion {

    /**
     * Returns the number of UTF-16 chars to delete before the cursor, given [before].
     *
     * - Bangla: one code point at a time, so `কি` → `ক` (removes only the kar), which is
     *   what Bangla typists expect. An explicit hasanta (`্` + ZWNJ) is removed as one unit.
     * - Everything else: one whole grapheme cluster, so an emoji like 👨‍👩‍👧 or a letter with a
     *   combining accent goes in one press instead of leaving broken pieces behind.
     */
    fun lengthToDelete(before: CharSequence): Int {
        val len = before.length
        if (len == 0) return 0

        val last = before[len - 1]
        if ((last == BanglaChars.ZWNJ || last == BanglaChars.ZWJ) && len >= 2 && before[len - 2] == BanglaChars.HASANTA) {
            return 2
        }

        val text = before.toString()
        val graphemes = BreakIterator.getCharacterInstance()
        graphemes.setText(text)
        val end = graphemes.last()
        var start = graphemes.previous().let { if (it == BreakIterator.DONE) 0 else it }
        // The host JDK's grapheme breaks (and some older Android ICU) split a ZWJ emoji
        // sequence (👨‍👩‍👧) at the last joiner, so one Backspace would leave a broken family
        // behind. Walk back over (ZWJ + cluster) links so the whole sequence goes in one press.
        while (start >= 1 && text[start - 1] == BanglaChars.ZWJ) {
            val prev = graphemes.preceding(start - 1).let { if (it == BreakIterator.DONE) 0 else it }
            if (prev >= start - 1) break // no progress guard
            start = prev
        }
        val clusterHasBangla = (start until end).any { i -> BanglaChars.isBangla(text[i]) }
        return if (clusterHasBangla) Character.charCount(text.codePointBefore(len)) else end - start
    }
}
