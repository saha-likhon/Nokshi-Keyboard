package com.likhon.nokshikeyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.settings.orderedEnabledLayouts
import com.likhon.nokshikeyboard.core.settings.GlobeAction
import com.likhon.nokshikeyboard.core.model.ToolbarItem
import com.likhon.nokshikeyboard.core.settings.DEFAULT_LONG_PRESS_MS
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.core.settings.LONG_PRESS_RANGE
import com.likhon.nokshikeyboard.data.ClipRetention
import com.likhon.nokshikeyboard.ui.R as UiR
import kotlin.math.roundToInt

/*
 * Settings pages, Kagoj edition. Logic, state and signatures are exactly as before; only the UI
 * layer changed. Shared helpers (SettingsScaffold, SettingsGroup, SettingsItem, SettingsSwitch,
 * SettingsChoice, SettingsNote, IconBadge, NokshiSwitch, MsIcon, tr, num) come from SettingsUi.kt
 * and are called with the same arguments as before.
 */

/** A square plate with a short label, for layouts ("En", "অ", "জা"): hairline edge, green letters. */
@Composable
fun TextBadge(text: String) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(cs.surfaceContainerHigh)
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = cs.primary, fontWeight = FontWeight.SemiBold)
    }
}

private fun layoutHint(id: LayoutId): String = when (id) {
    LayoutId.ENGLISH -> tr("QWERTY · hold a letter for é, ñ", "QWERTY · অক্ষর চেপে ধরলে é, ñ")
    LayoutId.AVRO -> tr("Type how it sounds: ami → আমি · reph: rr", "উচ্চারণ মতো লিখুন: ami → আমি · রেফ: rr")
    LayoutId.NATIONAL -> tr("Same as Ridmik · hold a key for its corner letter", "রিদমিকের মতো · কোণের অক্ষর পেতে কী চেপে ধরুন")
    LayoutId.PROBHAT -> tr("As on a computer · corners show the Shift letter", "কম্পিউটারের মতো · কোণে শিফটের অক্ষর")
    LayoutId.GBOARD -> tr("বাংলা (বাংলাদেশ) · hold a consonant for its vowel forms", "বাংলা (বাংলাদেশ) · ব্যঞ্জন চেপে ধরলে তার কার-চিহ্ন আসে")
    LayoutId.BORNOKROMIK -> tr("Alphabetical Bangla order", "বর্ণক্রমিক বাংলা ক্রম"); LayoutId.NATIONAL_2018 -> tr("Jatiya 2018 standard", "জাতীয় ২০১৮ মান"); LayoutId.ARABIC_HARAKAT -> tr("Arabic letters, harakat on Shift", "আরবি অক্ষর, শিফটে হরকত"); LayoutId.HINDI -> tr("Devanagari for Hindi", "হিন্দির জন্য দেবনাগরী"); LayoutId.URDU -> tr("Urdu letters", "উর্দু অক্ষর"); LayoutId.NEPALI -> tr("Nepali Devanagari · pack dictionary", "नेपाली"); LayoutId.CHAKMA -> tr("Chakma · pack dictionary", "𑄌𑄋𑄟"); LayoutId.SYLHETI -> tr("Sylheti Nagri · pack dictionary", "ꠍꠤꠟꠐꠤ"); LayoutId.GERMAN -> tr("German QWERTZ · pack dictionary", "জার্মান QWERTZ · প্যাক অভিধান"); LayoutId.SPANISH -> tr("Spanish · pack dictionary", "স্প্যানিশ · প্যাক অভিধান"); LayoutId.PORTUGUESE -> tr("Portuguese · pack dictionary", "পর্তুগিজ · প্যাক অভিধান"); LayoutId.CHINESE -> tr("Chinese Pinyin · pack dictionary", "中文"); LayoutId.JAPANESE -> tr("Japanese kana · pack dictionary", "日本語"); LayoutId.SANSKRIT -> tr("Devanagari for Sanskrit · vowels on Shift", "সংস্কৃতের জন্য দেবনাগরী · শিফটে স্বরবর্ণ")
}

/**
 * Which layouts are on, which one to start with, and how to switch.
 * Kagoj layout: a "your layouts" strip at the top (the plates, in the order you will cycle
 * them), then one ruled list where each row is a plate, a name, a hint and a switch.
 */
@Composable
fun LanguagesScreen(vm: MainViewModel, settings: KeyboardSettings, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    SettingsScaffold(tr("Languages & layouts", "ভাষা ও লেআউট"), onBack) {
        val active = LayoutId.entries.filter { it in settings.enabledLayouts }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = cs.surfaceContainer,
            border = BorderStroke(1.dp, cs.outlineVariant),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    tr("${active.size} on", "${num(active.size)}টি চালু"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.primary,
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    active.forEach { TextBadge(layoutBadge(it)) }
                }
            }
        }

        SettingsGroup(tr("Layouts", "লেআউট")) {
            val all = LayoutId.entries
            all.forEachIndexed { index, id ->
                val on = id in settings.enabledLayouts
                val isLast = on && settings.enabledLayouts.size == 1
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .toggleable(value = on, enabled = !isLast, role = Role.Switch) { vm.setLayoutEnabled(id, it) }
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextBadge(layoutBadge(id))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(id.uiName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal))
                        Text(layoutHint(id), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    }
                    NokshiSwitch(checked = on, enabled = !isLast)
                }
                if (index < all.lastIndex) KgRule(Modifier.padding(start = 54.dp))
            }
        }
        SettingsNote(
            tr(
                "At least one layout stays on. Tap 🌐 to switch layout; hold it for the list and other keyboards.",
                "অন্তত একটি লেআউট চালু থাকবে। লেআউট বদলাতে 🌐 চাপুন; তালিকা ও অন্য কীবোর্ড পেতে চেপে ধরুন।",
            ),
        )

        SettingsGroup(tr("Starting layout & language switching", "শুরুর লেআউট ও ভাষা বদল")) {
            SettingsSwitch(
                tr("Remember last layout", "শেষ লেআউট মনে রাখুন"),
                tr("Start with the layout you used last", "শেষবার যে লেআউটে ছিলেন, সেটিতেই শুরু"),
                settings.rememberLastLayout,
                vm::setRememberLastLayout,
                UiR.drawable.ms_history,
            )
            SettingsChoice(
                if (settings.rememberLastLayout) tr("Default layout", "ডিফল্ট লেআউট") else tr("Always start with", "সবসময় এই লেআউটে শুরু"),
                null,
                settings.enabledLayouts.map { it to it.uiName },
                settings.defaultLayout,
                vm::setDefaultLayout,
                UiR.drawable.ms_keyboard,
            )
            SettingsChoice(tr("Globe key", "গ্লোব কী"), tr("Tap action for the globe key", "গ্লোব কী চাপলে যা হবে"), GlobeAction.entries.map { it to if (it == GlobeAction.SYSTEM_SWITCHER) tr("System keyboard switcher", "সিস্টেম কীবোর্ড সুইচার") else tr("Cycle languages", "ভাষা বদলান") }, settings.globeAction, vm::setGlobeAction, UiR.drawable.ms_keyboard)
            SettingsSwitch(tr("Cursor pad (Ridmik style)", "কার্সর প্যাড (রিদমিক ধাঁচের)"), tr("Show a cursor pad above the keyboard", "কীবোর্ডের ওপরে কার্সর প্যাড দেখান"), settings.cursorPad, vm::setCursorPad, UiR.drawable.ms_keyboard)
            SettingsSwitch(tr("Bottom globe button", "নিচের গ্লোব বোতাম"), tr("Show a globe button in the bottom row", "নিচের সারিতে গ্লোব বোতাম দেখান"), settings.bottomGlobe, vm::setBottomGlobe, UiR.drawable.ms_keyboard); SettingsSwitch(tr("Swap globe and emoji keys", "গ্লোব ও ইমোজি বোতামের জায়গা বদলান"), tr("Globe on the left, emoji by the space bar; shows the globe", "গ্লোব বাঁয়ে, ইমোজি স্পেসের পাশে; গ্লোব দেখাবে"), settings.globeEmojiSwap, vm::setGlobeEmojiSwap, UiR.drawable.ms_keyboard); SettingsGroup(tr("Language order", "ভাষার ক্রম")) {
                SettingsNote(tr("Language order", "ভাষার ক্রম")); val ordered = settings.orderedEnabledLayouts()
                ordered.forEachIndexed { index, layout ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(layout.displayName, Modifier.weight(1f))
                        TextButton(onClick = { if (index > 0) { val m = ordered.toMutableList(); val t = m[index - 1]; m[index - 1] = m[index]; m[index] = t; vm.setLanguageOrder(m + LayoutId.entries.filter { it !in m }) } }, enabled = index > 0) { Text(tr("Up", "উপরে")) }
                        TextButton(onClick = { if (index < ordered.lastIndex) { val m = ordered.toMutableList(); val t = m[index + 1]; m[index + 1] = m[index]; m[index] = t; vm.setLanguageOrder(m + LayoutId.entries.filter { it !in m }) } }, enabled = index < ordered.lastIndex) { Text(tr("Down", "নিচে")) }
                    }
                }
            }
        }

        SettingsGroup(tr("Offline translation", "অফলাইন অনুবাদ"), tone = GroupTone.TERTIARY) {
            OfflineTranslationSetting()
        }
        SettingsNote(
            tr(
                "Tap Translate in the top bar, type, and insert the translation. It runs on your phone; only the pack is downloaded from Google.",
                "ওপরের বারে অনুবাদ চাপুন, লিখুন, তারপর অনুবাদটি বসান। অনুবাদ ফোনেই হয়; শুধু প্যাকটি Google থেকে ডাউনলোড হয়।",
            ),
        )
    }
}

/**
 * The offline Bangla pack. Kagoj layout: the pack's name and state on top, then one full-width
 * action underneath that changes with the state (download · progress bar · delete).
 */
@Composable
private fun OfflineTranslationSetting() {
    val translator = remember { com.likhon.nokshikeyboard.ui.OfflineTranslator() }
    DisposableEffect(translator) {
        translator.refresh()
        onDispose { translator.close() }
    }
    val status by translator.status.collectAsState()
    val size = com.likhon.nokshikeyboard.ui.OfflineTranslator.PACK_SIZE_MB
    val cs = MaterialTheme.colorScheme
    val failed = status == com.likhon.nokshikeyboard.ui.TranslateStatus.FAILED
    val summary = when (status) {
        com.likhon.nokshikeyboard.ui.TranslateStatus.CHECKING -> tr("Checking…", "দেখা হচ্ছে…")
        com.likhon.nokshikeyboard.ui.TranslateStatus.NOT_DOWNLOADED -> tr("Download once (about $size MB), then it works offline", "একবার ডাউনলোড করুন (প্রায় ${num(size)} MB), তারপর ইন্টারনেট ছাড়াই চলবে")
        com.likhon.nokshikeyboard.ui.TranslateStatus.DOWNLOADING -> tr("Downloading…", "ডাউনলোড হচ্ছে…")
        com.likhon.nokshikeyboard.ui.TranslateStatus.READY -> tr("Ready · works offline", "তৈরি · ইন্টারনেট ছাড়াই চলে")
        com.likhon.nokshikeyboard.ui.TranslateStatus.FAILED -> tr("Download failed. Check the internet and try again.", "ডাউনলোড হয়নি। ইন্টারনেট দেখে আবার চেষ্টা করুন।")
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(UiR.drawable.ms_translate)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tr("English ⇄ Bangla pack", "ইংরেজি ⇄ বাংলা প্যাক"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal))
                Text(
                    summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (failed) cs.error else cs.onSurfaceVariant,
                )
            }
        }
        when (status) {
            com.likhon.nokshikeyboard.ui.TranslateStatus.CHECKING -> Unit
            com.likhon.nokshikeyboard.ui.TranslateStatus.DOWNLOADING -> LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = cs.primary,
                trackColor = cs.outlineVariant,
            )
            com.likhon.nokshikeyboard.ui.TranslateStatus.READY -> OutlinedButton(
                onClick = { translator.delete() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, cs.outlineVariant),
            ) { Text(tr("Delete", "মুছুন")) }
            else -> Button(
                onClick = { translator.download() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(8.dp),
            ) { Text(tr("Download", "ডাউনলোড")) }
        }
    }
}

/**
 * Capitals, full stops and gestures. Kagoj layout: VEXON opens the page with the one tip that
 * belongs here (hold a key for hidden letters), then the same four groups.
 */
@Composable
fun TypingScreen(vm: MainViewModel, settings: KeyboardSettings, onBack: () -> Unit) {
    SettingsScaffold(tr("Typing & gestures", "টাইপিং ও জেসচার"), onBack) {
        KgVexonSays(
            tr(
                "Hold a key a little longer to find hidden letters like ঋ and ৎ.",
                "ঋ বা ৎ-এর মতো লুকানো অক্ষর পেতে কী-তে একটু বেশি সময় চেপে ধরুন।",
            ),
        )
        SettingsGroup(tr("Typing", "টাইপিং")) {
            SettingsSwitch(tr("Automatic capitals", "নিজে থেকে বড় হাতের অক্ষর"), tr("Capital letter at the start of each English sentence", "ইংরেজি বাক্যের শুরুতে বড় হাতের অক্ষর"), settings.autoCapitalize, vm::setAutoCapitalize, UiR.drawable.ms_text_fields)
            SettingsSwitch(tr("Double-space full stop", "দুই স্পেসে দাঁড়ি"), tr("Two spaces type “. ” in English and “। ” in Bangla", "দুবার স্পেস দিলে বাংলায় “। ”, ইংরেজিতে “. ”"), settings.doubleSpacePeriod, vm::setDoubleSpacePeriod, UiR.drawable.ms_space_bar)
            SettingsSwitch(
                tr("Fix vowel signs", "কার নিজে থেকে ঠিক হবে"),
                tr(
                    "জাতীয়, প্রভাত and বাংলা (বাংলাদেশ): ি alone becomes ই, ে + া becomes ো. Off: exactly as typed, like Ridmik.",
                    "জাতীয়, প্রভাত ও বাংলা (বাংলাদেশ): একা ি হয় ই, ে + া হয় ো। বন্ধ থাকলে রিদমিকের মতো যা চাপবেন তা-ই বসবে।",
                ),
                settings.banglaAutoVowels, vm::setBanglaAutoVowels, UiR.drawable.ms_auto_awesome,
            )
        }
        SettingsGroup(tr("Prayer notifications", "নামাজের নোটিফিকেশন")) {
            SettingsSwitch(
                tr("Prayer-time notifications", "নামাজের সময় নোটিফিকেশন"),
                tr("Off by default. Fajr, Dhuhr, Asr, Maghrib and Isha, calculated on this phone.",
                    "ডিফল্টে বন্ধ। ফজর, যোহর, আসর, মাগরিব ও এশা — সময় এই ফোনেই হিসাব হয়।"),
                settings.prayerNotifications, vm::setPrayerNotifications, UiR.drawable.ms_auto_awesome,
            )
            if (settings.prayerNotifications) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrayerTimes.CITIES.forEach { (city, lat, lon) ->
                        val selected = settings.prayerCity == city
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.clickable { vm.setPrayerCity(city, lat, lon) },
                        ) {
                            Text(city, Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                val next = remember(settings.prayerLat, settings.prayerLon) {
                    PrayerTimes.next(java.time.LocalDateTime.now(), settings.prayerLat, settings.prayerLon)
                }
                SettingsNote(
                    tr("Next: ${next.nameEn} ${next.time.toLocalTime()}", "পরের নামাজ: ${next.nameBn} ${num(next.time.hour)}:${num(next.time.minute)}"),
                    Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }
        SettingsGroup(tr("Hold for more characters", "চেপে ধরলে আরও অক্ষর")) {
            LongPressSetting(settings.longPressMs, vm::setLongPressMs)
        }
        SettingsGroup(tr("Gestures", "জেসচার")) {
            SettingsSwitch(
                tr("Swipe gestures", "সোয়াইপ জেসচার"),
                tr(
                    "Slide on the space bar to move the cursor; slide left from backspace to delete words.",
                    "স্পেস বারে সোয়াইপ করে কার্সর সরান; ব্যাকস্পেস থেকে বাঁয়ে সোয়াইপ করে শব্দ মুছুন।",
                ),
                settings.cursorSwipe,
                vm::setCursorSwipe,
                UiR.drawable.ms_swipe,
            )
            SettingsSwitch(
                tr("Trackpad: change lines", "ট্র্যাকপ্যাডে লাইন বদল"),
                tr(
                    "Hold the space bar to move the cursor; up and down change lines too.",
                    "স্পেস বার চেপে ধরে কার্সর সরান; ওপর-নিচে সরালে লাইনও বদলাবে।",
                ),
                settings.trackpadVertical,
                vm::setTrackpadVertical,
                UiR.drawable.ms_drag_pan,
            )
            SettingsSwitch(
                tr("Hold Enter for emoji", "এন্টার চেপে ধরলে ইমোজি"),
                if (settings.enterHoldSelect) {
                    tr("Hold Enter and let go without sliding to open emoji.", "এন্টার চেপে ধরে না সরিয়ে ছেড়ে দিলে ইমোজি খুলবে।")
                } else {
                    tr("Hold Enter to open emoji. A tap works as usual.", "ইমোজি খুলতে এন্টার চেপে ধরুন। সাধারণ চাপ আগের মতোই কাজ করবে।")
                },
                settings.enterHoldEmoji,
                vm::setEnterHoldEmoji,
                UiR.drawable.ms_mood,
            )
            SettingsSwitch(
                tr("Hold Enter to select", "এন্টার চেপে ধরে সিলেক্ট"),
                tr(
                    "Hold Enter and slide to select text. Not in password fields.",
                    "এন্টার চেপে ধরে সরিয়ে লেখা সিলেক্ট করুন। পাসওয়ার্ডের ঘরে নয়।",
                ),
                settings.enterHoldSelect,
                vm::setEnterHoldSelect,
                UiR.drawable.ms_keyboard_return,
            )
        }
        SettingsGroup(tr("Typing accuracy", "নির্ভুল টাইপিং")) {
            SettingsSwitch(
                tr("Predictive touch", "স্মার্ট টাচ"),
                tr(
                    "Guesses the next letter (lik → e) and makes it easier to hit.",
                    "পরের অক্ষর আন্দাজ করে (lik → e) সেটি চাপা সহজ করে।",
                ),
                settings.predictiveTouch,
                vm::setPredictiveTouch,
                UiR.drawable.ms_auto_awesome,
            )
            SettingsSwitch(
                tr("Learn my touch", "আমার টাচ শেখা"),
                tr(
                    "Learns where you tap each key. Never in password or private fields.",
                    "আপনি কী-এর কোথায় চাপেন তা শেখে। পাসওয়ার্ড বা প্রাইভেট ঘরে কখনো নয়।",
                ),
                settings.touchCalibration,
                vm::setTouchCalibration,
                UiR.drawable.ms_tune,
                enabled = settings.predictiveTouch,
            )
            SettingsItem(
                tr("Reset learned touch", "শেখা টাচ রিসেট"),
                tr("Forget where you tap", "শেখা চাপার জায়গা ভুলে যাবে"),
                UiR.drawable.ms_restart_alt,
                enabled = settings.predictiveTouch,
                showChevron = false,
                onClick = vm::resetTouchCalibration,
            )
        }
        // ---- Optional writing tools (v4.0.5): all off by default; each switch explains
        // in plain Bangla (and English) what it does and where it appears.
        SettingsGroup(tr("New tools (off by default)", "নতুন টুল (ডিফল্টে বন্ধ)")) {
            SettingsSwitch(
                tr("Password generator", "পাসওয়ার্ড বানানোর টুল"),
                tr(
                    "How it works: turn it on, then open the clipboard (📋) — a 🔑 button appears in its top corner. Tap it and Nokshi makes a strong password on this phone. Choose the length with − and +, tap ↻ New for another, Copy to copy it (it is never saved in clipboard history), or Insert to type it where you are writing.",
                    "কীভাবে কাজ করে: চালু করে ক্লিপবোর্ড (📋) খুলুন — ওপরের কোণায় 🔑 বোতাম আসবে। তাতে চাপ দিলে নকশী এই ফোনেই শক্ত পাসওয়ার্ড বানিয়ে দেবে। − আর + দিয়ে দৈর্ঘ্য ঠিক করুন, ↻ New চাপলে নতুন আরেকটা আসবে, Copy চাপলে কপি হবে (ক্লিপবোর্ডের ইতিহাসে কখনো সেভ হবে না), Insert চাপলে যেখানে লিখছেন সেখানে বসে যাবে।",
                ),
                settings.passwordGenerator, vm::setPasswordGenerator, UiR.drawable.ms_key,
            )
            SettingsSwitch(
                tr("Password strength checker", "পাসওয়ার্ড কতটা শক্ত, যাচাই"),
                tr(
                    "How it works: open the clipboard (📋) and tap the 🔑 button in its top corner. A password you just generated shows its strength in bars at once. To check your own password, copy it from wherever it is, then tap “Check copied password” — Nokshi only judges it on this phone; nothing is saved or sent anywhere.",
                    "কীভাবে কাজ করে: ক্লিপবোর্ড (📋) খুলে ওপরের কোণায় 🔑 বোতামে চাপ দিন। নতুন বানানো পাসওয়ার্ডের শক্তি সঙ্গে সঙ্গে দাগে (bar) দেখা যাবে। নিজের পুরোনো পাসওয়ার্ড যাচাই করতে সেটা যেখানে আছে সেখান থেকে কপি করে “Check copied password”-এ চাপ দিন — নকশী শুধু এই ফোনেই বিচার করে; কিছুই সেভ হয় না, কোথাও পাঠানোও হয় না।",
                ),
                settings.passwordStrengthChecker, vm::setPasswordStrengthChecker, UiR.drawable.ms_shield,
            )
            SettingsSwitch(
                tr("Remove extra spaces", "বাড়তি স্পেস পরিষ্কার"),
                tr(
                    "How it works: select the text (or select nothing to clean the whole field), open the editing tools (✎) and tap “␣ Spaces”. Double spaces become one, spaces at line ends and before । . , ! ? go away, and many blank lines become one.",
                    "কীভাবে কাজ করে: লেখাটা সিলেক্ট করুন (কিছু সিলেক্ট না করলে পুরো ঘরের লেখা পরিষ্কার হবে), তারপর এডিট টুল (✎) খুলে “␣ Spaces”-এ চাপ দিন। দুই-তিনটা স্পেস একটা হয়ে যাবে, লাইনের শেষের আর । . , ! ?-এর আগের বাড়তি স্পেস মুছে যাবে, অনেকগুলো ফাঁকা লাইন একটা হয়ে যাবে।",
                ),
                settings.removeExtraSpaces, vm::setRemoveExtraSpaces, UiR.drawable.ms_space_bar,
            )
            SettingsSwitch(
                tr("Number list maker", "নম্বর দিয়ে তালিকা"),
                tr(
                    "How it works: write each item on its own line, select those lines (or select nothing for the whole field), open the editing tools (✎) and tap “1. List”. Every line gets its number — 1. 2. 3. — and lines that already have a number or bullet are renumbered, not doubled.",
                    "কীভাবে কাজ করে: প্রতিটা জিনিস আলাদা লাইনে লিখুন, লাইনগুলো সিলেক্ট করুন (কিছু সিলেক্ট না করলে পুরো ঘর), তারপর এডিট টুল (✎) খুলে “1. List”-এ চাপ দিন। প্রতিটা লাইনের আগে নম্বর বসবে — 1. 2. 3. — আর আগে থেকে নম্বর বা বুলেট থাকলে তা বদলে নতুন করে সাজবে, দ্বিগুণ হবে না।",
                ),
                settings.numberListMaker, vm::setNumberListMaker, UiR.drawable.ms_123,
            )
            SettingsSwitch(
                tr("Bullet list maker", "বুলেট দিয়ে তালিকা"),
                tr(
                    "How it works: write each item on its own line, select those lines (or select nothing for the whole field), open the editing tools (✎) and tap “• List”. Every line starts with • — good for shopping lists, notes and messages.",
                    "কীভাবে কাজ করে: প্রতিটা জিনিস আলাদা লাইনে লিখুন, লাইনগুলো সিলেক্ট করুন (কিছু সিলেক্ট না করলে পুরো ঘর), তারপর এডিট টুল (✎) খুলে “• List”-এ চাপ দিন। প্রতিটা লাইনের শুরুতে • বসবে — বাজারের তালিকা, নোট বা মেসেজের জন্য কাজে লাগবে।",
                ),
                settings.bulletListMaker, vm::setBulletListMaker, UiR.drawable.ms_notes,
            )
            SettingsSwitch(
                tr("Math symbol pad", "গণিতের চিহ্নের প্যাড"),
                tr(
                    "How it works: open the editing tools (✎) and tap “∑ Math”. A pad of math symbols opens — × ÷ √ π ≤ ≥ ≠ ± ° △ ∫ and more. Tap a symbol to insert it; the pad stays open so you can tap the next one. “‹ Tools” goes back.",
                    "কীভাবে কাজ করে: এডিট টুল (✎) খুলে “∑ Math”-এ চাপ দিন। গণিতের চিহ্নের প্যাড খুলবে — × ÷ √ π ≤ ≥ ≠ ± ° △ ∫ আরও অনেক। যে চিহ্নে চাপ দেবেন সেটা লেখায় বসবে; প্যাড খোলাই থাকবে, পরেরটাতেও চাপ দিতে পারবেন। ফিরতে “‹ Tools” চাপুন।",
                ),
                settings.mathSymbolPad, vm::setMathSymbolPad, UiR.drawable.ms_code,
            )
            SettingsSwitch(
                tr("Currency symbol pad", "মুদ্রার চিহ্নের প্যাড"),
                tr(
                    "How it works: open the editing tools (✎) and tap “৳ Money”. A pad of currency signs opens — ৳ টাকা $ € £ ₹ ¥ and more. Tap one to insert it, for example ৳500 or $20.",
                    "কীভাবে কাজ করে: এডিট টুল (✎) খুলে “৳ Money”-তে চাপ দিন। মুদ্রার চিহ্নের প্যাড খুলবে — ৳ টাকা $ € £ ₹ ¥ আরও অনেক। যেটায় চাপ দেবেন সেটা বসবে, যেমন ৳৫০০ বা $20।",
                ),
                settings.currencySymbolPad, vm::setCurrencySymbolPad, UiR.drawable.ms_edit_note,
            )
            SettingsSwitch(
                tr("Fraction helper", "ভগ্নাংশ লেখার সাহায্য"),
                tr(
                    "How it works: open the editing tools (✎) and tap “½ Fraction”. Tap a ready fraction like ½ ¾ ⅔, or build any fraction with the small raised and lowered numbers, like ³⁄₄. Already typed 3/4? Select it and tap “3/4 → ¾” to turn it into a real fraction.",
                    "কীভাবে কাজ করে: এডিট টুল (✎) খুলে “½ Fraction”-এ চাপ দিন। তৈরি ভগ্নাংশে চাপ দিন — ½ ¾ ⅔ — অথবা ছোট ওপরে-নিচে সংখ্যা দিয়ে যেকোনো ভগ্নাংশ বানান, যেমন ³⁄₄। আগেই 3/4 লিখে ফেলেছেন? সেটা সিলেক্ট করে “3/4 → ¾”-তে চাপ দিলে আসল ভগ্নাংশ হয়ে যাবে।",
                ),
                settings.fractionHelper, vm::setFractionHelper, UiR.drawable.ms_text_fields,
            )
        }
    }
}

/**
 * How long to hold a key before its hidden characters appear (the corner hint, or the
 * long-press menu). A short time helps জাতীয়, where many letters live behind a hold.
 * The slider saves when the finger lifts, so dragging doesn't write the setting on every step.
 *
 * Kagoj layout: a big readout on the right of the title, a full-width slider, and three preset
 * cells (Quick · Normal · Relaxed) instead of the old segmented control.
 */
@Composable
private fun LongPressSetting(current: Int, onChange: (Int) -> Unit) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    val shown = dragging?.let { snap(it) } ?: current
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tr("Hold time", "চেপে ধরার সময়"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal))
                Text(
                    tr("How long to hold a key for its corner letter, like ঋ or ৎ", "কোণের অক্ষর (যেমন ঋ বা ৎ) পেতে কতক্ষণ চেপে ধরবেন"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    tr("$shown", num(shown)),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    color = cs.primary,
                    maxLines = 1,
                )
                Text(tr("ms", "মি.সে."), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        // A smooth slider (no tick marks); the value snaps to 25 ms steps and saves on release.
        Slider(
            value = dragging ?: current.toFloat(),
            onValueChange = { dragging = it },
            onValueChangeFinished = { dragging?.let { onChange(snap(it)) }; dragging = null },
            valueRange = LONG_PRESS_RANGE.first.toFloat()..LONG_PRESS_RANGE.last.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = cs.primary,
                activeTrackColor = cs.primary,
                inactiveTrackColor = cs.outlineVariant,
            ),
        )
        Row(Modifier.fillMaxWidth()) {
            Text(tr("Faster", "দ্রুত"), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(tr("Slower", "ধীরে"), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.height(14.dp))
        val presets = listOf(tr("Quick", "দ্রুত") to DEFAULT_LONG_PRESS_MS, tr("Normal", "স্বাভাবিক") to 350, tr("Relaxed", "আরামে") to 500)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { (label, ms) ->
                val selected = shown == ms
                Surface(
                    onClick = { onChange(ms) },
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) cs.primary else Color.Transparent,
                    contentColor = if (selected) cs.onPrimary else cs.onSurface,
                    border = if (selected) null else BorderStroke(1.dp, cs.outlineVariant),
                ) {
                    Column(
                        Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium), maxLines = 1)
                        Text(tr("$ms ms", "${num(ms)} মি.সে."), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
    }
}

private fun snap(v: Float): Int = ((v / 25f).roundToInt() * 25).coerceIn(LONG_PRESS_RANGE)

/**
 * Word suggestions, autocorrect and the personal dictionary.
 * Kagoj layout: the master switch stands alone at the top; when it is off, a note says why the
 * rest is greyed out.
 */
@Composable
fun SuggestionsScreen(vm: MainViewModel, settings: KeyboardSettings, personalWordCount: Int, onOpenDictionary: () -> Unit, onBack: () -> Unit) {
    SettingsScaffold(tr("Suggestions & spelling", "সাজেশন ও বানান"), onBack) {
        SettingsGroup {
            SettingsSwitch(tr("Show suggestions", "সাজেশন দেখান"), tr("Word choices above the keys", "কী-গুলোর ওপরে শব্দের সাজেশন"), settings.showSuggestions, vm::setShowSuggestions, UiR.drawable.ms_lightbulb)
        }
        if (!settings.showSuggestions) {
            SettingsNote(tr("Turn on “Show suggestions” to use the options below.", "নিচের অপশনগুলো ব্যবহার করতে “সাজেশন দেখান” চালু করুন।"))
        }
        SettingsGroup(tr("Basics", "মূল")) {
            SettingsSwitch(tr("Autocorrect", "অটোকারেক্ট"), tr("Fixes English typos when you press space. Backspace undoes it.", "স্পেস চাপলে ইংরেজি ভুল বানান ঠিক করে। ব্যাকস্পেস চাপলে আগের মতো হয়।"), settings.autoCorrect, vm::setAutoCorrect, UiR.drawable.ms_spellcheck, enabled = settings.showSuggestions)
        }
        SettingsGroup(tr("Extras", "আরও")) {
            SettingsSwitch(tr("Emoji suggestions", "ইমোজি সাজেশন"), "pizza → 🍕, হাসি → 😄", settings.emojiSuggestions, vm::setEmojiSuggestions, UiR.drawable.ms_mood, enabled = settings.showSuggestions)
            SettingsSwitch(
                tr("On-device AI predictions", "ফোনেই এআই সাজেশন"),
                tr(
                    "Smarter suggestions in English and Bangla. Runs only on this phone.",
                    "ইংরেজি ও বাংলায় আরও ভালো সাজেশন। শুধু এই ফোনেই চলে।",
                ),
                settings.smartPredictions, vm::setSmartPredictions, UiR.drawable.ms_auto_awesome, enabled = settings.showSuggestions,
            )
            SettingsSwitch(
                tr("Banglish suggestions", "বাংলিশ সাজেশন"),
                tr(
                    "Bangla in English letters: valob → valobashi. Words like kmn aren't autocorrected.",
                    "ইংরেজি অক্ষরে বাংলা: valob → valobashi। kmn-এর মতো শব্দ অটোকারেক্ট হয় না।",
                ),
                settings.banglishSuggestions, vm::setBanglishSuggestions, UiR.drawable.ms_spellcheck, enabled = settings.showSuggestions,
            )
            SettingsSwitch(tr("Block offensive words", "খারাপ শব্দ বাদ দিন"), tr("Never suggested, but you can still type them", "সাজেশনে আসবে না, তবে নিজে লিখতে পারবেন"), settings.blockOffensiveWords, vm::setBlockOffensiveWords, UiR.drawable.ms_block, enabled = settings.showSuggestions)
        }
        SettingsGroup(tr("AI models", "এআই মডেল")) {
            val modelsOn = settings.showSuggestions && settings.smartPredictions
            SettingsSwitch(
                tr("English model", "ইংরেজি মডেল"),
                tr("Next-word and context ranking while typing English", "ইংরেজি লেখার সময় পরের শব্দ ও প্রসঙ্গ অনুযায়ী সাজেশন"),
                settings.englishModel, vm::setEnglishModel, UiR.drawable.ms_g_translate, enabled = modelsOn,
            )
            SettingsSwitch(
                tr("Bangla model", "বাংলা মডেল"),
                tr("Next-word and context ranking for Avro, জাতীয়, প্রভাত and বাংলা (বাংলাদেশ)", "অভ্র, জাতীয়, প্রভাত ও বাংলা (বাংলাদেশ)-এ পরের শব্দ ও প্রসঙ্গ অনুযায়ী সাজেশন"),
                settings.banglaModel, vm::setBanglaModel, UiR.drawable.ms_auto_awesome, enabled = modelsOn,
            )
            SettingsSwitch(
                tr("Banglish model", "বাংলিশ মডেল"),
                tr("Understands Bangla written in English letters", "ইংরেজি অক্ষরে লেখা বাংলা বোঝে"),
                settings.banglishModel, vm::setBanglishModel, UiR.drawable.ms_spellcheck, enabled = modelsOn,
            )
        }
        SettingsGroup {
            SettingsItem(
                tr("Personal dictionary", "নিজের অভিধান"),
                tr(
                    "$personalWordCount word${if (personalWordCount == 1) "" else "s"} · always suggested, never autocorrected",
                    "${num(personalWordCount)}টি শব্দ · সবসময় সাজেশনে আসে, অটোকারেক্ট হয় না",
                ),
                UiR.drawable.ms_menu_book,
                onClick = onOpenDictionary,
            )
        }
    }
}

/** One of the two big doors at the top of the clipboard page. */
@Composable
private fun ClipboardDoor(title: String, summary: String, icon: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = cs.surfaceContainer,
        border = BorderStroke(1.dp, cs.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(cs.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { MsIcon(icon, null, tint = cs.onPrimaryContainer) }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(summary, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Text(tr("Open ›", "খুলুন ›"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = cs.primary)
        }
    }
}

/**
 * Clipboard history settings, with the history and snippets one tap away.
 * Kagoj layout: two side-by-side doors (Clipboard · Snippets) replace the old two-row list.
 */
@Composable
fun ClipboardSettingsScreen(vm: MainViewModel, settings: KeyboardSettings, onOpenClipboard: () -> Unit, onOpenSnippets: () -> Unit, onBack: () -> Unit) {
    SettingsScaffold(tr("Clipboard & snippets", "ক্লিপবোর্ড ও স্নিপেট"), onBack) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ClipboardDoor(
                tr("Clipboard", "ক্লিপবোর্ড"),
                tr("Search and pin what you copied", "কপি করা লেখা খুঁজুন ও পিন করুন"),
                UiR.drawable.ms_content_paste,
                onOpenClipboard,
                Modifier.weight(1f),
            )
            ClipboardDoor(
                tr("Snippets", "স্নিপেট"),
                tr("Saved text with a shortcut", "শর্টকাটে বসানোর সেভ করা লেখা"),
                UiR.drawable.ms_short_text,
                onOpenSnippets,
                Modifier.weight(1f),
            )
        }
        SettingsGroup(tr("History", "ইতিহাস")) {
            SettingsSwitch(tr("Save clipboard history", "ক্লিপবোর্ডের ইতিহাস রাখুন"), tr("Keep copied text on this phone", "কপি করা লেখা এই ফোনে রাখুন"), settings.clipboardHistory, vm::setClipboardHistory, UiR.drawable.ms_history)
            SettingsSwitch(tr("Save copied images", "কপি করা ছবি রাখুন"), tr("A private copy, up to 10 MB each", "নিজস্ব কপি, প্রতিটি ১০ MB পর্যন্ত"), settings.clipboardImages, vm::setClipboardImages, UiR.drawable.ms_image, enabled = settings.clipboardHistory)
            SettingsChoice(
                tr("Keep unpinned copies for", "পিন না করা কপি কতদিন থাকবে"),
                tr("Pinned copies stay until you delete them", "পিন করা কপি আপনি না মোছা পর্যন্ত থাকে"),
                ClipRetention.entries.map { it to it.uiLabel },
                settings.clipboardRetention,
                vm::setClipboardRetention,
                UiR.drawable.ms_schedule,
                enabled = settings.clipboardHistory,
            )
        }
        SettingsNote(
            tr(
                "Copies made while another keyboard was on aren't saved. Copies from password fields, banking or password apps are never saved.",
                "অন্য কীবোর্ড চালু থাকার সময়ের কপি সেভ হয় না। পাসওয়ার্ডের ঘর, ব্যাংকিং বা পাসওয়ার্ড অ্যাপের কপি কখনো সেভ হয় না।",
            ),
        )
    }
}

fun toolbarName(item: ToolbarItem): String = when (item) {
    ToolbarItem.EMOJI -> tr("Emoji", "ইমোজি")
    ToolbarItem.CLIPBOARD -> tr("Clipboard", "ক্লিপবোর্ড")
    ToolbarItem.VOICE -> tr("Voice", "ভয়েস")
    ToolbarItem.EDIT -> tr("Editing", "এডিট")
    ToolbarItem.TRANSLATE -> tr("Translate", "অনুবাদ")
    ToolbarItem.CHECK -> tr("Check", "যাচাই")
    ToolbarItem.NUMBER_PAD -> tr("Number pad", "নম্বর প্যাড")
}

private fun toolbarIcon(item: ToolbarItem): Int = when (item) {
    ToolbarItem.EMOJI -> UiR.drawable.ms_mood
    ToolbarItem.CLIPBOARD -> UiR.drawable.ms_content_paste
    ToolbarItem.VOICE -> UiR.drawable.ms_mic
    ToolbarItem.EDIT -> UiR.drawable.ms_edit_note
    ToolbarItem.TRANSLATE -> UiR.drawable.ms_translate
    ToolbarItem.CHECK -> UiR.drawable.ms_spellcheck
    ToolbarItem.NUMBER_PAD -> UiR.drawable.ms_123
}

/**
 * Which tools appear above the keys, and in what order.
 * Kagoj layout: a live strip of your bar on top (in order), then a ruled list where every row
 * shows its position number, so the order is readable at a glance.
 */
@Composable
fun ToolbarScreen(
    items: List<ToolbarItem>,
    onChange: (List<ToolbarItem>) -> Unit,
    onBack: () -> Unit,
    placement: com.likhon.nokshikeyboard.core.settings.PanelPlacement,
    onPlacement: (com.likhon.nokshikeyboard.core.settings.PanelPlacement) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    SettingsScaffold(tr("Top bar & panels", "ওপরের বার ও প্যানেল"), onBack) {
        SettingsNote(tr("Easy setup on Home sets all of this in one tap.", "হোম পাতার “সহজ সেটআপ” থেকে এক ট্যাপে সব ঠিক করা যায়।"))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = cs.surfaceContainer,
            border = BorderStroke(1.dp, cs.outlineVariant),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    tr("Your top bar", "আপনার ওপরের বার"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.primary,
                )
                if (items.isEmpty()) {
                    Text(
                        tr("No tools on. Tick the ones you want below.", "কোনো টুল চালু নেই। নিচ থেকে পছন্দের টুল বেছে নিন।"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                } else {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.forEach { item ->
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cs.surfaceContainerHigh)
                                    .border(1.dp, cs.outlineVariant, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) { MsIcon(toolbarIcon(item), toolbarName(item), tint = cs.primary) }
                        }
                    }
                }
            }
        }

        SettingsGroup {
            SettingsChoice(
                tr("Emoji and clipboard open", "ইমোজি ও ক্লিপবোর্ড খুলবে"),
                placement.uiSummary,
                com.likhon.nokshikeyboard.core.settings.PanelPlacement.entries.map { it to it.uiLabel },
                placement,
                onPlacement,
                UiR.drawable.ms_dock_to_bottom,
            )
        }
        SettingsNote(tr("Tools above the keys. While suggestions show, tap the grid button to see them.", "কী-গুলোর ওপরের টুল। সাজেশন দেখালে গ্রিড বোতাম চেপে টুলগুলো দেখুন।"))
        SettingsGroup {
            val ordered = items + ToolbarItem.entries.filter { it !in items }
            ordered.forEachIndexed { row, item ->
                val on = item in items
                val index = items.indexOf(item)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .padding(start = 4.dp, end = 0.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (on) num(index + 1) else "–",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = if (on) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IconBadge(toolbarIcon(item))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f).alpha(if (on) 1f else 0.6f)) {
                        Text(toolbarName(item), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal))
                        Text(item.uiTitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    IconButton(onClick = { onChange(items.toMutableList().apply { add(index - 1, removeAt(index)) }) }, enabled = on && index > 0) {
                        MsIcon(UiR.drawable.ms_arrow_upward, tr("Move ${toolbarName(item)} up", "${toolbarName(item)} ওপরে সরান"))
                    }
                    IconButton(onClick = { onChange(items.toMutableList().apply { add(index + 1, removeAt(index)) }) }, enabled = on && index < items.lastIndex) {
                        MsIcon(UiR.drawable.ms_arrow_downward, tr("Move ${toolbarName(item)} down", "${toolbarName(item)} নিচে সরান"))
                    }
                    Checkbox(
                        checked = on,
                        onCheckedChange = { checked -> onChange(if (checked) items + item else items - item) },
                        colors = CheckboxDefaults.colors(checkedColor = cs.primary, uncheckedColor = cs.outline),
                    )
                }
                if (row < ordered.lastIndex) KgRule(Modifier.padding(start = 36.dp))
            }
        }
    }
}

/** One line of the privacy promise: a green tick and a sentence. */
@Composable
private fun Promise(text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
        Text("✓", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

/**
 * What Nokshi learns, and a way to forget it.
 * Kagoj layout: VEXON states the promise, three ticked lines spell it out, and only then the
 * two controls.
 */
@Composable
fun PrivacyScreen(vm: MainViewModel, settings: KeyboardSettings, learnedWordCount: Int, onBack: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    SettingsScaffold(tr("Privacy", "গোপনীয়তা"), onBack) {
        KgVexonSays(tr("What you write stays with you.", "আপনার লেখা আপনারই থাকে।"))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = cs.surfaceContainer,
            border = BorderStroke(1.dp, cs.outlineVariant),
        ) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Promise(tr("Works offline. What you type is never sent anywhere.", "অফলাইনে চলে। আপনার লেখা কোথাও পাঠায় না।"))
                KgRule()
                Promise(tr("Learns your words on this phone only.", "আপনার শব্দ শুধু এই ফোনেই শেখে।"))
                KgRule()
                Promise(tr("Learns nothing in password or private (incognito) fields.", "পাসওয়ার্ড বা প্রাইভেট (ইনকগনিটো) ঘরে কিছুই শেখে না।"))
            }
        }
        SettingsGroup {
            SettingsSwitch(tr("Learn from my typing", "আমার টাইপিং থেকে শেখা"), tr("Remembers your words for better suggestions", "ভালো সাজেশনের জন্য আপনার শব্দ মনে রাখে"), settings.personalizedLearning, vm::setPersonalizedLearning, UiR.drawable.ms_auto_awesome)
            SettingsItem(
                tr("Clear learned data", "শেখা তথ্য মুছে ফেলুন"),
                tr("$learnedWordCount learned word${if (learnedWordCount == 1) "" else "s"}", "${num(learnedWordCount)}টি শেখা শব্দ"),
                UiR.drawable.ms_delete,
                enabled = learnedWordCount > 0,
                showChevron = false,
            ) { confirm = true }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            shape = RoundedCornerShape(12.dp),
            containerColor = cs.surfaceContainerHigh,
            icon = { MsIcon(UiR.drawable.ms_delete, null, tint = cs.error) },
            title = { Text(tr("Clear learned data?", "শেখা তথ্য মুছে ফেলবেন?")) },
            text = {
                Text(
                    tr(
                        "Nokshi will forget the words and Avro choices it learned from your typing. Your personal dictionary stays.",
                        "আপনার টাইপিং থেকে শেখা শব্দ ও অভ্রের পছন্দগুলো নকশী কিবোর্ড ভুলে যাবে। নিজের অভিধান থেকে যাবে।",
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearLearnedData()
                    confirm = false
                }) { Text(tr("Clear", "মুছে ফেলুন"), color = cs.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(tr("Cancel", "বাতিল")) } },
        )
    }
}

/**
 * Real fields of each input type, so every keyboard mode can be tried.
 * Kagoj layout: each field is a numbered entry (number, label, then the box) instead of a stack
 * of floating-label boxes.
 */
@Composable
fun TestFieldsScreen(onBack: () -> Unit) {
    SettingsScaffold(tr("Try the keyboard", "কীবোর্ড চালিয়ে দেখুন"), onBack) {
        SettingsNote(tr("Each box gets its own keyboard: Enter changes, and number boxes get a number pad.", "প্রতিটি ঘরে আলাদা কীবোর্ড আসে: এন্টার বদলায়, আর নম্বরের ঘরে নম্বর প্যাড আসে।"))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
            TestField(1, tr("Message", "মেসেজ"), KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send))
            TestField(2, tr("Search", "খুঁজুন"), KeyboardOptions(imeAction = ImeAction.Search))
            TestField(3, tr("Email", "ইমেইল"), KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next))
            TestField(4, tr("Website", "ওয়েবসাইট"), KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go))
            TestField(5, tr("Password", "পাসওয়ার্ড"), KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done), password = true)
            TestField(6, tr("Number", "নম্বর"), KeyboardOptions(keyboardType = KeyboardType.Number))
            TestField(7, tr("Phone", "ফোন"), KeyboardOptions(keyboardType = KeyboardType.Phone))
            TestField(8, tr("Note (several lines)", "নোট (কয়েক লাইন)"), KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), singleLine = false)
        }
    }
}

@Composable
private fun TestField(number: Int, label: String, options: KeyboardOptions, password: Boolean = false, singleLine: Boolean = true) {
    var value by rememberSaveable { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(cs.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    num(number),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                    color = cs.onPrimaryContainer,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
        OutlinedTextField(
            value = value,
            onValueChange = { value = it },
            placeholder = { Text(tr("Tap and type", "চেপে লিখুন"), color = cs.onSurfaceVariant) },
            keyboardOptions = options,
            singleLine = singleLine,
            shape = RoundedCornerShape(8.dp),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cs.primary,
                unfocusedBorderColor = cs.outlineVariant,
                focusedContainerColor = cs.surfaceContainer,
                unfocusedContainerColor = cs.surfaceContainer,
                cursorColor = cs.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (singleLine) Modifier.heightIn(min = 56.dp) else Modifier.heightIn(min = 120.dp)),
        )
    }
}
