package com.likhon.nokshikeyboard

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.packs.DownloadablePacks
import com.likhon.nokshikeyboard.core.packs.EmojiPacks
import com.likhon.nokshikeyboard.core.packs.FontPacks
import com.likhon.nokshikeyboard.core.packs.LanguagePacks
import com.likhon.nokshikeyboard.core.packs.SuggestionPacks
import com.likhon.nokshikeyboard.core.smart.EmojiSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Packs: downloadable language data, bundled emoji/suggestion packs, font packs and the
 * language layouts each pack brings. Every card says what the pack is in plain words
 * (English and Bangla), layout ids are shown by their clear names, and font previews are
 * set in a font that matches the pack instead of the default.
 */
@Composable
fun PacksScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nokshi_packs", Context.MODE_PRIVATE) }
    var emojiSize by remember { mutableStateOf(prefs.getString("emoji_size", "medium") ?: "medium") }
    var fontPack by remember { mutableStateOf(prefs.getString("font_pack", "font-system") ?: "font-system") }
    var smart by remember { mutableStateOf(prefs.getBoolean("smart_suggestions", true)) }
    var query by remember { mutableStateOf("") }
    var installed by remember {
        mutableStateOf(DownloadablePacks.ALL.filter { PackInstaller.isInstalled(context, it.id) }.map { it.id }.toSet())
    }
    var busy by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { PackInstaller.loadInstalled(context) } }
    fun matches(text: String) = query.isBlank() || text.contains(query, ignoreCase = true)

    Column(
        Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(tr("Packs", "প্যাক"), style = MaterialTheme.typography.headlineSmall, fontFamily = NokshiBody)
        Text(
            tr(
                "Extra languages, fonts, emoji and suggestion words. Download only what you need; everything works offline afterwards.",
                "বাড়তি ভাষা, ফন্ট, ইমোজি আর সাজেশন শব্দ। যেটা দরকার শুধু সেটাই নামান; নামানোর পর সব অফলাইনে চলবে।",
            ),
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = NokshiBody,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            query, { query = it },
            label = { Text(tr("Search packs", "প্যাক খুঁজুন"), fontFamily = NokshiBody) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        if (status.isNotEmpty()) Text(status, fontFamily = NokshiBody, color = MaterialTheme.colorScheme.primary)

        SectionTitle(tr("Emoji size", "ইমোজির আকার"), tr("How big emoji look in the emoji panel.", "ইমোজি প্যানেলে ইমোজি কত বড় দেখাবে।"))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EmojiSize.entries.forEach { size ->
                        val label = emojiSizeLabel(size.name)
                        if (emojiSize == size.name.lowercase()) {
                            Button(modifier = Modifier.weight(1f), onClick = {}) { Text(label, fontFamily = NokshiBody) }
                        } else {
                            OutlinedButton(modifier = Modifier.weight(1f), onClick = {
                                emojiSize = size.name.lowercase()
                                prefs.edit().putString("emoji_size", emojiSize).apply()
                            }) { Text(label, fontFamily = NokshiBody) }
                        }
                    }
                }
                Text("😀 😍 🎉", fontSize = (20 * emojiSizeScale(emojiSize)).sp)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Smart suggestions", "স্মার্ট সাজেশন"), style = MaterialTheme.typography.titleMedium, fontFamily = NokshiBody)
                    Text(
                        tr("Learn from what you type and suggest the next word.", "আপনার লেখা থেকে শিখে পরের শব্দ সাজেস্ট করবে।"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NokshiBody,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(smart, { smart = it; prefs.edit().putBoolean("smart_suggestions", it).apply() })
            }
        }

        if (DownloadablePacks.ALL.any { matches(it.id + downloadablePackName(it.id)) }) SectionTitle(
            tr("Downloadable language packs", "ডাউনলোডযোগ্য ভাষা প্যাক"),
            tr("Word lists for suggestions and autocorrect, checked with SHA-256.", "সাজেশন ও অটোকারেক্টের শব্দতালিকা, SHA-256 দিয়ে যাচাই করা।"),
        )
        DownloadablePacks.ALL.filter { matches(it.id + downloadablePackName(it.id)) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(downloadablePackName(pack.id), style = MaterialTheme.typography.titleMedium, fontFamily = NokshiBody, fontWeight = FontWeight.SemiBold)
                    Text(downloadablePackDescription(pack.id), style = MaterialTheme.typography.bodyMedium, fontFamily = NokshiBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(tr("Version ${pack.version} · SHA-256 verified", "সংস্করণ ${pack.version} · SHA-256 যাচাই করা"), style = MaterialTheme.typography.bodySmall, fontFamily = NokshiBody)
                    if (pack.id in installed) {
                        OutlinedButton(enabled = busy == null, onClick = {
                            busy = pack.id
                            scope.launch(Dispatchers.IO) {
                                PackInstaller.remove(context, pack.id)
                                withContext(Dispatchers.Main) {
                                    installed = installed - pack.id; busy = null
                                    status = tr("${downloadablePackName(pack.id)} removed", "${downloadablePackName(pack.id)} সরানো হয়েছে")
                                }
                            }
                        }) { Text(if (busy == pack.id) tr("Working…", "কাজ চলছে…") else tr("Remove", "সরান"), fontFamily = NokshiBody) }
                    } else {
                        Button(enabled = busy == null, onClick = {
                            busy = pack.id; status = tr("Downloading ${downloadablePackName(pack.id)}…", "${downloadablePackName(pack.id)} ডাউনলোড হচ্ছে…")
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val count = PackInstaller.install(context, pack)
                                    withContext(Dispatchers.Main) {
                                        installed = installed + pack.id; busy = null
                                        status = tr("${downloadablePackName(pack.id)} installed: $count words", "${downloadablePackName(pack.id)} ইনস্টল হয়েছে: $count শব্দ")
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) { busy = null; status = tr("Failed: ", "ব্যর্থ: ") + (e.message ?: e.javaClass.simpleName) }
                                }
                            }
                        }) { Text(if (busy == pack.id) tr("Downloading…", "ডাউনলোড হচ্ছে…") else tr("Download", "ডাউনলোড"), fontFamily = NokshiBody) }
                    }
                }
            }
        }

        if ((EmojiPacks.ALL + SuggestionPacks.ALL).any { matches(it.id + it.title) }) SectionTitle(
            tr("Bundled packs", "বিল্ট-ইন প্যাক"),
            tr("Already in the app, nothing to download.", "অ্যাপেই আছে, ডাউনলোড লাগবে না।"),
        )
        (EmojiPacks.ALL + SuggestionPacks.ALL).filter { matches(it.title) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pack.title, style = MaterialTheme.typography.titleMedium, fontFamily = NokshiBody, fontWeight = FontWeight.SemiBold)
                    Text(pack.items.joinToString(" "), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (FontPacks.ALL.any { matches(it.id + it.title) }) SectionTitle(
            tr("Font packs", "ফন্ট প্যাক"),
            tr("The font the keys and suggestions are drawn in.", "কি আর সাজেশন যে ফন্টে দেখাবে।"),
        )
        FontPacks.ALL.filter { matches(it.title) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(fontPackSample(pack.id), fontSize = 26.sp, fontFamily = fontPackFamily(pack.family))
                    Text(pack.title, style = MaterialTheme.typography.titleMedium, fontFamily = NokshiBody, fontWeight = FontWeight.SemiBold)
                    Text(fontPackDescription(pack.id), style = MaterialTheme.typography.bodyMedium, fontFamily = NokshiBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (fontPack == pack.id) {
                        Button(modifier = Modifier.align(Alignment.End), onClick = {}) { Text(tr("Active", "চালু আছে"), fontFamily = NokshiBody) }
                    } else {
                        OutlinedButton(enabled = busy == null, onClick = {
                            busy = pack.id; status = tr("Downloading ${pack.title}…", "${pack.title} ডাউনলোড হচ্ছে…")
                            scope.launch {
                                val ok = FontPackInstaller.downloadAndApply(context, pack.id, pack.title)
                                if (ok) {
                                    vm.applyFontPack(pack.title); fontPack = pack.id
                                    prefs.edit().putString("font_pack", pack.id).apply()
                                    status = tr("${pack.title} applied", "${pack.title} চালু হয়েছে")
                                } else {
                                    status = tr("Font download failed", "ফন্ট ডাউনলোড ব্যর্থ হয়েছে")
                                }
                                busy = null
                            }
                        }) { Text(if (busy == pack.id) tr("Downloading…", "ডাউনলোড হচ্ছে…") else tr("Download & use", "ডাউনলোড করে ব্যবহার করুন"), fontFamily = NokshiBody) }
                    }
                }
            }
        }

        if (LanguagePacks.ALL.any { matches(it.id + it.title) }) SectionTitle(
            tr("Language packs", "ভাষা প্যাক"),
            tr("The keyboard layouts each language brings.", "প্রতিটি ভাষায় যেসব কিবোর্ড লেআউট পাবেন।"),
        )
        LanguagePacks.ALL.filter { matches(it.title + it.titleBn) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${pack.title} · ${pack.titleBn}", style = MaterialTheme.typography.titleMedium, fontFamily = NokshiBody, fontWeight = FontWeight.SemiBold)
                    Text(languagePackDescription(pack.id), style = MaterialTheme.typography.bodyMedium, fontFamily = NokshiBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        tr("Layouts: ", "লেআউট: ") + pack.layouts.joinToString(" · ") { layoutClearName(it) },
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NokshiBody,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionTitle(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontFamily = NokshiBody, fontWeight = FontWeight.SemiBold)
        Text(description, style = MaterialTheme.typography.bodyMedium, fontFamily = NokshiBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun emojiSizeLabel(name: String): String = when (name) {
    "SMALL" -> tr("Small", "ছোট")
    "MEDIUM" -> tr("Medium", "মাঝারি")
    "LARGE" -> tr("Large", "বড়")
    "XLARGE" -> tr("Extra large", "অতি বড়")
    else -> name
}

private fun emojiSizeScale(size: String): Float = when (size) {
    "small" -> 0.85f
    "large" -> 1.2f
    "xlarge" -> 1.5f
    else -> 1f
}

/** A layout id in clear words, never the raw id. */
private fun layoutClearName(id: String): String =
    LayoutId.entries.firstOrNull { it.storageKey == id }?.displayName ?: when (id) {
        "en-qwerty" -> tr("English QWERTY", "ইংরেজি QWERTY")
        "ur" -> "اردو (Urdu)"
        "as" -> "অসমীয়া (Assamese)"
        else -> id.replace('-', ' ').replaceFirstChar { it.uppercase() }
    }

private fun downloadablePackName(id: String): String = when (id) {
    "lang-bangla" -> tr("Bangla word list", "বাংলা শব্দতালিকা")
    "lang-english" -> tr("English word list", "ইংরেজি শব্দতালিকা")
    "lang-arabic" -> tr("Arabic word list", "আরবি শব্দতালিকা")
    "lang-hindi" -> tr("Hindi word list", "হিন্দি শব্দতালিকা")
    else -> id.removePrefix("lang-").replace('-', ' ').replaceFirstChar { it.uppercase() } +
        tr(" word list", " শব্দতালিকা")
}

private fun downloadablePackDescription(id: String): String = when (id) {
    "lang-bangla" -> tr("Bangla suggestions and autocorrect while you type.", "লেখার সময় বাংলা সাজেশন ও অটোকারেক্ট।")
    "lang-english" -> tr("English suggestions and autocorrect while you type.", "লেখার সময় ইংরেজি সাজেশন ও অটোকারেক্ট।")
    "lang-arabic" -> tr("Arabic suggestions and autocorrect while you type.", "লেখার সময় আরবি সাজেশন ও অটোকারেক্ট।")
    "lang-hindi" -> tr("Hindi suggestions and autocorrect while you type.", "লেখার সময় হিন্দি সাজেশন ও অটোকারেক্ট।")
    else -> tr("Suggestions and autocorrect while you type.", "লেখার সময় সাজেশন ও অটোকারেক্ট।")
}

private fun languagePackDescription(id: String): String = when (id) {
    "bangla" -> tr("Avro phonetic, Jatiya and more Bangla layouts.", "অভ্র ফোনেটিক, জাতীয়সহ আরও বাংলা লেআউট।")
    "english" -> tr("The familiar QWERTY layout for English.", "ইংরেজির পরিচিত QWERTY লেআউট।")
    "arabic" -> tr("Arabic letters with harakat marks.", "হারাকাত চিহ্নসহ আরবি অক্ষর।")
    "hindi" -> tr("Devanagari layout for Hindi.", "হিন্দির জন্য দেবনাগরী লেআউট।")
    "urdu" -> tr("Urdu layout in Nastaliq script.", "নাস্তালিক হরফে উর্দু লেআউট।")
    "assamese" -> tr("Assamese layout for typing অসমীয়া.", "অসমীয়া লেখার লেআউট।")
    "nepali" -> tr("Devanagari layout for Nepali.", "নেপালির জন্য দেবনাগরী লেআউট।")
    "sylheti" -> tr("Sylheti Nagri, the script of Sylhet.", "সিলেটের নিজস্ব সিলেটি নাগরি হরফ।")
    "chakma" -> tr("Chakma script layout.", "চাকমা হরফের লেআউট।")
    "german" -> tr("German QWERTZ layout with umlauts.", "উমলাউটসহ জার্মান QWERTZ লেআউট।")
    "spanish" -> tr("Spanish layout with ñ and accents.", "ñ ও অ্যাকসেন্টসহ স্প্যানিশ লেআউট।")
    "portuguese" -> tr("Portuguese layout with accents.", "অ্যাকসেন্টসহ পর্তুগিজ লেআউট।")
    "chinese" -> tr("Pinyin input for Chinese characters.", "চীনা অক্ষরের জন্য পিনইন ইনপুট।")
    "japanese" -> tr("Romaji input for Japanese kana.", "জাপানি কানার জন্য রোমাজি ইনপুট।")
    "sanskrit" -> tr("Devanagari layout for Sanskrit.", "সংস্কৃতের জন্য দেবনাগরী লেআউট।")
    else -> tr("Layouts for this language.", "এই ভাষার লেআউট।")
}

private fun fontPackDescription(id: String): String = when (id) {
    "font-system" -> tr("Your phone's own font.", "আপনার ফোনের নিজের ফন্ট।")
    "font-bangla" -> tr("A clear Bangla font for keys and suggestions.", "কি ও সাজেশনের জন্য পরিষ্কার বাংলা ফন্ট।")
    "font-devanagari" -> tr("For Hindi, Nepali and Sanskrit text.", "হিন্দি, নেপালি ও সংস্কৃত লেখার জন্য।")
    "font-arabic" -> tr("For Arabic and Urdu text.", "আরবি ও উর্দু লেখার জন্য।")
    "font-emoji" -> tr("Colour emoji in the panel and suggestions.", "প্যানেল ও সাজেশনে রঙিন ইমোজি।")
    else -> tr("A font for keys and suggestions.", "কি ও সাজেশনের ফন্ট।")
}

private fun fontPackSample(id: String): String = when (id) {
    "font-devanagari" -> "Aa अआकख १२३"
    "font-arabic" -> "Aa ابتث ١٢٣"
    "font-emoji" -> "😀 😍 🎉 👍"
    else -> "Aa অআকখ ১২৩"
}

/** Preview in a font that matches the pack, not the default. */
private fun fontPackFamily(family: String): FontFamily = when {
    family.contains("serif") && !family.contains("sans") -> FontFamily.Serif
    family.contains("mono") -> FontFamily.Monospace
    family.contains("sans") && !family.contains("bengali") && !family.contains("devanagari") &&
        !family.contains("arabic") && !family.contains("emoji") -> FontFamily.SansSerif
    else -> NokshiBody
}
