package com.likhon.nokshikeyboard.core.layout

import com.likhon.nokshikeyboard.core.field.EnterAction
import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.field.FieldKind
import com.likhon.nokshikeyboard.core.model.Key
import com.likhon.nokshikeyboard.core.model.EditCommand
import com.likhon.nokshikeyboard.core.gesture.GestureZone
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.KeyIcon
import com.likhon.nokshikeyboard.core.model.KeyRow
import com.likhon.nokshikeyboard.core.model.KeyStyle
import com.likhon.nokshikeyboard.core.model.KeyboardLayout
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.model.Panel
import com.likhon.nokshikeyboard.core.model.PopupItem

/**
 * Builds the key grids for every layout and page.
 *
 * Built layouts are cached: they depend only on the inputs of [build], and rebuilding on
 * every key press would allocate in the typing path.
 */
class LayoutFactory(
    private val available: List<LayoutId> = LayoutId.entries,
    /** Show a row of digits above the letters (then digits leave the top row's long-press). */
    private val numberRow: Boolean = false,
    /** Bottom row, space bar and letter hints like Nokshi, Ridmik or Gboard. */
    private val look: com.likhon.nokshikeyboard.core.settings.KeyLook = com.likhon.nokshikeyboard.core.settings.KeyLook.NOKSHI, private val bottomGlobe: Boolean = false,
    /** Swap globe/emoji bottom-row positions; also shows the globe. Off by default. */
    private val globeEmojiSwap: Boolean = false,
    /**
     * English letters show a corner symbol (Q1 W2 … A@ S# …) and holding types it, instead of
     * the C/X/V/A long-press editing shortcuts. Off by default; English layout only.
     */
    private val cornerSymbols: Boolean = false,
) {

    private data class CacheKey(val id: LayoutId, val page: KeyboardPage, val shifted: Boolean, val bottom: BottomVariant)

    /** The parts of the field that change the bottom row. */
    private data class BottomVariant(val kind: FieldKind, val enter: EnterAction, val password: Boolean)

    private val cache = HashMap<CacheKey, KeyboardLayout>()

    fun build(id: LayoutId, page: KeyboardPage, shifted: Boolean, field: FieldInfo): KeyboardLayout {
        val key = CacheKey(id, page, shifted && page == KeyboardPage.LETTERS, BottomVariant(field.kind, field.enterAction, field.isPassword))
        return cache.getOrPut(key) { create(key.id, key.page, key.shifted, field) }
    }

    private fun create(id: LayoutId, page: KeyboardPage, shifted: Boolean, field: FieldInfo): KeyboardLayout {
        val enter = enterKey(field.enterAction)
        return when (page) {
            KeyboardPage.NUMBER -> numberPad(lettersKey(id), enter)
            KeyboardPage.PHONE -> phonePad(lettersKey(id), enter)
            KeyboardPage.LETTERS -> when (id) {
                LayoutId.ENGLISH -> qwerty(LayoutId.ENGLISH, shifted, field, enter)
                LayoutId.AVRO -> qwerty(LayoutId.AVRO, shifted, field, enter)
                LayoutId.NATIONAL -> national(shifted, field, enter)
                LayoutId.PROBHAT -> probhat(shifted, field, enter)
                LayoutId.GBOARD -> gboard(shifted, field, enter)
                LayoutId.SANSKRIT -> sanskrit(shifted, field, enter); LayoutId.NEPALI, LayoutId.CHAKMA, LayoutId.SYLHETI, LayoutId.GERMAN, LayoutId.SPANISH, LayoutId.PORTUGUESE, LayoutId.CHINESE, LayoutId.JAPANESE -> PackLayouts.build(id, shifted, enter); LayoutId.BORNOKROMIK -> gboard(shifted, field, enter); LayoutId.NATIONAL_2018 -> national(shifted, field, enter); LayoutId.HINDI -> sanskrit(shifted, field, enter); LayoutId.ARABIC_HARAKAT -> arabicHarakat(shifted, field, enter); LayoutId.URDU -> urdu(shifted, field, enter)
            }
            KeyboardPage.SYMBOLS -> symbols(id, field, enter)
            KeyboardPage.SYMBOLS_MORE -> moreSymbols(id, field, enter)
        }
    }

    // ---------------------------------------------------------------- English

    /**
     * QWERTY letters, used by English and by Avro (which types Roman keys and converts them).
     * Avro gets no accented letters on long-press: they mean nothing to its rules.
     */
    private fun qwerty(id: LayoutId, shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout {
        val accents = id == LayoutId.ENGLISH
        fun letter(c: Char, digit: Char? = null): Key {
            val label = if (shifted) c.uppercase() else c.toString()
            // Corner symbols (setting, English only): the corner shows the symbol and holding
            // the key types it straight away. A tap still types the letter. While this is on,
            // the C/X/V/A long-press editing shortcuts below are off — same long-press.
            val corner = if (cornerSymbols && id == LayoutId.ENGLISH) CORNER_SYMBOLS[c] else null
            if (corner != null) {
                return Key(
                    label, KeyAction.Text(label), hint = corner,
                    longPress = KeyAction.Text(corner),
                )
            }
            // Ridmik shows a symbol in the corner of the lower letters; holding types it.
            val symbol = if (look == com.likhon.nokshikeyboard.core.settings.KeyLook.RIDMIK) RIDMIK_SYMBOL_HINTS[c] else null
            val extras = buildList {
                if (digit != null) add(digit.toString())
                if (symbol != null) add(symbol)
                if (accents) ACCENTS[c]?.forEach { add(if (shifted) it.uppercase() else it) }
            }
            // Editing shortcuts on long-press in every look: x cuts, c copies, a selects all, v pastes.
            val shortcut = when (c) {
                'x' -> KeyAction.Edit(EditCommand.CUT)
                'c' -> KeyAction.Edit(EditCommand.COPY)
                'v' -> KeyAction.Edit(EditCommand.PASTE)
            'a' -> KeyAction.Edit(EditCommand.SELECT_ALL)
                else -> null
            }
            return Key(
                label, KeyAction.Text(label), hint = when (c) { 'x' -> "✂"; 'c' -> "⧉"; 'a' -> "☰"; 'v' -> "📋"; else -> digit?.toString() ?: symbol },
                popup = if (shortcut != null) emptyList() else extras.map { PopupItem(it, KeyAction.Text(it)) },
                longPress = shortcut,
            )
        }
        val row1 = "qwertyuiop".mapIndexed { i, c -> letter(c, if (numberRow) null else DIGITS[i]) }
        val row2 = "asdfghjkl".map { letter(it) }
        val row3 = listOf(shiftKey()) + "zxcvbnm".map { letter(it) } + deleteKey()
        val digits = if (numberRow) listOf(KeyRow(DIGITS.map { textKey(it.toString(), SYMBOL_EXTRAS[it.toString()].orEmpty()) })) else emptyList()
        return KeyboardLayout(digits + listOf(KeyRow(row1), KeyRow(row2), KeyRow(row3), bottomRow(id, field, enter, "?123", KeyboardPage.SYMBOLS)))
    }

    // ---------------------------------------------------------------- National (জাতীয়)

    private fun national(shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout {
        val primary = if (shifted) NationalKeyMap.SHIFT else NationalKeyMap.NORMAL
        val other = if (shifted) NationalKeyMap.NORMAL else NationalKeyMap.SHIFT
        val hints = if (shifted) NationalKeyMap.SHIFT_HINTS else NationalKeyMap.HINTS
        val rows = primary.indices.map { r ->
            val keys = primary[r].indices.map { k ->
                val label = primary[r][k]
                val hint = hints[r][k]
                val digit = if (r == 0 && !numberRow) BANGLA_DIGITS[k].toString() else null
                // Long-press: the corner hint first (so press-and-release types it), then the
                // key's other shift state, the digit, and any extras.
                val choices = (listOfNotNull(hint, other[r][k], digit) + NationalKeyMap.EXTRAS[label].orEmpty())
                    .distinct()
                    .filter { it != label }
                Key(label, KeyAction.Text(label), hint = hint, popup = choices.map { PopupItem(it, KeyAction.Text(it)) })
            }
            if (r == 2) listOf(shiftKey()) + keys + deleteKey() else keys
        }
        val digits = if (numberRow) listOf(KeyRow(BANGLA_DIGITS.mapIndexed { i, d -> textKey(d.toString(), listOf(DIGITS[i].toString())) })) else emptyList()
        return KeyboardLayout(digits + rows.map { KeyRow(it) } + bottomRow(LayoutId.NATIONAL, field, enter, "?১২৩", KeyboardPage.SYMBOLS))
    }

    // ---------------------------------------------------------------- Probhat (প্রভাত)

    /**
     * Probhat on a 12-key grid ([ProbhatKeyMap]), as the user's reference keyboard has it: 12
     * letters, 9 wider letters (1.2 units each), then shift, 9 letters and delete. A key's corner
     * shows its first long-press choice (mostly the shifted letter); the first ten keys of the top
     * row also hold the Bangla digits when there is no number row.
     */
    private fun probhat(shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout {
        val primary = if (shifted) ProbhatKeyMap.SHIFT else ProbhatKeyMap.NORMAL
        val other = if (shifted) ProbhatKeyMap.NORMAL else ProbhatKeyMap.SHIFT
        val rows = primary.indices.map { r ->
            val width = if (r == 1) ProbhatKeyMap.MIDDLE_ROW_WIDTH else 1f
            val keys = primary[r].indices.map { k ->
                val label = primary[r][k]
                val hint = ProbhatKeyMap.hint(label, other[r][k], shifted)
                val digit = if (r == 0 && k < BANGLA_DIGITS.size && !numberRow) BANGLA_DIGITS[k].toString() else null
                val choices = (listOfNotNull(hint, other[r][k], digit) + ProbhatKeyMap.EXTRAS[label].orEmpty())
                    .distinct()
                    .filter { it != label }
                Key(label, KeyAction.Text(label), width = width, hint = hint, popup = choices.map { PopupItem(it, KeyAction.Text(it)) })
            }
            if (r == 2) listOf(shiftKey()) + keys + deleteKey() else keys
        }
        val digits = if (numberRow) listOf(KeyRow(BANGLA_DIGITS.mapIndexed { i, d -> textKey(d.toString(), listOf(DIGITS[i].toString())) })) else emptyList()
        // The grid is 12 keys wide: the space bar takes the two extra units.
        return KeyboardLayout(digits + rows.map { KeyRow(it) } + bottomRow(LayoutId.PROBHAT, field, enter, "?১২৩", KeyboardPage.SYMBOLS, extraSpace = 2f))
    }

    // ---------------------------------------------------------------- Gboard "বাংলা (বাংলাদেশ)"

    /**
     * Gboard's "বাংলা (বাংলাদেশ)" (v1.0.3, update list #1): the layout Likhon's sister uses,
     * copied from her screenshot — 10 keys wide, alphabetical rows (vowels, then the consonants
     * in varnamala order), delete at the end of row 5. Two keys show a dotted circle in the
     * label (্য, ঁ) but type the bare sign, so [GboardKeyMap.typed] strips it for the action.
     * Shift is derived, not screenshotted: the vowel row shifts to the vowel signs (া ি ী ু ূ
     * ৃ ে ৈ ো ৌ), and each consonant shifts to the next letter in its row (ক→খ, গ→ঘ, চ→ছ …,
     * like National/Probhat's unaspirated→aspirated pairs); the last key of a row shifts to its
     * National partner (ঞ→ং, ষ→স, ঁ→ঃ). Long-press is verified from her screen recording:
     * a consonant offers its vowel-sign forms, a vowel offers the whole vowel row.
     */
    private fun gboard(shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout {
        val primary = if (shifted) GboardKeyMap.SHIFT else GboardKeyMap.NORMAL
        val other = if (shifted) GboardKeyMap.NORMAL else GboardKeyMap.SHIFT
        val rows = primary.indices.map { r ->
            val keys = primary[r].indices.map { k ->
                val label = primary[r][k]
                val typedLabel = GboardKeyMap.typed(label)
                // The corner letter is the other layer's key. Row 5 shifts like the
                // others: each key shifts to the next letter in its row (স→হ, …, ৎ→্য,
                // ্‌য→ক্ষ, ক্ষ→ঁ, ঁ→ঃ), so every letter key shows a corner letter.
                val hint = other[r][k].takeIf { it != label }
                val digit = if (r == 0 && !numberRow) BANGLA_DIGITS[k].toString() else null
                // Long-press: the corner letter first, then the other shift state, the digit,
                // then the key's extras (vowel-sign forms for a consonant, the vowel row for
                // a vowel). Popup labels stay as shown; their actions type the bare string.
                val choices = (listOfNotNull(hint, other[r][k], digit) + GboardKeyMap.EXTRAS[typedLabel].orEmpty())
                    .distinct()
                    .filter { it != label }
                Key(
                    label, KeyAction.Text(typedLabel), hint = hint,
                    popup = choices.map { PopupItem(it, KeyAction.Text(GboardKeyMap.typed(it))) },
                )
            }
            when (r) {
                // Gboard exactly (v2.0.0): shift starts row 4 (প…ষ), delete ends row 5
                // only — row 3 (ট…ন) has neither.
                3 -> listOf(shiftKey()) + keys
                4 -> keys + deleteKey()
                else -> keys
            }
        }
        val digits = if (numberRow) listOf(KeyRow(BANGLA_DIGITS.mapIndexed { i, d -> textKey(d.toString(), listOf(DIGITS[i].toString())) })) else emptyList()
        return KeyboardLayout(digits + rows.map { KeyRow(it) } + bottomRow(LayoutId.GBOARD, field, enter, "?১২৩", KeyboardPage.SYMBOLS))
    }

    // ---------------------------------------------------------------- Sanskrit (संस्कृत)

    /**
     * Sanskrit in Devanagari, a fixed layout like জাতীয়: consonants on the main page,
     * vowels and vowel signs on Shift, Devanagari digits on the top row's long-press.
     * The middle row is wider (1.2 units, like Probhat's), the outer rows hold ten keys.
     * Corner letters show the Shift letter; long-press gives conjuncts (क्ष, त्र, श्र …).
     */
    private fun sanskrit(shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout {
        val primary = if (shifted) SanskritKeyMap.SHIFT else SanskritKeyMap.NORMAL
        val other = if (shifted) SanskritKeyMap.NORMAL else SanskritKeyMap.SHIFT
        val hints = if (shifted) SanskritKeyMap.SHIFT_HINTS else SanskritKeyMap.HINTS
        val rows = primary.indices.map { r ->
            val width = if (r == 1) SanskritKeyMap.MIDDLE_ROW_WIDTH else 1f
            val keys = primary[r].indices.map { k ->
                val label = primary[r][k]
                val hint = hints[r][k]
                val digit = if (r == 0 && !numberRow) DEVANAGARI_DIGITS[k].toString() else null
                val choices = (listOfNotNull(hint, other[r][k], digit) + SanskritKeyMap.EXTRAS[label].orEmpty())
                    .distinct()
                    .filter { it != label }
                Key(label, KeyAction.Text(label), width = width, hint = hint, popup = choices.map { PopupItem(it, KeyAction.Text(it)) })
            }
            if (r == 2) listOf(shiftKey()) + keys + deleteKey() else keys
        }
        val digits = if (numberRow) listOf(KeyRow(DEVANAGARI_DIGITS.mapIndexed { i, d -> textKey(d.toString(), listOf(DIGITS[i].toString())) })) else emptyList()
        return KeyboardLayout(digits + rows.map { KeyRow(it) } + bottomRow(LayoutId.SANSKRIT, field, enter, "?१२३", KeyboardPage.SYMBOLS))
    }

    private fun arabicHarakat(shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout = arabicScript(LayoutId.ARABIC_HARAKAT, shifted, field, enter, listOf(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"), listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك"), listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ")), listOf(listOf("َ","ً","ُ","ٌ","ِ","ٍ","ْ","ّ","ٰ","ٓ","ٔ"), listOf("أ","إ","آ","ٱ","ؤ","ئ","ة","ى","لآ","لأ"), listOf("ٕ","ٖ","ٗ","٘","ٙ","ٚ","ٛ","ٜ","ٝ","ٞ"))); private fun urdu(shifted: Boolean, field: FieldInfo, enter: Key): KeyboardLayout = arabicScript(LayoutId.URDU, shifted, field, enter, listOf(listOf("ق","و","ع","ر","ت","ے","ء","ی","ہ","پ"), listOf("ا","س","د","ف","گ","ح","ج","ک","ل"), listOf("ز","ش","چ","ط","ب","ن","م","ں","۔")), listOf(listOf("ً","ُ","ِ","ّ","ْ","ٰ","ۂ","ۓ","ؤ","ئ"), listOf("آ","ص","ض","ث","ذ","خ","ژ","ڑ","ۃ"), listOf("ظ","غ","ۄ","ٹ","ڈ","ڑ","ں","ۓ","؟"))); private fun arabicScript(id: LayoutId, shifted: Boolean, field: FieldInfo, enter: Key, normal: List<List<String>>, shiftedRows: List<List<String>>): KeyboardLayout { val primary = if (shifted) shiftedRows else normal; val rows = primary.indices.map { r -> val keys = primary[r].map { label -> Key(label, KeyAction.Text(label)) }; if (r == primary.lastIndex) listOf(shiftKey()) + keys + deleteKey() else keys }; val digits = if (numberRow) listOf(KeyRow(DIGITS.map { textKey(it.toString(), listOf<String>()) })) else emptyList(); return KeyboardLayout(digits + rows.map { KeyRow(it) } + bottomRow(id, field, enter, "?123", KeyboardPage.SYMBOLS)) } // ---------------------------------------------------------------- Symbols

    private fun symbols(id: LayoutId, field: FieldInfo, enter: Key): KeyboardLayout {
        val bangla = id.isFixedBangla
        val sanskrit = id == LayoutId.SANSKRIT
        val back = when {
            sanskrit -> "कखग"
            bangla -> "কখগ"
            else -> "ABC"
        }
        val rows = if (bangla) {
            // Ridmik's ?১২৩ page: Bangla digits (English digit on long-press), then symbols.
            listOf(
                BANGLA_DIGITS.mapIndexed { i, d ->
                    val latin = DIGITS[i].toString()
                    Key(d.toString(), KeyAction.Text(d.toString()), hint = latin, popup = (listOf(latin) + SYMBOL_EXTRAS[latin].orEmpty()).map { PopupItem(it, KeyAction.Text(it)) })
                },
                listOf("@", "#", "৳", "%", "&", "*", "-", "+", "(", ")").map { hintedSymbol(it) },
                listOf(pageKey("ALT", KeyboardPage.SYMBOLS_MORE)) +
                    listOf("!", "\"", "'", ":", ";", "/", "?").map { hintedSymbol(it) } + deleteKey(),
            )
        } else if (sanskrit) {
            // Devanagari digits (Latin digit on long-press), then symbols; ॥ is the double danda.
            listOf(
                DEVANAGARI_DIGITS.mapIndexed { i, d ->
                    val latin = DIGITS[i].toString()
                    Key(d.toString(), KeyAction.Text(d.toString()), hint = latin, popup = (listOf(latin) + SYMBOL_EXTRAS[latin].orEmpty()).map { PopupItem(it, KeyAction.Text(it)) })
                },
                listOf("@", "#", "₹", "%", "&", "*", "-", "+", "(", ")").map { hintedSymbol(it) },
                listOf(pageKey("ALT", KeyboardPage.SYMBOLS_MORE)) +
                    listOf("!", "\"", "'", ":", ";", "/", "॥").map { hintedSymbol(it) } + deleteKey(),
            )
        } else {
            listOf(
                DIGITS.map { textKey(it.toString(), SYMBOL_EXTRAS[it.toString()].orEmpty()) },
                listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { textKey(it, SYMBOL_EXTRAS[it].orEmpty()) },
                listOf(pageKey("=\\<", KeyboardPage.SYMBOLS_MORE)) +
                    listOf("*", "\"", "'", ":", ";", "!", "?").map { textKey(it, SYMBOL_EXTRAS[it].orEmpty()) } + deleteKey(),
            )
        }
        return KeyboardLayout(rows.map { KeyRow(it) } + bottomRow(id, field, enter, back, KeyboardPage.LETTERS))
    }

    private fun moreSymbols(id: LayoutId, field: FieldInfo, enter: Key): KeyboardLayout {
        val bangla = id.isFixedBangla
        val sanskrit = id == LayoutId.SANSKRIT
        val back = when {
            sanskrit -> "कखग"
            bangla -> "কখগ"
            else -> "ABC"
        }
        if (sanskrit) {
            // Sanskrit ALT page: Devanagari punctuation and extra marks.
            val rows = listOf(
                listOf("~", "`", "|", "ॐ", "।", "॥", "÷", "×", "{", "}").map { hintedSymbol(it) },
                listOf(Key("⇥", KeyAction.Text("\t"))) +
                    listOf("₹", "£", "€", "^", "_", "=", "[", "]").map { hintedSymbol(it) },
                listOf(pageKey("?१२३", KeyboardPage.SYMBOLS)) +
                    listOf("ऽ", "॰", "®", "©", "™", "\\", "<", ">").map { hintedSymbol(it) } + deleteKey(),
            )
            val bottom = KeyRow(
                listOf(
                    pageKey(back, KeyboardPage.LETTERS),
                    textKey("„", listOf("“", "”", "«", "»"), KeyStyle.FUNCTION),
                    spaceKey(id, 5f),
                    textKey("…", listOf("·", "•", "‰"), KeyStyle.FUNCTION),
                    enter,
                ),
            )
            return KeyboardLayout(rows.map { KeyRow(it) } + bottom)
        }
        if (bangla) {
            // Ridmik's ALT page, including Tab and র‍্য (র + ZWJ + ্য, as in র‍্যাব).
            val rows = listOf(
                listOf("~", "`", "|", "♪", "♥", "π", "÷", "♠", "{", "}").map { hintedSymbol(it) },
                listOf(Key("⇥", KeyAction.Text("\t"))) +
                    listOf("£", "¢", "♦", "♣", "^", "_", "=", "[", "]").map { hintedSymbol(it) },
                listOf(pageKey("?১২৩", KeyboardPage.SYMBOLS)) +
                    listOf("র‍্য", "®", "©", "™", "\\", "<", ">").map { hintedSymbol(it) } + deleteKey(),
            )
            val bottom = KeyRow(
                listOf(
                    pageKey(back, KeyboardPage.LETTERS),
                    textKey("„", listOf("“", "”", "«", "»"), KeyStyle.FUNCTION),
                    spaceKey(id, 5f),
                    textKey("…", listOf("·", "•", "‰"), KeyStyle.FUNCTION),
                    enter,
                ),
            )
            return KeyboardLayout(rows.map { KeyRow(it) } + bottom)
        }
        val rows = listOf(
            listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "∆").map { textKey(it) },
            (if (bangla) listOf("$", "%", "*", "/", "_", "=", "{", "}", "\\", "^") else listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"))
                .map { textKey(it, SYMBOL_EXTRAS[it].orEmpty()) },
            listOf(pageKey(if (bangla) "?১২৩" else "?123", KeyboardPage.SYMBOLS)) +
                (if (bangla) listOf("[", "]", "<", ">", ";", "©", "®") else listOf("%", "©", "®", "™", "✓", "[", "]"))
                    .map { textKey(it, SYMBOL_EXTRAS[it].orEmpty()) } + deleteKey(),
        )
        return KeyboardLayout(rows.map { KeyRow(it) } + bottomRow(id, field, enter, back, KeyboardPage.LETTERS))
    }

    // ---------------------------------------------------------------- Number and phone pads

    /**
     * Number fields: a calculator-style pad. Operators down the left, large digits in the
     * middle (hold a digit for its Bangla form), and ⌫ / space / / / Enter down the right.
     *
     * ```
     *  +   1   2   3   ⌫
     *  -   4   5   6   ␣
     *  *   7   8   9   /
     * ABC  ,   0   .   ↵
     * ```
     * ABC switches to the letters (their ?123 key comes back here). Hold / for ÷ and %.
     */
    private fun numberPad(letters: Key, enter: Key): KeyboardLayout = KeyboardLayout(
        listOf(
            KeyRow(listOf(sideKey("+", "±")) + digitKeys("123") + deleteKey(1f)),
            KeyRow(listOf(sideKey("-", "−", "_")) + digitKeys("456") + spaceKey("␣", 1f)),
            KeyRow(listOf(sideKey("*", "×")) + digitKeys("789") + sideKey("/", "÷", "%", "‰")),
            KeyRow(
                listOf(letters, textKey(",", style = KeyStyle.FUNCTION).copy(width = DIGIT_WIDTH)) +
                    digitKeys("0") + textKey(".", style = KeyStyle.FUNCTION).copy(width = DIGIT_WIDTH) + enter.copy(width = 1f),
            ),
        ),
    )

    /**
     * Phone fields: a dial pad with letters under the digits, and the dialling symbols.
     *
     * ```
     *  +   1   2   3   ⌫
     *  *   4   5   6   ␣
     *  #   7   8   9   -
     * ABC  (   0   )   ↵
     * ```
     * Hold * for , (a pause) and # for ; (a wait).
     */
    private fun phonePad(letters: Key, enter: Key): KeyboardLayout = KeyboardLayout(
        listOf(
            KeyRow(listOf(sideKey("+")) + digitKeys("123", listOf(null, "ABC", "DEF")) + deleteKey(1f)),
            KeyRow(listOf(sideKey("*", ",")) + digitKeys("456", listOf("GHI", "JKL", "MNO")) + spaceKey("␣", 1f)),
            KeyRow(listOf(sideKey("#", ";")) + digitKeys("789", listOf("PQRS", "TUV", "WXYZ")) + sideKey("-")),
            KeyRow(
                listOf(letters, textKey("(", style = KeyStyle.FUNCTION).copy(width = DIGIT_WIDTH)) +
                    digitKeys("0", listOf("+")) + textKey(")", style = KeyStyle.FUNCTION).copy(width = DIGIT_WIDTH) + enter.copy(width = 1f),
            ),
        ),
    )

    /** Wide digit keys; [hints] are shown small in the corner (dial-pad letters). Hold for the Bangla digit. */
    private fun digitKeys(digits: String, hints: List<String?> = emptyList()): List<Key> = digits.mapIndexed { i, d ->
        val bangla = BANGLA_DIGITS[(d - '0' + 9) % 10].toString()
        // On the dial pad, holding 0 gives + (international prefix) first.
        val extras = (if (hints.getOrNull(i) == "+") listOf("+") else emptyList()) + bangla
        Key(d.toString(), KeyAction.Text(d.toString()), width = DIGIT_WIDTH, hint = hints.getOrNull(i), popup = extras.map { PopupItem(it, KeyAction.Text(it)) })
    }

    /** On the number and phone pads: go to the letters. */
    private fun lettersKey(id: LayoutId) = Key(
        when {
            id == LayoutId.SANSKRIT -> "कखग"
            id.isFixedBangla -> "কখগ"
            else -> "ABC"
        },
        KeyAction.SwitchPage(KeyboardPage.LETTERS),
        style = KeyStyle.FUNCTION,
    )

    /** A narrow symbol key at the side of a pad. */
    private fun sideKey(text: String, vararg extras: String) = textKey(text, extras.toList(), KeyStyle.FUNCTION)

    // ---------------------------------------------------------------- Shared keys

    /**
     * `?123 😊 , [space] . ↵` (the language button is in the top bar). The National letters page has `,` and `।` like Ridmik's; the
     * comma key changes to @ or / in email and URL fields. Password fields have no emoji key.
     */
    private fun bottomRow(id: LayoutId, field: FieldInfo, enter: Key, label: String, target: KeyboardPage, extraSpace: Float = 0f): KeyRow {
        // In number and phone fields, the letters' ?123 key goes back to the number / dial pad.
        val padPage = when (field.kind) {
            FieldKind.NUMBER, FieldKind.DATETIME -> KeyboardPage.NUMBER
            FieldKind.PHONE -> KeyboardPage.PHONE
            else -> null
        }
        val pageTarget = if (target == KeyboardPage.SYMBOLS && padPage != null) padPage else target
        val pageLabel = if (pageTarget == padPage) {
            when {
                id == LayoutId.SANSKRIT -> "१२३"
                id.isFixedBangla -> "১২৩"
                else -> "123"
            }
        } else label
        val banglaLetters = id.isFixedIndic && pageTarget != KeyboardPage.LETTERS
        val comma = when {
            field.kind == FieldKind.EMAIL -> textKey("@", style = KeyStyle.FUNCTION)
            field.kind == FieldKind.URI -> textKey("/", style = KeyStyle.FUNCTION)
            banglaLetters -> textKey(",", listOf("/", ";", ":", "-", "?", "!"), KeyStyle.FUNCTION)
            else -> textKey(",", listOf(";", ":", "'", "\""), KeyStyle.FUNCTION)
        }
        val period = if (banglaLetters) {
            // The দণ্ড (।) is the period for both Bangla and Sanskrit; only the currency differs.
            val currency = if (id == LayoutId.SANSKRIT) "₹" else "৳"
            textKey("।", listOf(",", ".", "?", "!", "-", "'", "\"", ":", ";", currency), KeyStyle.FUNCTION)
        } else {
            textKey(".", listOf(",", "?", "!", "'", "\"", "-", ":", ";", "@", "#", "/"), KeyStyle.FUNCTION)
        }
        // Hold ?123 for the number pad (in any field; the top bar's 123 button does the same).
        val pageSwitch = pageKey(pageLabel, pageTarget).let {
            if (pageTarget == KeyboardPage.SYMBOLS) it.copy(longPress = KeyAction.ToggleNumberPad) else it
        }
        return KeyRow(
            listOf(
                pageSwitch,
                *when {
                    field.isPassword -> arrayOf(comma.copy(zone = GestureZone.COMMA), spaceKey(id, 5f + extraSpace - if (bottomGlobe || globeEmojiSwap) 1f else 0f))
                    // The বাংলা (বাংলাদেশ) layout matches Gboard's bottom row: comma, emoji,
                    // space, cursor-move, then । and enter. Tap moves right, hold moves left.
                    id == LayoutId.GBOARD -> arrayOf(comma.copy(zone = GestureZone.COMMA), emojiSlotKey(), spaceKey(id, 3f + extraSpace - if (bottomGlobe || globeEmojiSwap) 1f else 0f), cursorKey())
                    // Gboard puts the comma before the emoji key.
                    look == com.likhon.nokshikeyboard.core.settings.KeyLook.GBOARD -> arrayOf(comma.copy(zone = GestureZone.COMMA), emojiSlotKey(), spaceKey(id, 4f + extraSpace - if (bottomGlobe || globeEmojiSwap) 1f else 0f))
                    else -> arrayOf(emojiSlotKey(), comma.copy(zone = GestureZone.COMMA), spaceKey(id, 4f + extraSpace - if (bottomGlobe || globeEmojiSwap) 1f else 0f))
                },
                *globeKey(field.isPassword), period.copy(zone = GestureZone.PERIOD),
                enter,
            ),
        )
    }

    private fun cursorKey(): Key = Key(
        "⇄", KeyAction.MoveCursor(1), style = KeyStyle.FUNCTION,
        popup = listOf(PopupItem("←", KeyAction.MoveCursor(-1)), PopupItem("→", KeyAction.MoveCursor(1))),
        longPress = KeyAction.MoveCursor(-1),
    )

    private fun globeButton(): Key =
        Key("", KeyAction.GlobeKey, style = KeyStyle.FUNCTION, icon = KeyIcon.LANGUAGE)

    /** Left bottom-row slot: the emoji key, or the globe when swapped. */
    private fun emojiSlotKey(): Key = if (globeEmojiSwap) globeButton() else emojiKey()

    /**
     * Right bottom-row slot (after space): the globe when shown, or the emoji when swapped.
     * Password fields keep the emoji hidden, so there the slot stays the globe.
     */
    private fun globeKey(password: Boolean): Array<Key> = when {
        globeEmojiSwap && !password -> arrayOf(emojiKey())
        bottomGlobe || globeEmojiSwap -> arrayOf(globeButton())
        else -> emptyArray()
    }

    private fun emojiKey(): Key =
        Key("😊", KeyAction.ShowPanel(Panel.EMOJI), style = KeyStyle.FUNCTION, icon = KeyIcon.EMOJI)

    /** A symbol with Ridmik's corner hint (if it has one) as its first long-press choice. */
    private fun hintedSymbol(text: String): Key {
        val hint = NationalKeyMap.SYMBOL_HINTS[text]
        val choices = (listOfNotNull(hint) + SYMBOL_EXTRAS[text].orEmpty()).distinct()
        return Key(text, KeyAction.Text(text), hint = hint, popup = choices.map { PopupItem(it, KeyAction.Text(it)) })
    }

    private fun textKey(text: String, extras: List<String> = emptyList(), style: KeyStyle = KeyStyle.CHARACTER) =
        Key(text, KeyAction.Text(text), style = style, popup = extras.map { PopupItem(it, KeyAction.Text(it)) })

    private fun pageKey(label: String, page: KeyboardPage) =
        Key(label, KeyAction.SwitchPage(page), width = 1.5f, style = KeyStyle.FUNCTION)

    private fun shiftKey() = Key("⇧", KeyAction.Shift, width = 1.5f, style = KeyStyle.SHIFT, icon = KeyIcon.SHIFT, zone = GestureZone.SHIFT)

    private fun deleteKey(width: Float = 1.5f) = Key("⌫", KeyAction.Delete, width = width, style = KeyStyle.DELETE, icon = KeyIcon.DELETE, zone = GestureZone.BACKSPACE)

    /** Space shows the language. Swipe it to move the cursor; hold it for trackpad mode. */
    private fun spaceKey(id: LayoutId, width: Float): Key {
        // Ridmik: arrows on the space bar say "slide me to change language".
        val label = if (look == com.likhon.nokshikeyboard.core.settings.KeyLook.RIDMIK && available.size > 1) "◂  ${id.spaceLabel}  ▸" else id.spaceLabel
        return Key(label, KeyAction.Space, width = width, style = KeyStyle.SPACE, zone = GestureZone.SPACE)
    }

    private fun spaceKey(label: String, width: Float) = Key(label, KeyAction.Space, width = width, style = KeyStyle.SPACE, zone = GestureZone.SPACE)

    private fun enterKey(action: EnterAction): Key {
        val (label, icon) = when (action) {
            EnterAction.NEWLINE -> "↵" to KeyIcon.ENTER
            EnterAction.GO -> "➜" to KeyIcon.GO
            EnterAction.SEARCH -> "🔍" to KeyIcon.SEARCH
            EnterAction.SEND -> "➤" to KeyIcon.SEND
            EnterAction.NEXT -> "⇥" to KeyIcon.NEXT
            EnterAction.DONE -> "✓" to KeyIcon.DONE
            EnterAction.PREVIOUS -> "⇤" to KeyIcon.PREVIOUS
        }
        val style = if (action == EnterAction.NEWLINE) KeyStyle.ENTER else KeyStyle.ENTER_ACTION
        return Key(label, KeyAction.Enter, width = 1.5f, style = style, icon = icon)
    }

    private companion object {
        /**
         * Corner symbols on the English letters (the corner-symbols setting): every letter
         * carries one, shown in its corner and typed by holding the key.
         */
        val CORNER_SYMBOLS = mapOf(
            'q' to "1", 'w' to "2", 'e' to "3", 'r' to "4", 't' to "5",
            'y' to "6", 'u' to "7", 'i' to "8", 'o' to "9", 'p' to "0",
            'a' to "@", 's' to "#", 'd' to "$", 'f' to "%", 'g' to "&",
            'h' to "-", 'j' to "+", 'k' to "(", 'l' to ")",
            'z' to "*", 'x' to "\"", 'c' to "'", 'v' to ":", 'b' to ";",
            'n' to "!", 'm' to "?",
        )

        /** Ridmik's corner symbols on the English letters (rows two and three). */
        val RIDMIK_SYMBOL_HINTS = mapOf(
            'a' to "@", 's' to "#", 'd' to "&", 'f' to "*", 'g' to "-", 'h' to "!", 'j' to "?", 'k' to "(", 'l' to ")",
            'z' to "\"", 'b' to "'", 'n' to ":", 'm' to "/",
        )
        val DIGITS = "1234567890".toList()
        const val DIGIT_WIDTH = 1.5f
        val BANGLA_DIGITS = "১২৩৪৫৬৭৮৯০".toList()
        /** Devanagari digits, in the same 1–9 then 0 order as the Bangla ones. */
        val DEVANAGARI_DIGITS = "१२३४५६७८९०".toList()

        val ACCENTS: Map<Char, List<String>> = mapOf(
            'a' to listOf("à", "á", "â", "ä", "æ", "ã", "å", "ā"),
            'c' to listOf("ç", "ć", "č"),
            'e' to listOf("è", "é", "ê", "ë", "ē", "ę"),
            'i' to listOf("ì", "í", "î", "ï", "ī"),
            'n' to listOf("ñ", "ń"),
            'o' to listOf("ò", "ó", "ô", "ö", "õ", "ø", "œ", "ō"),
            's' to listOf("ß", "ś", "š"),
            'u' to listOf("ù", "ú", "û", "ü", "ū"),
            'y' to listOf("ý", "ÿ"),
            'z' to listOf("ž", "ź", "ż"),
        )

        val SYMBOL_EXTRAS: Map<String, List<String>> = mapOf(
            "1" to listOf("¹", "½", "⅓", "¼", "⅛"),
            "2" to listOf("²", "⅔"),
            "3" to listOf("³", "¾", "⅜"),
            "4" to listOf("⁴"),
            "0" to listOf("ⁿ", "∅"),
            "$" to listOf("৳", "€", "£", "¥", "₹", "¢"),
            "৳" to listOf("$", "€", "£", "¥", "₹"),
            "-" to listOf("_", "–", "—", "·"),
            "+" to listOf("±"),
            "(" to listOf("<", "[", "{"),
            ")" to listOf(">", "]", "}"),
            "!" to listOf("¡"),
            "?" to listOf("¿"),
            "'" to listOf("‘", "’", "‚"),
            "\"" to listOf("“", "”", "„", "«", "»"),
            "%" to listOf("‰"),
            "=" to listOf("≠", "≈", "∞"),
            "*" to listOf("†", "‡", "★"),
            "#" to listOf("№"),
            "&" to listOf("§"),
        )
    }
}

/**
 * The National (জাতীয়) layout as Ridmik Keyboard arranges it, copied from the user's
 * screenshots on 2026-11-06 (they asked for "the national keyboard layout like this").
 * Rows follow QWERTY positions: row 1 = Q…P, row 2 = A…L, row 3 = Z…M.
 *
 * Compared with the BDS 1738 table: Z is chandrabindu (shift: bisarga), X is o-kar
 * (shift: au-kar), shift-W is ya-phala, shift-A is ঋ, shift-G is reph and shift-V is ra-phala
 * (ল is র's corner letter: hold র). Shifted page checked against the user's second screenshot.
 */
object NationalKeyMap {
    val NORMAL: List<List<String>> = listOf(
        listOf("ঙ", "য", "ড", "প", "ট", "চ", "জ", "হ", "গ", "ড়"),
        listOf("ৃ", "ু", "ি", "ব", "্", "া", "ক", "ত", "দ"),
        listOf("ঁ", "ো", "ে", "র", "ন", "স", "ম"),
    )
    val SHIFT: List<List<String>> = listOf(
        listOf("ং", "্য", "ঢ", "ফ", "ঠ", "ছ", "ঝ", "ঞ", "ঘ", "ঢ়"),
        listOf("ঋ", "ূ", "ী", "ভ", "র্", "অ", "খ", "থ", "ধ"),
        listOf("ঃ", "ৌ", "ৈ", "্র", "ণ", "ষ", "শ"),
    )

    /**
     * The small character in each key's corner, as Ridmik shows it. Long-press types it
     * (it is the first choice in the popup). Vowel signs show their full vowel: ু → উ.
     */
    val HINTS: List<List<String?>> = listOf(
        listOf("ং", "য়", "ঢ", "ফ", "ঠ", "ছ", "ঝ", "ঞ", "ঘ", "ঢ়"),
        listOf("ঐ", "উ", "ই", "ভ", null, "আ", "খ", "ৎ", "ধ"),
        listOf("ঃ", "ও", "এ", "ল", "ণ", "ষ", "শ"),
    )
    val SHIFT_HINTS: List<List<String?>> = listOf(
        List(10) { null },
        listOf(null, "ঊ", "ঈ", null, null, null, null, null, null),
        listOf(null, "ঔ", "ঐ", null, null, null, null),
    )

    /** More long-press choices for some keys (after the hint and the other shift state). */
    val EXTRAS: Map<String, List<String>> = mapOf(
        "র" to listOf("্র", "র্", "র‍্য"),
        "য" to listOf("্য"),
        "ত" to listOf("ৎ"),
        "ঁ" to listOf("ং"),
        "ং" to listOf("ঁ", "ঃ"),
        "্" to listOf("্র", "্য"),
    )

    /** Corner hints on the National symbol pages (also their first long-press choice). */
    val SYMBOL_HINTS: Map<String, String> = mapOf(
        "৳" to "$", "*" to "★", "-" to "_", "(" to "<", ")" to ">", "'" to "’", ":" to "ঃ",
        "π" to "Π", "^" to "→", "=" to "≠",
    )
}

/**
 * Probhat (প্রভাত), the letters of xkeyboard-config's `in(ben_probhat)` (used by `bd(probhat)`),
 * arranged as on the phone keyboard the user asked to copy (2026-11-08 screenshots):
 * a 12-key top row ending in ে ো (`[` `]` on a computer), 9 wider keys a…l, and a bottom row
 * য় … ম then ৃ and ্ (shifted: ৃ and ঁ). ড় ঢ় য় are the precomposed characters
 * (U+09DC, U+09DD, U+09DF), as everywhere in the app.
 */
object ProbhatKeyMap {
    val NORMAL: List<List<String>> = listOf(
        listOf("দ", "ূ", "ী", "র", "ট", "এ", "ু", "ি", "ও", "প", "ে", "ো"),
        listOf("া", "স", "ড", "ত", "গ", "হ", "জ", "ক", "ল"),
        listOf("য়", "শ", "চ", "আ", "ব", "ন", "ম", "ৃ", "্"),
    )
    val SHIFT: List<List<String>> = listOf(
        listOf("ধ", "ঊ", "ঈ", "ড়", "ঠ", "ঐ", "উ", "ই", "ঔ", "ফ", "ৈ", "ৌ"),
        listOf("অ", "ষ", "ঢ", "থ", "ঘ", "ঃ", "ঝ", "খ", "ং"),
        listOf("য", "ঢ়", "ছ", "ঋ", "ভ", "ণ", "ঙ", "ৃ", "ঁ"),
    )

    /** The middle row has 9 keys across the 12-key width, so they are wider. */
    const val MIDDLE_ROW_WIDTH = 1.2f

    /** Corner letters other than "the shifted letter" on unshifted keys, and the few shifted keys show. */
    private val NORMAL_HINTS: Map<String, String> = mapOf("য়" to "্য", "্" to "ঁ")
    private val SHIFT_HINTS: Map<String, String> = mapOf("ড়" to "র্", "য" to "্য")

    /** The corner letter of [label]; [other] is the letter on the same key in the other shift state. */
    fun hint(label: String, other: String, shifted: Boolean): String? = when {
        shifted -> SHIFT_HINTS[label]
        label in NORMAL_HINTS -> NORMAL_HINTS[label]
        else -> other.takeIf { it != label }
    }

    /** More long-press choices (after the corner letter, the other shift state and the digit). */
    val EXTRAS: Map<String, List<String>> = mapOf(
        "র" to listOf("্র", "র্", "র‍্য"),
        "ড়" to listOf("্র", "র‍্য"),
        "জ" to listOf("ঞ"),
        "ঝ" to listOf("ঞ"),
        "ত" to listOf("ৎ"),
        "থ" to listOf("ৎ"),
        "্" to listOf("্র", "্য", "ৎ"),
        "ঁ" to listOf("ং"),
    )
}

/**
 * Gboard's "বাংলা (বাংলাদেশ)" (v1.0.3): the five rows from Likhon's sister's screenshot,
 * verified key by key (row 5's last three keys confirmed from the zooms: ্‌য, ক্ষ, ঁ — the
 * earlier "ঋ" reading was wrong). Labels carry a dotted circle for the two bare signs
 * (্য, ঁ); [typed] strips a dotted circle if one ever arrives, because the key must type the sign itself.
 *
 * Long-press (from her screen recording): a consonant offers its nine vowel-sign forms
 * (e.g. ণ → ণা ণি ণী ণু ণূ ণে ণৈ ণো ণৌ); a vowel offers the whole vowel row. SHIFT was not
 * in the screenshot: the vowel row shifts to the vowel signs, consonants to the next letter
 * in their row (see [Layouts.gboard]).
 */
object GboardKeyMap {
    /** Display labels; "্য" and "ঁ" are bare signs — v1.0.4 shows them without the dotted
     * circle Gboard puts in front (the user said the circles looked broken). DisplayLabel
     * gives a bare sign an invisible base and draws it centred, like the vowel signs. */
    val NORMAL: List<List<String>> = listOf(
        listOf("অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"),
        listOf("ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ"),
        listOf("ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন"),
        listOf("প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ"),
        listOf("স", "হ", "ড়", "ঢ়", "য়", "ৎ", "্য", "ক্ষ", "ঁ"),
    )
    val SHIFT: List<List<String>> = listOf(
        listOf("া", "ি", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ"),
        listOf("খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ", "ং"),
        listOf("ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন", "ং"),
        listOf("ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ", "স"),
        listOf("হ", "ড়", "ঢ়", "য়", "ৎ", "্য", "ক্ষ", "ঁ", "ঃ"),
    )

    /** What a display label types: the dotted circle is only for show. */
    fun typed(label: String): String = when (label) {
        "◌্য" -> "্য"
        "◌ঁ" -> "ঁ"
        else -> label
    }

    private val VOWELS = listOf("অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ")
    private val VOWEL_SIGNS = listOf("া", "ি", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ")
    /** The nine signs a consonant takes on long-press — as in the recording, no ৃ form. */
    private val CONSONANT_SIGNS = listOf("া", "ি", "ী", "ু", "ূ", "ে", "ৈ", "ো", "ৌ")

    /** The consonants that take vowel-sign forms on long-press (row 5's ৎ, ্‌য, ক্ষ, ঁ do not). */
    private val CONSONANTS = listOf(
        "ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ",
        "ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন",
        "প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ",
        "স", "হ", "ড়", "ঢ়", "য়",
    )

    /** Long-press choices after the corner letter, the other shift state and the digit. */
    val EXTRAS: Map<String, List<String>> = buildMap {
        // A vowel offers the whole vowel row; a consonant its nine vowel-sign forms.
        VOWELS.forEach { put(it, VOWELS) }
        CONSONANTS.forEach { c -> put(c, CONSONANT_SIGNS.map { c + it }) }
        // The phala letters, as on National/Probhat — after the vowel-sign forms.
        put("র", (CONSONANT_SIGNS.map { "র$it" } + listOf("্র", "র্", "র‍্য")))
        put("য", (CONSONANT_SIGNS.map { "য$it" } + listOf("্য")))
        put("ত", (CONSONANT_SIGNS.map { "ত$it" } + listOf("ৎ")))
        // The signs themselves: ৃ gives its full vowel, ঁ its partners, ্‌য its letter.
        put("ৃ", listOf("ঋ"))
        put("ঁ", listOf("ং", "ঃ"))
        put("্য", listOf("য"))
    }
}

/**
 * Sanskrit in Devanagari, a fixed layout like জাতীয়: three rows of ten keys, in QWERTY
 * positions. The main page holds the 30 common consonants; Shift holds the vowels and
 * vowel signs, the anusvara/chandrabindu/visarga/halant, ॐ, and the last three consonants
 * (ष स ह). The phone's text shaper forms the conjuncts (क + ् + ष → क्ष), so the layout
 * types plain letters and the long-press choices give the common conjuncts directly.
 */
object SanskritKeyMap {
    val NORMAL: List<List<String>> = listOf(
        listOf("क", "ख", "ग", "घ", "ङ", "च", "छ", "ज", "झ", "ञ"),
        listOf("ट", "ठ", "ड", "ढ", "ण", "त", "थ", "द", "ध", "न"),
        listOf("प", "फ", "ब", "भ", "म", "य", "र", "ल", "व", "श"),
    )
    val SHIFT: List<List<String>> = listOf(
        listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ए", "ऐ", "ओ"),
        listOf("औ", "ा", "ि", "ी", "ु", "ू", "ृ", "ॄ", "े", "ै"),
        listOf("ो", "ौ", "ं", "ँ", "ः", "्", "ॐ", "ष", "स", "ह"),
    )

    /** All rows hold ten keys, so the middle row is no wider than the others. */
    const val MIDDLE_ROW_WIDTH = 1f

    /**
     * The small character in each key's corner: the shifted letter, with a vowel sign's
     * full vowel (ु → उ), as on the National layout.
     */
    val HINTS: List<List<String?>> = listOf(
        listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ए", "ऐ", "ओ"),
        listOf("औ", "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ॠ", "ए", "ऐ"),
        listOf("ओ", "औ", "ं", "ँ", "ः", "्", "ॐ", "ष", "स", "ह"),
    )
    val SHIFT_HINTS: List<List<String?>> = listOf(
        List(10) { null },
        listOf(null, "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ॠ", "ए", "ऐ"),
        listOf("ओ", "औ", null, null, null, null, null, null, null, null),
    )

    /** More long-press choices: the rare long vowels, and the common conjuncts. */
    val EXTRAS: Map<String, List<String>> = mapOf(
        "ऋ" to listOf("ॠ", "ॡ"),
        "ॄ" to listOf("ॢ"),
        "र" to listOf("्र", "र्"),
        "क" to listOf("क्ष"),
        "ज" to listOf("ज्ञ"),
        "त" to listOf("त्र"),
        "श" to listOf("श्र"),
        "ड" to listOf("ड़"),
        "ढ" to listOf("ढ़"),
    )
}
