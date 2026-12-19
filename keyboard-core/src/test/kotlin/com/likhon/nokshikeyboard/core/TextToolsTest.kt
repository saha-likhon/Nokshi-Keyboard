package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.core.tools.TextTool
import com.likhon.nokshikeyboard.core.tools.TextTools
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The optional writing tools (v4.0.5): all off by default, each one's plain-text rule. */
class TextToolsTest {

    @Test fun `every new tool is off by default`() {
        val s = KeyboardSettings()
        assertFalse(s.passwordGenerator)
        assertFalse(s.removeExtraSpaces)
        assertFalse(s.numberListMaker)
        assertFalse(s.bulletListMaker)
        assertFalse(s.mathSymbolPad)
        assertFalse(s.currencySymbolPad)
        assertFalse(s.fractionHelper)
        assertFalse(s.passwordStrengthChecker)
    }

    @Test fun `extra spaces are cleaned`() {
        assertEquals("আমি ভালো আছি।", TextTools.removeExtraSpaces("আমি   ভালো  আছি ।"))
        assertEquals("Hello, world!", TextTools.removeExtraSpaces("  Hello ,   world !  ").trim())
        assertEquals("one\n\ntwo", TextTools.removeExtraSpaces("one\n\n\n\ntwo"))
        assertEquals("one\ntwo", TextTools.removeExtraSpaces("\n\none  \n  two\n\n"))
        // A single space at the edges is kept, so mid-sentence cleaning keeps words apart.
        assertEquals(" word ", TextTools.removeExtraSpaces("  word  "))
        assertEquals("", TextTools.removeExtraSpaces("   "))
    }

    @Test fun `number list numbers each line and renumbers old ones`() {
        assertEquals("1. চাল\n2. ডাল\n3. তেল", TextTools.numberList("চাল\nডাল\nতেল"))
        assertEquals("1. a\n2. b", TextTools.numberList("5. a\n• b"))
        assertEquals("1. a\n\n2. b", TextTools.numberList("a\n\nb"))
        // Tapping twice does not stack numbers.
        val once = TextTools.numberList("a\nb")
        assertEquals(once, TextTools.numberList(once))
    }

    @Test fun `bullet list bullets each line`() {
        assertEquals("• চাল\n• ডাল", TextTools.bulletList("চাল\nডাল"))
        assertEquals("• a\n• b", TextTools.bulletList("1. a\n- b"))
        val once = TextTools.bulletList("a\nb")
        assertEquals(once, TextTools.bulletList(once))
    }

    @Test fun `fractions become single characters or raised over lowered`() {
        assertEquals("¾", TextTools.fraction(3, 4))
        assertEquals("½", TextTools.fraction(1, 2))
        assertEquals("³⁄₇", TextTools.fraction(3, 7))
        assertEquals("আমি ¾ কেজি, 1½ লিটার", TextTools.convertFractions("আমি 3/4 কেজি, 1 1/2 লিটার"))
        // Dates and big ratios stay as typed.
        assertEquals("19/12/2026", TextTools.convertFractions("19/12/2026"))
        assertEquals("500/1000", TextTools.convertFractions("500/1000"))
    }

    @Test fun `pads start with the symbols people look for first`() {
        assertTrue("×" in TextTools.MATH_SYMBOLS && "÷" in TextTools.MATH_SYMBOLS && "√" in TextTools.MATH_SYMBOLS)
        assertEquals("৳", TextTools.CURRENCY_SYMBOLS.first())
        assertTrue("$" in TextTools.CURRENCY_SYMBOLS && "€" in TextTools.CURRENCY_SYMBOLS)
        assertEquals(TextTools.CURRENCY_SYMBOLS.distinct(), TextTools.CURRENCY_SYMBOLS)
        assertTrue("½" in TextTools.FRACTION_SYMBOLS && "⁄" in TextTools.FRACTION_SYMBOLS)
    }

    @Test fun `generated passwords are long enough and mix kinds`() {
        repeat(50) {
            val p = TextTools.generatePassword()
            assertEquals(TextTools.PASSWORD_DEFAULT_LENGTH, p.length)
            assertTrue(p.any { it.isLowerCase() })
            assertTrue(p.any { it.isUpperCase() })
            assertTrue(p.any { it.isDigit() })
            assertTrue(p.any { !it.isLetterOrDigit() })
            // Look-alikes are left out so the password can be read back.
            assertTrue(p.none { it in "0O1lI" })
            assertTrue(TextTools.passwordStrength(p) >= 3)
        }
        assertEquals(8, TextTools.generatePassword(4).length) // clamped to the minimum
        assertEquals(32, TextTools.generatePassword(99).length) // clamped to the maximum
        assertTrue(TextTools.generatePassword() != TextTools.generatePassword())
    }

    @Test fun `strength judges weak and strong passwords`() {
        assertEquals(0, TextTools.passwordStrength(""))
        assertEquals(0, TextTools.passwordStrength("password"))
        assertEquals(0, TextTools.passwordStrength("12345678"))
        assertTrue(TextTools.passwordStrength("abc123") <= 1)
        assertTrue(TextTools.passwordStrength("aaaaaaaaaaaa") <= 1)
        assertTrue(TextTools.passwordStrength("Correct-Horse9!Battery") >= 3)
        assertEquals(4, TextTools.passwordStrength("Xk9#mQ2\$vL8pZw4!"))
        assertEquals("খুব শক্ত", TextTools.strengthLabel(4).second)
    }

    @Test fun `test 2 edge cases - bangla lists fractions and joiners`() {
        // A Bangla-numbered list is renumbered, not double-prefixed.
        assertEquals("1. ক\n2. খ", TextTools.numberList("১। ক\n২। খ"))
        assertEquals("• ক\n• খ", TextTools.bulletList("(১) ক\n(২) খ"))
        assertEquals("1. a\n2. b", TextTools.numberList("a\r\nb"))
        // ZWNJ/ZWJ survive space cleaning; Unicode spaces collapse.
        val joined = "ক্\u200Cষ  খ\u200Dগ"
        assertEquals("ক্\u200Cষ খ\u200Dগ", TextTools.removeExtraSpaces(joined))
        assertEquals("a b", TextTools.removeExtraSpaces("a\u2003\u3000b"))
        // Bangla-digit fractions convert; Bangla and chained dates do not.
        assertEquals("১½", TextTools.convertFractions("১ ১/২"))
        assertEquals("¾ কেজি", TextTools.convertFractions("৩/৪ কেজি"))
        assertEquals("১৯/১২/২০২৬", TextTools.convertFractions("১৯/১২/২০২৬"))
        assertEquals("1/2/2027", TextTools.convertFractions("1/2/2027"))
        assertEquals("1/2/3", TextTools.convertFractions("1/2/3"))
        assertEquals("0/5", TextTools.convertFractions("0/5"))
        assertEquals("5/5", TextTools.convertFractions("5/5"))
    }

    @Test fun `test 2 edge cases - weak passwords are not called strong`() {
        assertTrue(TextTools.passwordStrength("Password123!") <= 1)
        assertTrue(TextTools.passwordStrength("Bangladesh123!") <= 1)
        assertTrue(TextTools.passwordStrength("P@ssw0rd123!") <= 1)
        assertTrue(TextTools.passwordStrength("Aa1!Aa1!Aa1!") <= 1)
        assertTrue(TextTools.passwordStrength("9876543210Ab!") <= 2)
        assertTrue(TextTools.passwordStrength("sdfgHJKL123!") <= 2)
        // A Bangla password and a passphrase are judged fairly.
        assertTrue(TextTools.passwordStrength("আমার-নাম-ঢাকা-২০২৬") >= 2)
        assertTrue(TextTools.passwordStrength("correct horse battery staple") >= 3)
    }

    @Test fun `test 3 edge cases - years emoji and huge copied text`() {
        // A line starting with a year keeps it; only list-sized numbers are prefixes.
        assertEquals("1. 2026. সাল\n2. 2027. সাল", TextTools.numberList("2026. সাল\n2027. সাল"))
        assertEquals("1. ২০২৬। সাল", TextTools.numberList("২০২৬। সাল"))
        assertEquals("1. a\n2. b", TextTools.numberList("999. a\nb"))
        // Emoji (including ZWJ families) and mixed Bangla/English survive cleaning.
        assertEquals("হ্যালো 😀😀 world!", TextTools.removeExtraSpaces("হ্যালো  😀😀  world  !"))
        assertEquals("পরিবার 👨‍👩‍👧‍👦 ভালো", TextTools.removeExtraSpaces("পরিবার  👨‍👩‍👧‍👦  ভালো"))
        assertEquals("1. 🍎 আপেল\n2. 🍌 কলা", TextTools.numberList("🍎 আপেল\n🍌 কলা"))
        assertEquals("", TextTools.numberList(""))
        assertEquals("", TextTools.removeExtraSpaces(""))
        // The strength checker reads whatever was copied; a whole article must not
        // stall it (the run/base/repeat checks judge a capped sample).
        assertTrue(TextTools.passwordStrength("ক".repeat(200_000)) <= 1)
        assertTrue(TextTools.passwordStrength("Xk9#mQ2\$vL8pZw4!".repeat(5_000)) <= 1)
    }

    @Test fun `apply dispatches to each tool`() {
        assertEquals("a b", TextTools.apply(TextTool.REMOVE_EXTRA_SPACES, "a  b"))
        assertEquals("1. a", TextTools.apply(TextTool.NUMBER_LIST, "a"))
        assertEquals("• a", TextTools.apply(TextTool.BULLET_LIST, "a"))
        assertEquals("¾", TextTools.apply(TextTool.FRACTION_CONVERT, "3/4"))
    }

    @Test fun `test 4 edge cases - long lists fractions nbsp weak bases`() {
        // A 1,000-line list renumbers without stacking; a year still survives.
        val lines = (1..1004).joinToString("\n") { "item$it" }
        val once = TextTools.numberList(lines)
        assertEquals(once, TextTools.numberList(once))
        assertTrue(once.lines()[999].startsWith("1000. item1000"))
        assertEquals("1. 2026. সাল", TextTools.numberList("2026. সাল"))
        // Fractions reduce; decimals are not fractions.
        assertEquals("½", TextTools.convertFractions("2/4"))
        assertEquals("⅔", TextTools.convertFractions("4/6"))
        assertEquals("1.5/2", TextTools.convertFractions("1.5/2"))
        // NBSP edges keep their separating space.
        assertEquals(" word ", TextTools.removeExtraSpaces("\u00A0word\u00A0"))
        // A common word plus digits is still weak.
        assertTrue(TextTools.passwordStrength("Dhaka2026!xyz") <= 1)
        assertTrue(TextTools.passwordStrength("saha12345!ABC") <= 1)
    }
}
