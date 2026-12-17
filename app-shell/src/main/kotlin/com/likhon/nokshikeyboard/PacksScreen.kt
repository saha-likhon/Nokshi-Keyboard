package com.likhon.nokshikeyboard

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.likhon.nokshikeyboard.ui.R as UiR
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Packs, grouped the way the rest of the app is grouped: one [SettingsGroup] panel per kind
 * (downloadable language word lists, built-in language layouts, fonts, emoji, suggestion
 * words, and the emoji/suggestion settings), rows with an icon tile, a plain-words summary,
 * a sample of what is inside, and a status tag when a pack is installed or active.
 * Bangla is built in and works offline; only the extra language word lists download, and
 * removing one asks first. Category chips and search narrow the same groups.
 */
private enum class PackCategory { ALL, LANGUAGE, FONT, EMOJI }

@Composable
fun PacksScreen(vm: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nokshi_packs", Context.MODE_PRIVATE) }
    var emojiSize by remember { mutableStateOf(prefs.getString("emoji_size", "medium") ?: "medium") }
    var fontPack by remember { mutableStateOf(prefs.getString("font_pack", "font-system") ?: "font-system") }
    var smart by remember { mutableStateOf(prefs.getBoolean("smart_suggestions", true)) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PackCategory.ALL) }
    var installed by remember {
        mutableStateOf(DownloadablePacks.ALL.filter { PackInstaller.isInstalled(context, it.id) }.map { it.id }.toSet())
    }
    var busy by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }
    var removing by remember { mutableStateOf<DownloadablePacks.Manifest?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { PackInstaller.loadInstalled(context) } }
    fun matches(text: String) = query.isBlank() || text.contains(query, ignoreCase = true)
    fun inCategory(c: PackCategory) = category == PackCategory.ALL || category == c

    val downloadable = DownloadablePacks.ALL.filter {
        matches(it.id + " " + downloadablePackName(it.id) + " " + downloadablePackDescription(it.id))
    }
    val languages = LanguagePacks.ALL.filter {
        matches(it.id + " " + it.title + " " + it.titleBn + " " + languagePackDescription(it.id) +
            " " + it.layouts.joinToString(" ") { l -> layoutClearName(l) })
    }
    val fonts = FontPacks.ALL.filter { matches(it.id + " " + it.title + " " + fontPackDescription(it.id)) }
    val emoji = EmojiPacks.ALL.filter { matches(it.id + " " + it.title + " " + it.titleBn + " " + it.items.joinToString(" ")) }
    val suggestions = SuggestionPacks.ALL.filter {
        matches(it.id + " " + it.title + " " + it.titleBn + " " + it.items.joinToString(" "))
    }
    val showSettings = inCategory(PackCategory.EMOJI) &&
        matches("emoji size smart suggestions ইমোজির আকার স্মার্ট সাজেশন")
    val nothingShown = !showSettings &&
        (!inCategory(PackCategory.LANGUAGE) || (downloadable.isEmpty() && languages.isEmpty())) &&
        (!inCategory(PackCategory.FONT) || fonts.isEmpty()) &&
        (!inCategory(PackCategory.EMOJI) || (emoji.isEmpty() && suggestions.isEmpty()))

    SettingsScaffold(tr("Packs", "প্যাক"), onBack) {
        SettingsNote(
            tr(
                "Bangla is built in and works offline. Download only the extra languages you need; " +
                    "everything works offline afterwards too.",
                "বাংলা অ্যাপেই আছে, ইন্টারনেট ছাড়াই চলবে। বাড়তি ভাষার মধ্যে যেটা দরকার শুধু সেটাই নামান; " +
                    "নামানোর পর সেটাও অফলাইনে চলবে।",
            ),
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(tr("Search packs", "প্যাক খুঁজুন")) },
            leadingIcon = { MsIcon(UiR.drawable.ms_search, null) },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NokshiChip(tr("All", "সব"), category == PackCategory.ALL, { category = PackCategory.ALL })
            NokshiChip(tr("Languages", "ভাষা"), category == PackCategory.LANGUAGE, { category = PackCategory.LANGUAGE })
            NokshiChip(tr("Fonts", "ফন্ট"), category == PackCategory.FONT, { category = PackCategory.FONT })
            NokshiChip(
                tr("Emoji & suggestions", "ইমোজি ও সাজেশন"),
                category == PackCategory.EMOJI,
                { category = PackCategory.EMOJI },
            )
        }
        if (status.isNotEmpty()) {
            Text(
                status,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
        if (nothingShown) {
            SettingsNote(
                tr("Nothing matches. Try another word.", "কিছু মেলেনি। অন্য শব্দ লিখে দেখুন।"),
                Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
            )
        }

        if (inCategory(PackCategory.LANGUAGE) && downloadable.isNotEmpty()) {
            SettingsGroup(tr("Downloadable language packs", "ডাউনলোডযোগ্য ভাষা প্যাক")) {
                downloadable.forEach { pack ->
                    val isInstalled = pack.id in installed
                    PackRow(
                        icon = UiR.drawable.ms_language,
                        title = downloadablePackName(pack.id),
                        summary = downloadablePackDescription(pack.id) + "\n" +
                            tr(
                                "Version ${num(pack.version)} · SHA-256 verified",
                                "সংস্করণ ${num(pack.version)} · SHA-256 যাচাই করা",
                            ),
                        tag = if (isInstalled) tr("Installed", "বসানো আছে") else null,
                    ) {
                        when {
                            busy == pack.id -> BusyRow(
                                if (isInstalled) tr("Removing…", "সরানো হচ্ছে…")
                                else tr("Downloading…", "ডাউনলোড হচ্ছে…"),
                            )
                            isInstalled -> QuietButton(
                                tr("Remove", "সরান"),
                                { removing = pack },
                                enabled = busy == null,
                            )
                            else -> SecondaryButton(
                                tr("Download", "ডাউনলোড"),
                                {
                                    busy = pack.id
                                    status = tr(
                                        "Downloading ${downloadablePackName(pack.id)}…",
                                        "${downloadablePackName(pack.id)} ডাউনলোড হচ্ছে…",
                                    )
                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            val count = PackInstaller.install(context, pack)
                                            withContext(Dispatchers.Main) {
                                                installed = installed + pack.id; busy = null
                                                status = tr(
                                                    "${downloadablePackName(pack.id)} installed: ${num(count)} words",
                                                    "${downloadablePackName(pack.id)} বসানো হয়েছে: ${num(count)} শব্দ",
                                                )
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                busy = null
                                                status = tr(
                                                    "Download failed — check your internet and try again.",
                                                    "ডাউনলোড ব্যর্থ হয়েছে — ইন্টারনেট দেখে আবার চেষ্টা করুন।",
                                                )
                                            }
                                        }
                                    }
                                },
                                enabled = busy == null,
                            )
                        }
                    }
                }
            }
            SettingsNote(
                tr(
                    "Word lists for suggestions and autocorrect, checked with SHA-256 before they are installed.",
                    "সাজেশন ও অটোকারেক্টের শব্দতালিকা; বসানোর আগে SHA-256 দিয়ে যাচাই করা হয়।",
                ),
            )
        }

        if (inCategory(PackCategory.LANGUAGE) && languages.isNotEmpty()) {
            SettingsGroup(tr("Languages & layouts", "ভাষা ও লেআউট")) {
                languages.forEach { pack ->
                    PackRow(
                        icon = UiR.drawable.ms_keyboard,
                        title = "${pack.title} · ${pack.titleBn}",
                        summary = languagePackDescription(pack.id) + "\n" +
                            tr("Layouts: ", "লেআউট: ") + pack.layouts.joinToString(" · ") { layoutClearName(it) },
                        tag = tr("Built in", "বিল্ট-ইন"),
                    )
                }
            }
            SettingsNote(
                tr(
                    "Already in the app, nothing to download. Turn layouts on or off in Languages & layouts.",
                    "অ্যাপেই আছে, ডাউনলোড লাগবে না। লেআউট চালু বা বন্ধ করতে ‘ভাষা ও লেআউট’ পেজে যান।",
                ),
            )
        }

        if (inCategory(PackCategory.FONT) && fonts.isNotEmpty()) {
            SettingsGroup(tr("Font packs", "ফন্ট প্যাক"), tone = GroupTone.TERTIARY) {
                fonts.forEach { pack ->
                    val active = fontPack == pack.id
                    PackRow(
                        icon = UiR.drawable.ms_text_fields,
                        title = pack.title,
                        summary = fontPackDescription(pack.id),
                        tag = if (active) tr("Active", "চালু আছে") else null,
                        sample = fontPackSample(pack.id),
                        sampleFamily = fontPackFamily(pack.family),
                    ) {
                        when {
                            busy == pack.id -> BusyRow(tr("Downloading…", "ডাউনলোড হচ্ছে…"))
                            active -> Unit
                            pack.id == "font-system" -> SecondaryButton(
                                tr("Use system font", "সিস্টেম ফন্ট ব্যবহার করুন"),
                                {
                                    vm.clearFontPack(); fontPack = pack.id
                                    prefs.edit().putString("font_pack", pack.id).apply()
                                    status = tr("System font applied", "সিস্টেম ফন্ট চালু হয়েছে")
                                },
                                enabled = busy == null,
                            )
                            else -> SecondaryButton(
                                tr("Download & use", "ডাউনলোড করে ব্যবহার করুন"),
                                {
                                    busy = pack.id
                                    status = tr("Downloading ${pack.title}…", "${pack.title} ডাউনলোড হচ্ছে…")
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
                                },
                                enabled = busy == null,
                            )
                        }
                    }
                }
            }
            SettingsNote(
                tr(
                    "The font the keys and suggestions are drawn in. Each sample is set in that font.",
                    "কি আর সাজেশন যে ফন্টে দেখাবে। প্রতিটি প্যাকের নমুনা ওই ফন্টেই লেখা।",
                ),
            )
        }

        if (showSettings) {
            SettingsGroup(tr("Emoji & suggestion settings", "ইমোজি ও সাজেশন সেটিংস")) {
                SettingsChoice(
                    tr("Emoji size", "ইমোজির আকার"),
                    tr("How big emoji look in the emoji panel.", "ইমোজি প্যানেলে ইমোজি কত বড় দেখাবে।"),
                    EmojiSize.entries.map { it.id to emojiSizeLabel(it.name) },
                    emojiSize,
                    { size ->
                        emojiSize = size
                        prefs.edit().putString("emoji_size", size).apply()
                    },
                    UiR.drawable.ms_mood,
                )
                Row(
                    Modifier.fillMaxWidth().padding(start = 64.dp, end = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("😀 😍 🎉", fontSize = (20 * emojiSizeScale(emojiSize)).sp)
                }
                SettingsSwitch(
                    tr("Smart suggestions", "স্মার্ট সাজেশন"),
                    tr(
                        "Learn from what you type and make suggestions better.",
                        "আপনার লেখা থেকে শিখে সাজেশন ভালো করবে।",
                    ),
                    smart,
                    { smart = it; prefs.edit().putBoolean("smart_suggestions", it).apply() },
                    UiR.drawable.ms_auto_awesome,
                )
            }
        }

        if (inCategory(PackCategory.EMOJI) && emoji.isNotEmpty()) {
            SettingsGroup(tr("Built-in emoji packs", "বিল্ট-ইন ইমোজি প্যাক")) {
                emoji.forEach { pack ->
                    PackRow(
                        icon = UiR.drawable.ms_mood,
                        title = "${pack.title} · ${pack.titleBn}",
                        summary = tr(
                            "${num(pack.items.size)} emoji, already in the app.",
                            "${num(pack.items.size)}টি ইমোজি, অ্যাপেই আছে।",
                        ),
                        tag = tr("Built in", "বিল্ট-ইন"),
                        sample = pack.items.joinToString(" "),
                    )
                }
            }
        }

        if (inCategory(PackCategory.EMOJI) && suggestions.isNotEmpty()) {
            SettingsGroup(tr("Built-in suggestion packs", "বিল্ট-ইন সাজেশন প্যাক")) {
                suggestions.forEach { pack ->
                    PackRow(
                        icon = UiR.drawable.ms_spellcheck,
                        title = "${pack.title} · ${pack.titleBn}",
                        summary = tr(
                            "Ready-made suggestion words, already in the app.",
                            "তৈরি সাজেশন শব্দ, অ্যাপেই আছে।",
                        ),
                        tag = tr("Built in", "বিল্ট-ইন"),
                        sample = pack.items.joinToString(" · "),
                    )
                }
            }
        }
        Spacer(Modifier.height(NokshiSpace.s))
    }

    removing?.let { pack ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(tr("Remove this pack?", "এই প্যাক সরাবেন?")) },
            text = {
                Text(
                    tr(
                        "${downloadablePackName(pack.id)} will be removed from this phone. " +
                            "You can download it again any time; your own words and snippets stay.",
                        "${downloadablePackName(pack.id)} এই ফোন থেকে সরিয়ে ফেলা হবে। " +
                            "পরে আবার নামাতে পারবেন; আপনার নিজের শব্দ ও স্নিপেট থেকে যাবে।",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = busy == null,
                    onClick = {
                        removing = null
                        busy = pack.id
                        scope.launch(Dispatchers.IO) {
                            val removed = runCatching { PackInstaller.remove(context, pack.id) }.isSuccess
                            withContext(Dispatchers.Main) {
                                if (removed) installed = installed - pack.id
                                busy = null
                                status = if (removed) tr(
                                    "${downloadablePackName(pack.id)} removed",
                                    "${downloadablePackName(pack.id)} সরানো হয়েছে",
                                ) else tr(
                                    "Could not remove the pack — try again.",
                                    "প্যাক সরানো যায়নি — আবার চেষ্টা করুন।",
                                )
                            }
                        }
                    },
                ) { Text(tr("Remove", "সরান")) }
            },
            dismissButton = {
                TextButton(onClick = { removing = null }) { Text(tr("Cancel", "বাতিল")) }
            },
        )
    }
}

/**
 * One pack in a group panel: icon tile, name with its status tag, a plain-words summary,
 * an optional sample of what is inside, and its one action (download / remove) underneath.
 */
@Composable
private fun PackRow(
    @DrawableRes icon: Int,
    title: String,
    summary: String,
    tag: String? = null,
    sample: String? = null,
    sampleFamily: FontFamily = NokshiBody,
    action: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (tag != null) {
                    Spacer(Modifier.width(8.dp))
                    ShortcutTag(tag)
                }
            }
            Text(
                summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (sample != null) {
                Text(sample, fontSize = 20.sp, fontFamily = sampleFamily)
            }
            action()
        }
    }
}

/** A pack action while it is running: spinner and words, in place of the button. */
@Composable
private fun BusyRow(text: String) {
    Row(
        Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp)
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

private fun emojiSizeLabel(name: String): String = when (name) {
    "SMALL" -> tr("Small", "ছোট")
    "MEDIUM" -> tr("Medium", "মাঝারি")
    "LARGE" -> tr("Large", "বড়")
    "XLARGE" -> tr("Extra large", "অতি বড়")
    else -> name
}

private fun emojiSizeScale(size: String): Float = EmojiSize.byId(size).scale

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
    "lang-nepali" -> tr("Nepali word list", "নেপালি শব্দতালিকা")
    "lang-chakma" -> tr("Chakma word list", "চাকমা শব্দতালিকা")
    "lang-sylheti" -> tr("Sylheti word list", "সিলেটি শব্দতালিকা")
    "lang-german" -> tr("German word list", "জার্মান শব্দতালিকা")
    "lang-spanish" -> tr("Spanish word list", "স্প্যানিশ শব্দতালিকা")
    "lang-portuguese" -> tr("Portuguese word list", "পর্তুগিজ শব্দতালিকা")
    "lang-chinese" -> tr("Chinese word list", "চীনা শব্দতালিকা")
    "lang-japanese" -> tr("Japanese word list", "জাপানি শব্দতালিকা")
    else -> id.removePrefix("lang-").replace('-', ' ').replaceFirstChar { it.uppercase() } +
        tr(" word list", " শব্দতালিকা")
}

private fun downloadablePackDescription(id: String): String = when (id) {
    "lang-bangla" -> tr("Bangla suggestions and autocorrect while you type.", "লেখার সময় বাংলা সাজেশন ও অটোকারেক্ট।")
    "lang-english" -> tr("English suggestions and autocorrect while you type.", "লেখার সময় ইংরেজি সাজেশন ও অটোকারেক্ট।")
    "lang-arabic" -> tr("Arabic suggestions and autocorrect while you type.", "লেখার সময় আরবি সাজেশন ও অটোকারেক্ট।")
    "lang-hindi" -> tr("Hindi suggestions and autocorrect while you type.", "লেখার সময় হিন্দি সাজেশন ও অটোকারেক্ট।")
    "lang-nepali" -> tr("Nepali suggestions and autocorrect while you type.", "লেখার সময় নেপালি সাজেশন ও অটোকারেক্ট।")
    "lang-chakma" -> tr("Chakma suggestions and autocorrect while you type.", "লেখার সময় চাকমা সাজেশন ও অটোকারেক্ট।")
    "lang-sylheti" -> tr("Sylheti suggestions and autocorrect while you type.", "লেখার সময় সিলেটি সাজেশন ও অটোকারেক্ট।")
    "lang-german" -> tr("German suggestions and autocorrect while you type.", "লেখার সময় জার্মান সাজেশন ও অটোকারেক্ট।")
    "lang-spanish" -> tr("Spanish suggestions and autocorrect while you type.", "লেখার সময় স্প্যানিশ সাজেশন ও অটোকারেক্ট।")
    "lang-portuguese" -> tr("Portuguese suggestions and autocorrect while you type.", "লেখার সময় পর্তুগিজ সাজেশন ও অটোকারেক্ট।")
    "lang-chinese" -> tr("Chinese suggestions while you type pinyin.", "পিনইন লেখার সময় চীনা সাজেশন।")
    "lang-japanese" -> tr("Japanese suggestions while you type romaji.", "রোমাজি লেখার সময় জাপানি সাজেশন।")
    else -> tr("Suggestions and autocorrect while you type.", "লেখার সময় সাজেশন ও অটোকারেক্ট।")
}

private fun languagePackDescription(id: String): String = when (id.removePrefix("lang-")) {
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
    "font-noto-bangla", "font-bangla" -> tr("A clear Bangla font for keys and suggestions.", "কি ও সাজেশনের জন্য পরিষ্কার বাংলা ফন্ট।")
    "font-hind-siliguri" -> tr("Hind Siliguri for Bangla and English keys and suggestions.", "বাংলা ও ইংরেজি কি ও সাজেশনের জন্য হিন্দ শিলিগুড়ি।")
    "font-noto-devanagari", "font-devanagari" -> tr("For Hindi, Nepali and Sanskrit text.", "হিন্দি, নেপালি ও সংস্কৃত লেখার জন্য।")
    "font-noto-arabic", "font-arabic" -> tr("For Arabic and Urdu text.", "আরবি ও উর্দু লেখার জন্য।")
    "font-emoji" -> tr("Colour emoji in the panel and suggestions.", "প্যানেল ও সাজেশনে রঙিন ইমোজি।")
    else -> tr("A font for keys and suggestions.", "কি ও সাজেশনের ফন্ট।")
}

private fun fontPackSample(id: String): String = when (id) {
    "font-noto-devanagari", "font-devanagari" -> "Aa अआकख १२३"
    "font-noto-arabic", "font-arabic" -> "Aa ابتث ١٢٣"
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
