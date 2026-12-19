package com.likhon.nokshikeyboard.core.field

import android.text.InputType
import android.view.inputmethod.EditorInfo

enum class FieldKind { TEXT, EMAIL, URI, NUMBER, PHONE, DATETIME, RAW }

/** What the Enter key should do in the current field. */
enum class EnterAction { NEWLINE, GO, SEARCH, SEND, NEXT, DONE, PREVIOUS }

/**
 * Everything the keyboard needs to know about the focused text field, derived from
 * `EditorInfo.inputType` and `EditorInfo.imeOptions` by [FieldClassifier].
 */
data class FieldInfo(
    val kind: FieldKind = FieldKind.TEXT,
    val isPassword: Boolean = false,
    val multiline: Boolean = false,
    /** The app asked for no suggestions: words may be offered, never applied or learned. */
    val noSuggestions: Boolean = false,
    /** The app asked the keyboard not to learn (incognito tabs, banking apps). */
    val noPersonalizedLearning: Boolean = false,
    /** The app asked for plain ASCII only (IME_FLAG_FORCE_ASCII): commit at once, no composing. */
    val forceAscii: Boolean = false,
    /**
     * A one-time-code / verification-code box. Its digits commit as plain ASCII at once and
     * nothing is learned from it, whatever layout is showing.
     */
    val isOneTimeCode: Boolean = false,
    val enterAction: EnterAction = EnterAction.NEWLINE,
    /** The raw EditorInfo action id to send for [enterAction] (unused for NEWLINE). */
    val editorActionId: Int = EditorInfo.IME_ACTION_UNSPECIFIED,
) {
    /**
     * Sensitive fields get no learning and no clipboard capture; passwords get no suggestions
     * either (see [SuggestionPolicy]). See docs/ARCHITECTURE.md §8.
     */
    val isSensitive: Boolean get() = isPassword || noPersonalizedLearning || isOneTimeCode

    companion object {
        val DEFAULT = FieldInfo()
    }
}

object FieldClassifier {

    /**
     * Words that mark a verification-code box in its hint text or autofill hints. Many apps
     * (WhatsApp/Gmail code entry among them) declare a plain text field and only filter digits,
     * so the hint is the only signal the keyboard gets. Matched on word boundaries so ordinary
     * boxes ("Enter your postcode", "Decode this") are not caught.
     */
    // The Bangla alternatives sit outside the \b group: with ASCII word boundaries
    // a Bangla hint never matched at all ("ভেরিফিকেশন কোড" was missed), and a
    // trailing vowel sign is not a word character for a closing \b either.
    /** Keyword hints ("Verification code", "OTP", "ভেরিফিকেশন কোড"): a code box even
     *  when the app also set prose flags on it. */
    private val CODE_HINT = Regex(
        """(?iu)(?:\b(?:otp|totp|passcode|pin\s?code|one[-\s]?time\s?(?:code|password|pin)|""" +
            """(?:verification|security|confirm(?:ation)?|auth(?:entication)?|login|sign[-\s]?in|sms)\s?(?:code|pin)|""" +
            """2fa|two[-\s]?factor|\d[-\s]?digits?(?:\s?code)?|""" +
            """(?:bkash|nagad|rocket)\s?pin|your\s?pin|pin\s?number|new\s?pin)\b|""" +
            """ভেরিফিকেশন\s?কোড|যাচাই(?:করণ|য়ের)?\s?কোড|নিশ্চিতকরণ\s?কোড|পিন\s?কোড|""" +
            """সিকিউরিটি\s?কোড|লগইন\s?কোড|কোড\s?নম্বর|পিন\s?নম্বর|""" +
            """[0-9০-৯][-\s]?সংখ্যার\s?কোড|ওটিপি|এসএমএস(?:ে)?\s?কোড)""",
    )
    /** Generic hints ("Enter the code sent to your phone", "Enter your PIN",
     *  "কোডটি লিখুন"): a code box only without prose flags, so a chat box saying
     *  "Type the code here" keeps normal typing. Only "the"/"your" may sit between
     *  the verb and code/pin, so "Enter promo code" stays an ordinary box. */
    private val CODE_HINT_GENERIC = Regex(
        """(?iu)(?:\b(?:(?:enter|type|input|give)\s+(?:the\s+|your\s+)?(?:code|pin)|code\s+sent)\b|""" +
            """(?:কোড|পিন)(?:টি|টা)?\s?(?:দিন|লিখুন|বসান)|আপনার\s?(?:কোড|পিন)|পাঠানো\s?কোড)""",
    )
    private val CODE_HINT_GENERIC_STRONG = Regex(
        """(?iu)(?:\b(?:(?:enter|type|input|give)\s+your\s+(?:code|pin)|code\s+sent)\b|""" +
            """(?:কোড|পিন)(?:টি|টা)\s?(?:দিন|লিখুন|বসান)|আপনার\s?(?:কোড|পিন)|পাঠানো\s?কোড)""",
    )
    /** A hint that is a search box ("Search verification code"), whatever its action. */
    private val SEARCH_HINT = Regex("""(?iu)^\s*(?:search\b|খুঁজুন|খুজুন)""")
    /** A hint that is only "Code", "Enter PIN", "কোড দিন" and the like. */
    private val CODE_HINT_WHOLE = Regex(
        """(?iu)^\s*(?:(?:enter|type|input|give)\s+(?:the\s+)?(?:code|pin)|code|pin|""" +
            """(?:কোড|পিন)(?:\s+(?:দিন|লিখুন|বসান))?)\s*[.:]?\s*$""",
    )
    private val CODE_AUTOFILL =
        setOf("smsOTPCode", "oneTimeCode", "otp", "verificationCode", "one-time-code", "sms-otp", "sms_otp")

    fun classify(
        inputType: Int,
        imeOptions: Int,
        hintText: CharSequence? = null,
        autofillHints: Array<out String>? = null,
    ): FieldInfo {
        val cls = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val flags = inputType and InputType.TYPE_MASK_FLAGS

        val kind: FieldKind
        var password = false
        when (cls) {
            InputType.TYPE_CLASS_TEXT -> {
                kind = when (variation) {
                    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                    InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> FieldKind.EMAIL
                    InputType.TYPE_TEXT_VARIATION_URI -> FieldKind.URI
                    else -> FieldKind.TEXT
                }
                password = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            }
            InputType.TYPE_CLASS_NUMBER -> {
                kind = FieldKind.NUMBER
                password = variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            }
            InputType.TYPE_CLASS_PHONE -> kind = FieldKind.PHONE
            InputType.TYPE_CLASS_DATETIME -> kind = FieldKind.DATETIME
            else -> kind = FieldKind.RAW
        }

        val isText = cls == InputType.TYPE_CLASS_TEXT
        val multiline = isText && (flags and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        // Some apps (Instagram chats and comments, for one) set NO_SUGGESTIONS on ordinary writing
        // boxes. A box that also asks for sentence capitals, autocorrect or several lines is
        // meant for prose, so the flag is ignored there and autocorrect and learning work. Code,
        // captcha and similar fields lack these flags and keep it, which stops the keyboard from
        // changing or learning their text; password fields are handled separately.
        val proseFlags = InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS or
            InputType.TYPE_TEXT_FLAG_AUTO_CORRECT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        val looksLikeProse = (flags and proseFlags) != 0
        val noLearning = (imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
        val forceAscii = (imeOptions and EditorInfo.IME_FLAG_FORCE_ASCII) != 0

        val actionId = imeOptions and EditorInfo.IME_MASK_ACTION
        // A search box wants suggestions whatever the app says (Facebook Lite sets the flag on its
        // search field); codes and captchas ask for Next or Done, not Search.
        val searchBox = actionId == EditorInfo.IME_ACTION_SEARCH && (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
        val noSuggestions = isText && !looksLikeProse && !searchBox && (flags and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0
        val enter = if ((imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            EnterAction.NEWLINE
        } else {
            when (actionId) {
                EditorInfo.IME_ACTION_GO -> EnterAction.GO
                EditorInfo.IME_ACTION_SEARCH -> EnterAction.SEARCH
                EditorInfo.IME_ACTION_SEND -> EnterAction.SEND
                EditorInfo.IME_ACTION_NEXT -> EnterAction.NEXT
                EditorInfo.IME_ACTION_DONE -> EnterAction.DONE
                EditorInfo.IME_ACTION_PREVIOUS -> EnterAction.PREVIOUS
                else -> EnterAction.NEWLINE
            }
        }

        // A code box is never a search box and never several lines; the hint/autofill
        // signal only counts on a plain text or number field. A strong hint
        // ("Verification code", "Enter OTP") counts even when the app also set prose
        // flags (some apps set CAP_SENTENCES on every text field, code boxes included);
        // a bare "Code"/"কোড দিন" hint counts only without prose flags, so a chat box
        // mentioning "code" in passing keeps normal typing.
        val strongHint = autofillHints?.any { it in CODE_AUTOFILL } == true ||
            (hintText != null && CODE_HINT.containsMatchIn(hintText))
        // Specific generic hints ("Enter your PIN", "কোডটি লিখুন") count even with
        // prose flags; a bare "Code"/"Enter the code" only without them, so a chat
        // box saying "Type the code here" keeps normal typing.
        val genericStrong = hintText != null && CODE_HINT_GENERIC_STRONG.containsMatchIn(hintText)
        val wholeHint = hintText != null &&
            (CODE_HINT_WHOLE.matches(hintText) || CODE_HINT_GENERIC.containsMatchIn(hintText))
        val searchHint = hintText != null && SEARCH_HINT.containsMatchIn(hintText)
        val oneTimeCode = !searchBox && !searchHint && !multiline &&
            (kind == FieldKind.TEXT || kind == FieldKind.NUMBER) &&
            (strongHint || genericStrong || (!looksLikeProse && wholeHint))

        return FieldInfo(
            kind = kind,
            isPassword = password,
            multiline = multiline,
            noSuggestions = noSuggestions || oneTimeCode,
            noPersonalizedLearning = noLearning,
            forceAscii = forceAscii,
            isOneTimeCode = oneTimeCode,
            enterAction = enter,
            editorActionId = actionId,
        )
    }
}
