package com.yeamin.jolpai.core.packs

/** v4 packs: OTP, emoji, font, suggestion, language and downloadable packs. Pure data + helpers, no Android deps. */
object Otp {
    private val KEYWORDS = listOf("otp", "code", "verification", "verify", "ওটিপি", "কোড", "যাচাই")
    private val CODE = Regex("(?<!\\d)(\\d{4,8})(?!\\d)")
    fun extract(text: String): String? {
        val lower = text.lowercase()
        val candidates = CODE.findAll(text).map { it.value }.toList()
        if (candidates.isEmpty()) return null
        if (KEYWORDS.none { lower.contains(it) }) return candidates.singleOrNull()
        return candidates.maxByOrNull { c -> if (c.length == 6) 2 else if (c.length == 4) 1 else 0 }
    }
    fun suggestion(text: String?): List<String> = listOfNotNull(text?.let { extract(it) }); fun extractForPaste(text: String?): String? { val t = text ?: return null; val lower = t.lowercase(); return if (KEYWORDS.any { lower.contains(it) }) extract(t) else null }
    fun isOtpField(hint: String?, inputType: Int): Boolean {
        val h = hint?.lowercase().orEmpty()
        return KEYWORDS.any { h.contains(it) } || inputType == 0x00000090
    }
}

data class Pack(val id: String, val title: String, val titleBn: String, val items: List<String>, val bundled: Boolean = true)

object EmojiPacks {
    val ALL = listOf(
        Pack("emoji-faces", "Faces", "মুখ", listOf("😀", "😂", "🥰", "😍", "🤔", "😴", "🥺", "😎")),
        Pack("emoji-bangla", "Bangla life", "বাংলা জীবন", listOf("🇧🇩", "🌧️", "🍵", "🍚", "🐟", "🚲", "🛺", "🌺")),
        Pack("emoji-islamic", "Islamic", "ইসলামিক", listOf("🕌", "🌙", "🤲", "📿", "☪️", "🕋")),
        Pack("emoji-hindu", "Hindu", "হিন্দু", listOf("🛕", "🪔", "🕉️", "🌸", "🙏")),
        Pack("emoji-work", "Work", "কাজ", listOf("💼", "📱", "💻", "📚", "✍️", "✅"))
    )
    fun byId(id: String): Pack? = ALL.firstOrNull { it.id == id }
}

object FontPacks {
    data class FontPack(val id: String, val title: String, val family: String, val scripts: List<String>)
    val ALL = listOf(
        FontPack("font-system", "System", "sans-serif", listOf("bn", "en", "ar", "hi", "ur")),
        FontPack("font-noto-bangla", "Noto Sans Bengali", "noto-sans-bengali", listOf("bn")),
        FontPack("font-noto-arabic", "Noto Naskh Arabic", "noto-naskh-arabic", listOf("ar", "ur")),
        FontPack("font-noto-devanagari", "Noto Sans Devanagari", "noto-sans-devanagari", listOf("hi", "sa")),
        FontPack("font-hind-siliguri", "Hind Siliguri", "hind-siliguri", listOf("bn", "en"))
    )
    fun byId(id: String): FontPack? = ALL.firstOrNull { it.id == id }
    fun forScript(script: String): List<FontPack> = ALL.filter { script in it.scripts }
}

object SuggestionPacks { val WORDS: List<String> by lazy { ALL.flatMap { it.items }.distinct() }
    val ALL = listOf(
        Pack("suggest-bangla-common", "Bangla common", "বাংলা সাধারণ", listOf("আমি", "তুমি", "আপনি", "ধন্যবাদ", "কেমন আছেন")),
        Pack("suggest-banglish", "Banglish", "বাংলিশ", listOf("ami", "tumi", "kemon acho", "dhonnobad", "bhalo")),
        Pack("suggest-english", "English", "ইংরেজি", listOf("the", "and", "thanks", "please", "hello")),
        Pack("suggest-arabic", "Arabic", "আরবি", listOf("السلام", "شكرا", "مرحبا")),
        Pack("suggest-hindi", "Hindi", "হিন্দি", listOf("नमस्ते", "धन्यवाद", "कैसे हो")),
        Pack("suggest-urdu", "Urdu", "উর্দু", listOf("سلام", "شکریہ", "کیسے ہو"))
    )
    fun byId(id: String): Pack? = ALL.firstOrNull { it.id == id }
}

object LanguagePacks {
    data class LanguagePack(val id: String, val title: String, val titleBn: String, val layouts: List<String>, val suggestionPack: String = "", val fontPack: String = "")
    val ALL = listOf(
        LanguagePack("lang-bangla", "Bangla", "বাংলা", listOf("bn-avro", "bn-national", "bn-bornokromik", "bn-national-2018"), "suggest-bangla-common", "font-noto-bangla"),
        LanguagePack("lang-english", "English", "ইংরেজি", listOf("en-qwerty"), "suggest-english", "font-system"),
        LanguagePack("lang-arabic", "Arabic", "আরবি", listOf("ar-harakat"), "suggest-arabic", "font-noto-arabic"),
        LanguagePack("lang-hindi", "Hindi", "হিন্দি", listOf("hi-devanagari"), "suggest-hindi", "font-noto-devanagari"),
        LanguagePack("lang-urdu", "Urdu", "উর্দু", listOf("ur"), "suggest-urdu", "font-noto-arabic"),
        LanguagePack("lang-assamese", "Assamese", "অসমীয়া", listOf("as"), "", "font-noto-bangla"),
        LanguagePack("lang-nepali", "Nepali", "नेपाली", listOf("ne"), "", "font-noto-devanagari"),
        LanguagePack("lang-sanskrit", "Sanskrit", "সংস্কৃত", listOf("sa-devanagari"), "", "font-noto-devanagari")
    )
    fun byId(id: String): LanguagePack? = ALL.firstOrNull { it.id == id }
}

object DownloadablePacks {
    data class Manifest(val packId: String, val version: Int, val url: String, val sha256: String)
    val ALL = listOf(
        Manifest("lang-nepali", 1, "packs-v4/lang-nepali.zip", ""),
        Manifest("lang-chakma", 1, "packs-v4/lang-chakma.zip", ""),
        Manifest("lang-sylheti", 1, "packs-v4/lang-sylheti.zip", ""),
        Manifest("lang-german", 1, "packs-v4/lang-german.zip", ""),
        Manifest("lang-spanish", 1, "packs-v4/lang-spanish.zip", ""),
        Manifest("lang-portuguese", 1, "packs-v4/lang-portuguese.zip", ""),
        Manifest("lang-chinese", 1, "packs-v4/lang-chinese.zip", ""),
        Manifest("lang-japanese", 1, "packs-v4/lang-japanese.zip", "")
    )
    fun byId(id: String): Manifest? = ALL.firstOrNull { it.packId == id }
}
