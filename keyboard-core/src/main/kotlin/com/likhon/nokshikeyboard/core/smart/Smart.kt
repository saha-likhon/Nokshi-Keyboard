package com.likhon.nokshikeyboard.core.smart

/** v4: emoji size, custom font, spelling, prefix and smart ranking. Pure Kotlin. */
enum class EmojiSize(val id: String, val scale: Float, val columns: Int) {
    SMALL("small", 0.85f, 9), MEDIUM("medium", 1.0f, 8), LARGE("large", 1.25f, 7), XLARGE("xlarge", 1.5f, 6);
    companion object { fun byId(id: String?) = entries.firstOrNull { it.id == id } ?: MEDIUM }
}

data class CustomFont(val family: String = "", val fileName: String = "", val scale: Float = 1.0f, val bold: Boolean = false) {
    val isCustom get() = fileName.isNotBlank()
    fun clamped() = copy(scale = scale.coerceIn(0.8f, 1.4f))
    companion object {
        val SUPPORTED = listOf("ttf", "otf", "ttc")
        fun isSupported(name: String) = SUPPORTED.any { name.lowercase().endsWith("." + it) }
    }
}

object Prefix {
    fun matches(prefix: String, words: List<String>, limit: Int = 8): List<String> {
        if (prefix.isBlank()) return emptyList()
        val p = prefix.lowercase()
        return words.filter { it.lowercase().startsWith(p) && it.lowercase() != p }
            .sortedBy { it.length }.take(limit)
    }
    fun commonPrefix(words: List<String>): String {
        if (words.isEmpty()) return ""
        var p = words.first()
        for (w in words.drop(1)) { while (!w.startsWith(p)) { if (p.isEmpty()) return ""; p = p.dropLast(1) } }
        return p
    }
}

object Spelling {
    fun distance(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
        }
        return dp[a.length][b.length]
    }
    fun isCorrect(word: String, dictionary: Set<String>) = word.lowercase() in dictionary
    fun suggestions(word: String, dictionary: Collection<String>, limit: Int = 3): List<String> {
        if (word.isBlank() || isCorrect(word, dictionary.toSet())) return emptyList()
        val max = if (word.length <= 4) 1 else 2
        return dictionary.map { it to distance(word.lowercase(), it.lowercase()) }
            .filter { it.second in 1..max }.sortedBy { it.second }.take(limit).map { it.first }
    }
}

object Smart {
    /** Rank: exact prefix first, then frequency, then shorter words. */
    fun rank(prefix: String, candidates: Map<String, Int>, limit: Int = 3): List<String> {
        val p = prefix.lowercase()
        return candidates.entries.sortedWith(
            compareByDescending<Map.Entry<String, Int>> { it.key.lowercase().startsWith(p) }
                .thenByDescending { it.value }.thenBy { it.key.length }
        ).take(limit).map { it.key }
    }
    fun capitaliseAfterSentence(text: String): Boolean {
        val t = text.trimEnd()
        return t.isEmpty() || t.last() in ".!?।"
    }
    fun smartPunctuation(text: String): String = text
        .replace("...", "…").replace("--", "—")
        .replace(Regex("\\s+([,.!?])"), "$1")
}
