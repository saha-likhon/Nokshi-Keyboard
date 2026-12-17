package com.likhon.nokshikeyboard.core.packs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PacksTest {
    @Test fun otpExtractsSixDigitCode() {
        assertEquals("123456", Otp.extract("Your OTP is 123456. Do not share."))
        assertEquals("4321", Otp.extract("যাচাই কোড 4321"))
        assertNull(Otp.extract("no digits here"))
    }
    @Test fun packsCoverScripts() {
        assertTrue(EmojiPacks.byId("emoji-bangla")!!.items.isNotEmpty())
        assertTrue(FontPacks.forScript("ar").any { it.id == "font-noto-arabic" })
        assertTrue(FontPacks.forScript("bn").any { it.id == "font-hind-siliguri" })
        assertTrue(SuggestionPacks.byId("suggest-urdu")!!.items.isNotEmpty())
        assertTrue(Otp.isOtpField("Enter OTP", 0))
    }
}
