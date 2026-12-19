package com.likhon.nokshikeyboard.core

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.likhon.nokshikeyboard.core.field.FieldClassifier
import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.field.FieldKind
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression (19 Dec 2026): in WhatsApp/Gmail code entry the digits did not land with Nokshi,
 * while other keyboards worked. Those boxes are plain text fields with a digits filter; they
 * set neither number class nor NO_SUGGESTIONS, so Avro turned digits into Bangla composing
 * text the filter rejects. The hint text / autofill hint is the signal that identifies them.
 */
class OneTimeCodeFieldTest {
    private val editor = FakeEditor()
    private val controller = KeyboardController(editor, clock = { 10_000L }).apply {
        updateSettings(KeyboardSettings())
    }

    @Test fun `hint text marks a plain text field as a code box`() {
        for (hint in listOf(
            "Enter the 6-digit code",
            "Verification code",
            "Enter OTP",
            "One-time code",
            "Security code",
            "ভেরিফিকেশন কোড দিন",
        )) {
            val field = FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = hint)
            assertTrue("$hint", field.isOneTimeCode)
            assertTrue("$hint: no suggestions", field.noSuggestions)
            assertTrue("$hint: sensitive", field.isSensitive)
        }
    }

    @Test fun `test 2 hints - bangla passcode and pin boxes are code boxes`() {
        for (hint in listOf(
            "ভেরিফিকেশন কোড দিন", "যাচাইকরণ কোড", "ওটিপি দিন", "পিন কোড", "কোড দিন",
            "Enter passcode", "PIN code", "Verification PIN", "Enter code", "Code",
            "Enter 6 digits", "TOTP",
        )) {
            assertTrue(hint, FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = hint).isOneTimeCode)
        }
        // Ordinary code boxes of other kinds stay ordinary.
        for (hint in listOf("Promo code", "Zip code", "Barcode", "hotpot", "প্রোমো কোড", "Search codes")) {
            assertFalse(hint, FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = hint).isOneTimeCode)
        }
    }

    @Test fun `test 3 hints - enter the code sent to you and bangla forms`() {
        for (hint in listOf(
            "Enter the code sent to your phone", "Enter your code", "Enter the code we sent you",
            "Code sent via SMS", "Enter code from SMS", "Enter your PIN", "Type your PIN",
            "Confirm code", "কোডটি লিখুন", "আপনার কোড দিন", "এসএমএসে পাঠানো কোড",
            "আপনার পিন দিন", "পিনটি দিন", "কোড দিন এখানে",
        )) {
            assertTrue(hint, FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = hint).isOneTimeCode)
        }
        // Still ordinary: a promo box, and a search box whatever its action says.
        for (hint in listOf("Enter promo code", "Search verification code", "খুঁজুন কোড")) {
            assertFalse(hint, FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = hint).isOneTimeCode)
        }
        // A strong hint counts even when the app set prose flags on the code box
        // (CAP_SENTENCES on every text field); several lines still never counts.
        val prose = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        assertTrue(FieldClassifier.classify(prose, 0, hintText = "Verification code").isOneTimeCode)
        assertTrue(FieldClassifier.classify(prose, 0, hintText = "Enter OTP").isOneTimeCode)
        assertFalse(
            FieldClassifier.classify(
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE, 0,
                hintText = "Verification code",
            ).isOneTimeCode,
        )
    }

    @Test fun `digits commit as ASCII in a code box on the fixed Bangla layouts`() {
        // জাতীয়, প্রভাত and বাংলা (বাংলাদেশ): their digit keys are Bangla digits,
        // which must land as ASCII in a code box and stay Bangla in an ordinary box.
        for (layout in listOf(LayoutId.NATIONAL, LayoutId.PROBHAT, LayoutId.GBOARD)) {
            val codeEditor = FakeEditor()
            val code = KeyboardController(codeEditor, clock = { 10_000L }).apply {
                updateSettings(KeyboardSettings(enabledLayouts = LayoutId.entries))
                onStartInput(
                    FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = "Enter the code sent to your phone"),
                    restarting = false,
                )
                onKey(KeyAction.SelectLayout(layout))
            }
            listOf("১", "২", "৩", "৪", "৫", "৬").forEach { code.onKey(KeyAction.Text(it)) }
            assertEquals("$layout code box", "123456", codeEditor.text.toString())
            assertEquals(null, codeEditor.composingText)

            val normalEditor = FakeEditor()
            val normal = KeyboardController(normalEditor, clock = { 10_000L }).apply {
                updateSettings(KeyboardSettings(enabledLayouts = LayoutId.entries))
                onStartInput(FieldInfo(), restarting = false)
                onKey(KeyAction.SelectLayout(layout))
            }
            listOf("১", "২", "৩").forEach { normal.onKey(KeyAction.Text(it)) }
            assertEquals("$layout ordinary box keeps Bangla digits", "১২৩", normalEditor.text.toString())
        }
    }

    @Test fun `autofill hint marks a code box`() {
        val field = FieldClassifier.classify(
            InputType.TYPE_CLASS_TEXT, 0, autofillHints = arrayOf("smsOTPCode"),
        )
        assertTrue(field.isOneTimeCode)
    }

    @Test fun `ordinary boxes are not code boxes`() {
        // Prose flags: a chat box keeps normal typing whatever its hint says.
        val chat = FieldClassifier.classify(
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                InputType.TYPE_TEXT_FLAG_AUTO_CORRECT,
            EditorInfo.IME_ACTION_SEND,
            hintText = "Type the code here",
        )
        assertFalse(chat.isOneTimeCode)
        // Word boundaries: postcode/decode are not codes.
        for (hint in listOf("Enter your postcode", "Decode this message", "Message")) {
            assertFalse(hint, FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = hint).isOneTimeCode)
        }
        // No hint at all: unchanged behaviour.
        assertFalse(FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0).isOneTimeCode)
    }

    @Test fun `digits commit as ASCII in a code box even on the Avro layout`() {
        val field = FieldClassifier.classify(
            InputType.TYPE_CLASS_TEXT, 0, hintText = "Verification code",
        )
        controller.onStartInput(field, restarting = false)
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        listOf("1", "2", "3", "4", "5", "6").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("123456", editor.text.toString())
        assertEquals(null, editor.composingText)
        // Bangla digit keys land as ASCII too, and delete removes the digit itself.
        editor.text.setLength(0)
        listOf("৯", "৮").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("98", editor.text.toString())
        controller.onKey(KeyAction.Delete)
        assertEquals("9", editor.text.toString())
    }

    @Test fun `a code box field info commits plain text`() {
        controller.onStartInput(
            FieldInfo(kind = FieldKind.TEXT, isOneTimeCode = true), restarting = false,
        )
        controller.onKey(KeyAction.SelectLayout(LayoutId.AVRO))
        listOf("7", "7", "7").forEach { controller.onKey(KeyAction.Text(it)) }
        assertEquals("777", editor.text.toString())
        assertEquals(null, editor.composingText)
    }

    @Test fun `test 4 - generic and BD hints, policy off, paste ascii`() {
        val prose = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        for (hint in listOf("Enter your PIN", "কোডটি লিখুন", "bKash PIN", "PIN number", "সিকিউরিটি কোড", "লগইন কোড")) {
            assertTrue(hint, FieldClassifier.classify(prose, 0, hintText = hint).isOneTimeCode)
        }
        // A chat box mentioning code keeps normal typing.
        assertFalse(FieldClassifier.classify(prose, 0, hintText = "Type the code here").isOneTimeCode)
        val field = FieldClassifier.classify(InputType.TYPE_CLASS_TEXT, 0, hintText = "Verification code")
        val policy = com.likhon.nokshikeyboard.core.field.SuggestionPolicy.of(field)
        assertFalse(policy.words); assertFalse(policy.predictTouch); assertFalse(policy.learn)
        // Paste into a code box lands as ASCII digits.
        controller.onStartInput(field, restarting = false)
        controller.onKey(KeyAction.PasteText("১২৩৪৫৬"))
        assertEquals("123456", editor.text.toString())
    }
}
