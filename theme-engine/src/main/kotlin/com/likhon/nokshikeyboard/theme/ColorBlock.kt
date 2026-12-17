package com.likhon.nokshikeyboard.theme

/**
 * রঙিন ব্লক (Color Block): per-key colours sampled from the user's screenshots
 * (black #1C1D21, cream #EAE7E2, red #C23635, blue #2A5188, mustard #E2B538 on pure black).
 * Colour is mapped by key label exactly as in the screenshots; unmapped keys fall back
 * to the screenshot position pattern.
 */
object ColorBlock {
    const val BLACK = 0xFF1C1D21.toInt()
    const val CREAM = 0xFFEAE7E2.toInt()
    const val RED = 0xFFC23635.toInt()
    const val BLUE = 0xFF2A5188.toInt()
    const val YELLOW = 0xFFE2B538.toInt()

    private val byLabel: Map<String, Int> = buildMap {
        fun put(colour: Int, labels: String) = labels.split(' ').forEach { put(it, colour) }
        // English QWERTY (screenshot 2)
        put(YELLOW, "q o g x m"); put(BLUE, "w y d k b"); put(BLACK, "e p f l z n")
        put(CREAM, "r u a h c"); put(RED, "t i s j v")
        // Digits & symbols page 1 (screenshot 3)
        put(BLACK, "1 6 $ - ("); put(RED, "2 7 @ &"); put(BLUE, "3 8 # ?")
        put(YELLOW, "4 + ) / ="); put(CREAM, "5 9 _")
        // Symbols page 2 (screenshot 4)
        put(YELLOW, "§ %"); put(BLUE, "π € ✓"); put(RED, "√ × ™ ]")
        put(CREAM, "÷ ["); put(BLACK, "Δ")
        // জাতীয় ক্লাসিক (screenshot 5) + প্রভাত (screenshot 1), by label
        put(YELLOW, "ং ঘ ও ঐ"); put(CREAM, "ফ ঝ ক্ষ এ প")
        put(BLACK, "ট ড় ভ ধ ব স"); put(RED, "ঠ ঞ অ খ র হ ক ল")
        put(BLUE, "ছ থ ন ি")
        put(YELLOW, "শ ম য"); put(CREAM, "আ")
    }

    /** Screenshot position pattern (English rows), for keys not in [byLabel]. */
    private val byPosition = listOf(
        listOf(YELLOW, BLUE, BLACK, CREAM, RED, BLUE, CREAM, RED, YELLOW, BLACK),
        listOf(CREAM, RED, BLUE, BLACK, YELLOW, CREAM, RED, BLUE, BLACK),
        listOf(YELLOW, BLACK, YELLOW, CREAM, RED, BLUE, BLACK, YELLOW, CREAM),
        listOf(RED, BLUE, CREAM, BLACK, BLACK, RED),
    )

    fun colourFor(label: String, row: Int, col: Int): Int =
        byLabel[label.lowercase()] ?: byLabel[label]
            ?: byPosition.getOrNull(row)?.getOrNull(col)
            ?: byPosition[row % byPosition.size][col % byPosition[row % byPosition.size].size]

    /** Glyph colour on a block: black on yellow/cream, cream on red/blue/black (as screenshot). */
    fun textFor(colour: Int): Int = if (colour == YELLOW || colour == CREAM) BLACK else CREAM
}
