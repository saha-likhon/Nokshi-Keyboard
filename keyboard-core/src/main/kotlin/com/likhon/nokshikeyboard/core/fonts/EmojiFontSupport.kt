package com.likhon.nokshikeyboard.core.fonts

/**
 * Whether the bundled colour-emoji font can be used to draw the emoji panel on this Android.
 *
 * The bundled Noto Color Emoji is a COLRv1 font (COLR table version 1, plus an SVG table;
 * no CBDT bitmaps). Android only renders COLRv1 colour glyphs from Android 13 (API 33);
 * on older versions (a user on Android 10 reported it) every glyph draws blank — the panel
 * grid looks empty/black even though the emoji are there and tapping still inserts them.
 *
 * So: Android 13+ keeps the bundled font (same emoji on every phone); below that the panel
 * uses the phone's own system emoji font, which renders correctly on every version.
 */
object EmojiFontSupport {
    /** First Android version that renders COLRv1 colour emoji: Android 13. */
    const val BUNDLED_FONT_MIN_SDK = 33

    fun useBundledEmojiFont(sdkInt: Int): Boolean = sdkInt >= BUNDLED_FONT_MIN_SDK
}
