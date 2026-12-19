package com.likhon.nokshikeyboard.core.tools

import java.security.SecureRandom

/**
 * The optional writing tools (v4.0.5, all off by default; the user turns each on in
 * Settings → Typing & gestures → New tools): clean up extra spaces, number / bullet
 * lists, math and currency symbol pads, a fraction helper, a password generator and
 * a password strength checker. Pure Kotlin, so every rule is unit-tested on the PC.
 */

/** A tool that rewrites the selected text (or the whole field when nothing is selected). */
enum class TextTool {
    REMOVE_EXTRA_SPACES,
    NUMBER_LIST,
    BULLET_LIST,

    /** "3/4" → "¾" (and "1 1/2" → "1½"); fractions with no single character become "³⁄₄". */
    FRACTION_CONVERT,
}

/** Which of the optional tools are on, for the editing and clipboard panels. */
enum class ToolFeature {
    REMOVE_EXTRA_SPACES,
    NUMBER_LIST,
    BULLET_LIST,
    MATH_PAD,
    CURRENCY_PAD,
    FRACTION_HELPER,
    PASSWORD_GENERATOR,
    PASSWORD_STRENGTH,
}

object TextTools {

    fun apply(tool: TextTool, text: String): String = when (tool) {
        TextTool.REMOVE_EXTRA_SPACES -> removeExtraSpaces(text)
        TextTool.NUMBER_LIST -> numberList(text)
        TextTool.BULLET_LIST -> bulletList(text)
        TextTool.FRACTION_CONVERT -> convertFractions(text)
    }

    /**
     * Cleans up spacing: runs of spaces/tabs become one space, spaces at line starts
     * and ends go, more than one blank line becomes one, and a space before
     * punctuation (। . , ! ? ; :) is removed. A single leading/trailing space of the
     * whole text is kept, so cleaning mid-sentence doesn't glue words together.
     */
    fun removeExtraSpaces(text: String): String {
        if (text.isEmpty()) return text
        fun Char.isSpaceLike() = this == ' ' || this == '\t' || this == '\u00A0' ||
            this in '\u2000'..'\u200A' || this == '\u202F' || this == '\u205F' || this == '\u3000'
        val lead = if (text.first().isSpaceLike()) " " else ""
        val trail = if (text.last().isSpaceLike()) " " else ""
        val lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n").map { line ->
            // Ordinary and Unicode spaces collapse; ZWNJ/ZWJ (U+200C/U+200D) are not
            // spaces and stay, so Bangla conjunct shaping is never broken. The patterns
            // are compiled once (below), not per line: a 5,000-line paste took ~390 ms
            // when each line recompiled three regexes.
            line.replace(SPACE_RUN, " ")
                .replace(SPACE_BEFORE_PUNCT, "$1")
                .replace(SPACE_AFTER_OPEN, "$1")
                .trim()
        }
        // At most one blank line in a row; no blank lines at the very start or end.
        val kept = mutableListOf<String>()
        for (line in lines) {
            if (line.isEmpty() && (kept.isEmpty() || kept.last().isEmpty())) continue
            kept += line
        }
        while (kept.isNotEmpty() && kept.last().isEmpty()) kept.removeAt(kept.lastIndex)
        val body = kept.joinToString("\n")
        return if (body.isEmpty()) body else lead + body + trail
    }

    /**
     * Numbers each non-blank line: "1. …", "2. …". A line that already starts with a
     * number ("3. ", "3) ") or a bullet is renumbered, so tapping twice doesn't stack.
     * Blank lines stay blank and don't take a number.
     */
    fun numberList(text: String): String {
        var n = 0
        return text.replace("\r\n", "\n").replace('\r', '\n').split("\n").joinToString("\n") { line ->
            // A 4+ digit prefix is stripped only when it is exactly the expected
            // next number, so a 1,000-line list renumbers cleanly while a year
            // ("2026. সাল" as line 1) keeps its year.
            val body = stripListPrefix(line, expected = n + 1)
            if (body.isBlank()) "" else "${++n}. $body"
        }
    }

    /** Puts "• " before each non-blank line (existing numbers/bullets are replaced). */
    fun bulletList(text: String): String =
        text.replace("\r\n", "\n").replace('\r', '\n').split("\n").joinToString("\n") { line ->
            val body = stripListPrefix(line)
            if (body.isBlank()) "" else "• $body"
        }

    private val SPACE_RUN = Regex("[ \\t\\u00A0\\u2000-\\u200A\\u202F\\u205F\\u3000]+")
    private val SPACE_BEFORE_PUNCT = Regex(" +([।.,!?;:%)\\]])")
    private val SPACE_AFTER_OPEN = Regex("([(\\[]) +")
    private val WHITESPACE_RUN = Regex("\\s+")

    // English or Bangla numbers ("1. ", "১। ", "(২) ") and bullets; renumbering a
    // Bangla list must not stack a second prefix on it. At most three digits, so a
    // line starting with a year ("2026. সাল", "২০২৬। সাল") keeps its year.
    private val listPrefix = Regex("^\\s*(?:\\([0-9০-৯]{1,3}\\)|[0-9০-৯]{1,3}[.)।]|[-•·*▪◦])\\s+")

    private val longListPrefix = Regex("^\\s*\\(?([0-9০-৯]{4,6})[.)।]\\s+")

    private fun stripListPrefix(line: String, expected: Int = -1): String {
        val long = longListPrefix.find(line)
        if (long != null && digitsValue(long.groupValues[1]) == expected) {
            return line.substring(long.range.last + 1).trimStart()
        }
        return line.replaceFirst(listPrefix, "").trimStart()
    }

    // ------------------------------------------------------------------ fractions

    /** Fractions that have their own single character. */
    val VULGAR: Map<Pair<Int, Int>, String> = mapOf(
        (1 to 2) to "½", (1 to 3) to "⅓", (2 to 3) to "⅔",
        (1 to 4) to "¼", (3 to 4) to "¾",
        (1 to 5) to "⅕", (2 to 5) to "⅖", (3 to 5) to "⅗", (4 to 5) to "⅘",
        (1 to 6) to "⅙", (5 to 6) to "⅚",
        (1 to 7) to "⅐", (1 to 8) to "⅛", (3 to 8) to "⅜", (5 to 8) to "⅝", (7 to 8) to "⅞",
        (1 to 9) to "⅑", (1 to 10) to "⅒",
    )

    private const val SUPERSCRIPT = "⁰¹²³⁴⁵⁶⁷⁸⁹"
    private const val SUBSCRIPT = "₀₁₂₃₄₅₆₇₈₉"

    /** "3/4" as one character when there is one ("¾"), else raised/lowered ("³⁄₄"). */
    fun fraction(numerator: Int, denominator: Int): String {
        if (denominator == 0) return "$numerator/$denominator"
        // Reduce first, so 2/4 is ½ and 4/6 is ⅔, not ²⁄₄ / ⁴⁄₆.
        var a = kotlin.math.abs(numerator); var b = kotlin.math.abs(denominator)
        while (b != 0) { val r = a % b; a = b; b = r }
        val g = if (a == 0) 1 else a
        val rn = numerator / g; val rd = denominator / g
        VULGAR[rn to rd]?.let { return it }
        val top = rn.toString().map { c -> if (c.isDigit()) SUPERSCRIPT[c - '0'] else c }.joinToString("")
        val bottom = rd.toString().map { c -> if (c.isDigit()) SUBSCRIPT[c - '0'] else c }.joinToString("")
        return "$top⁄$bottom"
    }

    // An optional whole part ("1 1/2" → "1½", "১ ১/২" → "১½"); English and Bangla
    // digits both count, and the lookarounds leave dates (19/12/2026, ১৯/১২/২০২৬)
    // and chains (1/2/3) alone.
    private val fractionPattern =
        Regex("""(?<![0-9০-৯/.])([0-9০-৯]{1,3} )?([0-9০-৯]{1,3})/([0-9০-৯]{1,3})(?![0-9০-৯/])""")

    private fun digitsValue(s: String): Int =
        s.fold(0) { acc, c -> acc * 10 + if (c in '০'..'৯') c - '০' else c - '0' }

    /** Every "a/b" in [text] written as a fraction; dates like 19/12/2026 are left alone. */
    fun convertFractions(text: String): String =
        fractionPattern.replace(text) { m ->
            val a = digitsValue(m.groupValues[2])
            val b = digitsValue(m.groupValues[3])
            // A date, a ratio of big numbers, 0/x and x/x read better as typed.
            if (b == 0 || a == 0 || a == b || a > 99 || b > 99) m.value
            else m.groupValues[1].trim() + fraction(a, b)
        }

    /** The fraction pad: ready-made fractions, then the pieces to build any other. */
    val FRACTION_SYMBOLS: List<String> = listOf(
        "½", "⅓", "⅔", "¼", "¾", "⅕", "⅖", "⅗", "⅘", "⅙", "⅚", "⅛", "⅜", "⅝", "⅞", "⅒",
        "⁄", "¹", "²", "³", "⁴", "⁵", "⁶", "⁷", "⁸", "⁹", "⁰",
        "₁", "₂", "₃", "₄", "₅", "₆", "₇", "₈", "₉", "₀",
    )

    // ------------------------------------------------------------------ symbol pads

    /** Math symbols for school and everyday sums (Bangla digits are on the number pad). */
    val MATH_SYMBOLS: List<String> = listOf(
        "+", "−", "×", "÷", "=", "≠", "≈", "<", ">", "≤", "≥", "±", "∓",
        "√", "∛", "²", "³", "ⁿ", "π", "θ", "∞", "%", "‰", "°", "′", "″",
        "∠", "△", "⊥", "∥", "∴", "∵", "∈", "∉", "⊂", "∪", "∩", "∅",
        "α", "β", "γ", "δ", "λ", "μ", "σ", "φ", "ω", "Δ", "Σ", "Ω",
        "∫", "∂", "→", "⇒", "⇔", "↔", "·", "…", "(", ")", "[", "]", "{", "}",
    )

    /** Currency signs, taka first. */
    val CURRENCY_SYMBOLS: List<String> = listOf(
        "৳", "টাকা", "$", "€", "£", "₹", "¥", "₽", "₩", "₺", "₴", "₦",
        "₱", "฿", "₫", "₪", "₡", "₵", "₸", "₼", "₾", "₲", "₭", "₮",
        "¢", "¤", "﷼", "؋", "৲", "৳",
    ).distinct()

    // ------------------------------------------------------------------ passwords

    private val random = SecureRandom()

    const val PASSWORD_MIN_LENGTH = 8
    const val PASSWORD_MAX_LENGTH = 32
    const val PASSWORD_DEFAULT_LENGTH = 16

    private const val LOWER = "abcdefghjkmnpqrstuvwxyz" // no i, l, o: easy to read back
    private const val UPPER = "ABCDEFGHJKMNPQRSTUVWXYZ" // no I, O
    private const val DIGITS = "23456789" // no 0, 1
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{};:,.?"

    /**
     * A strong password of [length] characters (8–32), made on the phone with
     * [SecureRandom]: always at least one small letter, one capital, one digit and
     * one symbol, shuffled so the kinds aren't in a fixed place. Look-alike
     * characters (0/O, 1/l/I) are left out so it can be read and typed by hand.
     */
    fun generatePassword(length: Int = PASSWORD_DEFAULT_LENGTH): String {
        val n = length.coerceIn(PASSWORD_MIN_LENGTH, PASSWORD_MAX_LENGTH)
        val all = LOWER + UPPER + DIGITS + SYMBOLS
        val chars = mutableListOf(
            LOWER[random.nextInt(LOWER.length)],
            UPPER[random.nextInt(UPPER.length)],
            DIGITS[random.nextInt(DIGITS.length)],
            SYMBOLS[random.nextInt(SYMBOLS.length)],
        )
        repeat(n - chars.size) { chars += all[random.nextInt(all.length)] }
        // Fisher–Yates with the same secure source.
        for (i in chars.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val t = chars[i]; chars[i] = chars[j]; chars[j] = t
        }
        return chars.joinToString("")
    }

    /**
     * How strong [password] is, 0 (very weak) to 4 (very strong), from its length and
     * the kinds of characters in it. Common passwords and simple runs (1234, abcd,
     * aaaa, qwerty…) are marked down. This only judges; nothing is saved or sent.
     */
    fun passwordStrength(password: String): Int {
        if (password.isEmpty()) return 0
        if (password.length <= 512 && password.lowercase() in COMMON_PASSWORDS) return 0
        var score = 0
        when {
            password.length >= 16 -> score += 2
            password.length >= 12 -> score += 1
            password.length < 8 -> score -= 1
        }
        val kinds = listOf(
            password.any { it.isLowerCase() },
            password.any { it.isUpperCase() },
            // Letters with no case (Bangla, Arabic…) are a kind of their own, so a
            // Bangla password is not judged as if it were only digits and symbols.
            password.any { it.isLetter() && !it.isLowerCase() && !it.isUpperCase() },
            password.any { it.isDigit() },
            password.any { !it.isLetterOrDigit() },
        ).count { it }
        score += when (kinds) {
            4, 5 -> 2
            3 -> 1
            1 -> -1
            else -> 0
        }
        // A long passphrase of several words is strong even in one case.
        if (password.length >= 20 && password.take(256).trim().split(WHITESPACE_RUN, limit = 4).size >= 3) score += 1
        // The run/base/repeat checks judge a capped sample: the checker reads whatever
        // was copied, and a whole copied article (200k characters) took ~230 ms of
        // substring work on the UI thread. Length and kinds above use the full text.
        val sample = if (password.length > 512) password.take(512) else password
        val sampleLower = sample.lowercase()
        if (hasRun(sampleLower)) score -= 1
        if (sample.toSet().size <= 3 && password.length > 3) score -= 1
        // "Password123!", "Bangladesh123!" and exact repeats ("Aa1!Aa1!Aa1!") are
        // weak however long or mixed they look.
        if (hasCommonBase(sampleLower) || isRepeat(sample)) score = minOf(score, 1)
        return score.coerceIn(0, 4)
    }

    /** 0–4 as words for the meter (English / Bangla). */
    fun strengthLabel(score: Int): Pair<String, String> = when (score.coerceIn(0, 4)) {
        0 -> "Very weak" to "খুব দুর্বল"
        1 -> "Weak" to "দুর্বল"
        2 -> "Okay" to "মোটামুটি"
        3 -> "Strong" to "শক্ত"
        else -> "Very strong" to "খুব শক্ত"
    }

    private fun hasRun(s: String): Boolean {
        var up = 1
        var down = 1
        var same = 1
        for (i in 1 until s.length) {
            up = if (s[i] == s[i - 1] + 1) up + 1 else 1
            down = if (s[i] == s[i - 1] - 1) down + 1 else 1
            same = if (s[i] == s[i - 1]) same + 1 else 1
            if (up >= 4 || down >= 4 || same >= 4) return true
        }
        // Keyboard walks, either way along a row ("sdfg", "lkjh", "0987"…).
        val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm", "1234567890")
        return rows.any { row ->
            val reversed = row.reversed()
            (0..s.length - 4).any { i -> s.substring(i, i + 4) in row || s.substring(i, i + 4) in reversed }
        }
    }

    /** A common word making up most of the letters, leet spellings included. */
    private fun hasCommonBase(lower: String): Boolean {
        val letters = lower.map { c ->
            when (c) {
                '@', '4' -> 'a'; '0' -> 'o'; '1' -> 'l'; '3' -> 'e'; '5', '$' -> 's'; '7' -> 't'
                else -> c
            }
        }.filter { it in 'a'..'z' }.joinToString("")
        // Judge against the real letters only: leet digits (2026 -> "zozl") must
        // not inflate the denominator and hide a common word ("Dhaka2026!xyz").
        val realLetters = lower.count { it in 'a'..'z' }
        if (letters.isEmpty() || realLetters == 0) return false
        return COMMON_BASES.any { base -> base in letters && base.length * 2 >= realLetters }
    }

    /** The whole password is one short piece repeated ("Aa1!Aa1!Aa1!"). */
    private fun isRepeat(password: String): Boolean {
        if (password.length < 8) return false
        return (1..password.length / 2).any { period ->
            password.indices.all { password[it] == password[it % period] }
        }
    }

    private val COMMON_BASES = listOf(
        "password", "passwd", "bangladesh", "dhaka", "likhon", "nokshi", "saha",
        "qwerty", "iloveyou", "football", "monkey", "welcome", "admin", "letmein",
        "dragon", "master", "sunshine", "princess", "superman", "batman",
        "computer", "internet", "facebook", "youtube", "google", "samsung",
        "xiaomi", "redmi", "cricket", "argentina",
    )

    private val COMMON_PASSWORDS = setOf(
        "password", "123456", "12345678", "123456789", "12345", "123123", "111111",
        "qwerty", "abc123", "password1", "iloveyou", "admin", "welcome", "monkey",
        "football", "bangladesh", "dhaka123", "likhon", "nokshi", "saha123",
    )
}
