package com.likhon.nokshikeyboard.core.packs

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
        LanguagePack("lang-nepali", "Nepali", "नेपाली", listOf("ne"), "", "font-noto-devanagari"), LanguagePack("lang-sylheti", "Sylheti", "সিলেটি", listOf("syl"), "", "font-system"), LanguagePack("lang-chakma", "Chakma", "চাকমা", listOf("ccp"), "", "font-system"), LanguagePack("lang-german", "German", "Deutsch", listOf("de"), "", "font-system"), LanguagePack("lang-spanish", "Spanish", "Español", listOf("es"), "", "font-system"), LanguagePack("lang-portuguese", "Portuguese", "Português", listOf("pt"), "", "font-system"), LanguagePack("lang-chinese", "Chinese", "中文", listOf("zh"), "", "font-system"), LanguagePack("lang-japanese", "Japanese", "日本語", listOf("ja"), "", "font-system"),
        LanguagePack("lang-sanskrit", "Sanskrit", "সংস্কৃত", listOf("sa-devanagari"), "", "font-noto-devanagari")
    )
    fun byId(id: String): LanguagePack? = ALL.firstOrNull { it.id == id }
}


object DownloadablePacks {
    data class Manifest(val id: String, val version: Int, val url: String, val sha256: String)
    private const val BASE = "https://github.com/saha-likhon/Nokshi-Keyboard/releases/download/packs-v4/"
    val ALL = listOf(
        Manifest("lang-nepali", 4, BASE + "ne.zip", "775f1f4dcafa18c5fce1b0409d4587ee6d24a1e7b144f245fd6bd9ea56ab5dcc"),
        Manifest("lang-chakma", 4, BASE + "ccp.zip", "884c71da5df4ff5c6b4a1d53c52b64e5c13c045ed8bfd5a68d2f17a609ace591"),
        Manifest("lang-sylheti", 4, BASE + "syl.zip", "3ce0c64d8566b8dd79dd5ede315f18338610da62d29c51be1b08f0ce42e20d9c"),
        Manifest("lang-german", 4, BASE + "de.zip", "a5291094d89459a5e4f556d5205a37d188d1e3ab4677be643f969134f0440d98"),
        Manifest("lang-spanish", 4, BASE + "es.zip", "15aed5350e56aeb2647f53f798c96f51d47f7c79b1b32128f8a265a91c23b20b"),
        Manifest("lang-portuguese", 4, BASE + "pt.zip", "b84d91a556f1ef69ff08c1c6bf90ee71d494f6431ad9b719c25cb8e8a9fc5fae"),
        Manifest("lang-chinese", 4, BASE + "zh.zip", "69e5a7281def5a323590e391fab43b115082b3020a094266c435f9036ff9296a"),
        Manifest("lang-japanese", 4, BASE + "ja.zip", "4e31987909c9a7ecb00e2c5ddb6a72f643459f4fa2da9fec5e889ea97dde3abe")
    )
}
