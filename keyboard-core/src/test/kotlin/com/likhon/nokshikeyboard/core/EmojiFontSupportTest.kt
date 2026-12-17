package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.fonts.EmojiFontSupport
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The bundled emoji font is COLRv1: blank glyphs below Android 13 (reported on Android 10 —
 * empty black emoji grid, tapping still inserted). It must only be used on API 33+, with the
 * system emoji font below that.
 */
class EmojiFontSupportTest {
    @Test
    fun `bundled COLRv1 emoji font is not used below Android 13`() {
        // minSdk 26 through Android 12 (32), including the reported Android 10 (29).
        for (sdk in 26..32) assertFalse("sdk $sdk", EmojiFontSupport.useBundledEmojiFont(sdk))
    }

    @Test
    fun `bundled emoji font is used on Android 13 and newer`() {
        for (sdk in 33..36) assertTrue("sdk $sdk", EmojiFontSupport.useBundledEmojiFont(sdk))
    }
}
