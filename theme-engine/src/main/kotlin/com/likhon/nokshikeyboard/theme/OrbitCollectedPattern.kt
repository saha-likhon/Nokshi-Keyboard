package com.likhon.nokshikeyboard.theme

/** A built-in per-key colour pattern that cannot be represented by one key colour. */
enum class KeyPattern {
    /** The collected Orbit theme's red/grey/light-grey key mosaic. */
    ORBIT_COLLECTED,
}

/** Background and label colours for one patterned key. */
data class PatternKeyColour(val background: Int, val foreground: Int)

/**
 * Orbit as collected for v4.0.5 ("Orbit Theme collected from Orbit Board").
 *
 * The supplied .bornothemepack is not a near-black keyboard with a blue Enter:
 * almost every key has its own override in a red, mid-grey, slate and light-grey
 * mosaic on #101318. These are the pack's exact colours. Latin letters, digits
 * and the named special keys use their pack overrides; other scripts follow the
 * same mosaic by key position, so জাতীয়, প্রভাত, Arabic and the rest still look
 * like Orbit instead of falling back to plain near-black keys.
 */
object OrbitCollectedPattern {
    const val BACKGROUND = 0xFF101318.toInt()
    const val BASE_KEY = 0xFF191C21.toInt()
    const val FUNCTION_KEY = 0xFF242428.toInt()
    const val RED = 0xFFCE2810.toInt()
    const val MID_GREY = 0xFF727679.toInt()
    const val SLATE = 0xFF41454E.toInt()
    const val LIGHT_GREY = 0xFFADACB4.toInt()
    const val LIGHT_TEXT = 0xFFEFE7E5.toInt()
    const val DARK_TEXT = 0xFF191C21.toInt()
    const val FUNCTION_TEXT = 0xFFC7C9D1.toInt()
    const val SHIFT_ACTIVE = 0xFF4999FD.toInt()
    const val PRESSED = 0xFFEFE7E5.toInt()

    private fun light() = PatternKeyColour(LIGHT_GREY, DARK_TEXT)
    private fun red() = PatternKeyColour(RED, LIGHT_TEXT)
    private fun mid() = PatternKeyColour(MID_GREY, LIGHT_TEXT)
    private fun slate() = PatternKeyColour(SLATE, LIGHT_TEXT)

    /** Exact per-key overrides from the pack, keyed by the key's label. */
    private val byLabel: Map<String, PatternKeyColour> = buildMap {
        fun put(colour: PatternKeyColour, labels: String) =
            labels.split(' ').forEach { put(it, colour) }
        put(slate(), "1 7 e f j n p x y .")
        put(red(), "2 6 8 c k o r s")
        put(mid(), "0 3 5 b d h i q t z ,")
        put(light(), "4 9 a g l m u v w")
    }

    /** The pack's mosaic by position, for scripts whose labels the pack does not name. */
    private val byPosition: List<List<PatternKeyColour>> = listOf(
        // q w e r t y u i o p
        listOf(mid(), light(), slate(), red(), mid(), slate(), light(), mid(), red(), slate()),
        // a s d f g h j k l
        listOf(light(), red(), mid(), slate(), light(), mid(), slate(), red(), light()),
        // z x c v b n m
        listOf(mid(), slate(), red(), light(), mid(), slate(), light()),
    )

    private val digitLabels: Map<String, String> = buildMap {
        val western = "1234567890"
        listOf("১২৩৪৫৬৭৮৯০", "१२३४५६७८९०", "١٢٣٤٥٦٧٨٩٠", "۱۲۳۴۵۶۷۸۹۰").forEach { digits ->
            digits.forEachIndexed { i, digit -> put(digit.toString(), western[i].toString()) }
        }
    }

    /**
     * The colour for one key. [style] is the key style's name (CHARACTER, SHIFT,
     * DELETE, SPACE, ENTER, ENTER_ACTION or FUNCTION); [row] counts letter rows
     * from 0 (a number row above them is not counted) and [col] is the key's
     * index in its row. [shiftActive] paints Shift the pack's active blue.
     */
    fun colourFor(
        label: String,
        style: String,
        row: Int,
        col: Int,
        shiftActive: Boolean = false,
    ): PatternKeyColour = when (style) {
        "SHIFT" -> if (shiftActive) PatternKeyColour(SHIFT_ACTIVE, DARK_TEXT) else red()
        "DELETE", "SPACE" -> slate()
        "ENTER", "ENTER_ACTION" -> red()
        "FUNCTION" -> when {
            label.startsWith("?") -> slate()
            label == "," -> mid()
            // The language/globe key is light grey in the pack.
            label.contains("🌐") || label.contains("◎") -> light()
            else -> PatternKeyColour(FUNCTION_KEY, FUNCTION_TEXT)
        }
        else -> {
            val key = digitLabels[label] ?: label.lowercase()
            // Letters and combining vowel signs (ৃ, া, ি …) follow the mosaic by
            // position; plain symbols keep the pack's near-black base key.
            byLabel[key] ?: if (label.firstOrNull()?.let {
                    it.isLetter() || it.category == CharCategory.NON_SPACING_MARK ||
                        it.category == CharCategory.COMBINING_SPACING_MARK
                } == true) {
                val patternRow = byPosition[row.mod(byPosition.size)]
                patternRow[col.mod(patternRow.size)]
            } else {
                PatternKeyColour(BASE_KEY, LIGHT_TEXT)
            }
        }
    }
}
