package com.likhon.nokshikeyboard.core.smart

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartTest {
    @Test fun emojiSize() { assertEquals(EmojiSize.LARGE, EmojiSize.byId("large")); assertEquals(EmojiSize.MEDIUM, EmojiSize.byId(null)) }
    @Test fun customFont() { assertTrue(CustomFont.isSupported("MyFont.TTF")); assertEquals(1.4f, CustomFont(scale = 2f).clamped().scale) }
    @Test fun prefix() { assertEquals(listOf("bangla", "bangladesh"), Prefix.matches("bang", listOf("bangladesh", "bangla", "english"))) }
    @Test fun spelling() { assertEquals(listOf("bangla"), Spelling.suggestions("banglaa", listOf("bangla", "english"))) }
    @Test fun smartRank() { assertEquals("bangla", Smart.rank("bang", mapOf("english" to 99, "bangla" to 1)).first()) }
    @Test fun smartPunctuation() { assertEquals("wait…", Smart.smartPunctuation("wait...")) }
}
