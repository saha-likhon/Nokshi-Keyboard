package com.likhon.nokshikeyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.likhon.nokshikeyboard.core.settings.AppThemeMode
import com.likhon.nokshikeyboard.core.settings.HapticLevel
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.ui.R as UiR

/**
 * The সেটিংস tab (last in the bottom nav): every setting, grouped so it reads at a glance —
 * কিবোর্ড, লেখা, স্নিপেট ও মিডিয়া, অ্যাপ. Nothing was removed; the home tab only shows the
 * four quick cards, and this tab holds the rest.
 */
@Composable
fun AllSettingsScreen(
    settings: KeyboardSettings,
    learnedWordCount: Int,
    onAppThemeMode: (AppThemeMode) -> Unit,
    onOpen: (Destination) -> Unit,
) {
    val context = LocalContext.current
    var showMode by remember { mutableStateOf(false) }
    if (showMode) {
        AppThemeModeDialog(
            current = settings.appThemeMode,
            onPick = { onAppThemeMode(it); showMode = false },
            onDismiss = { showMode = false },
        )
    }
    SettingsScaffold(
        title = tr("Settings", "সেটিংস"),
        onBack = null,
    ) {
        SearchKey { onOpen(Destination.SEARCH) }
        SettingsGroup(tr("Keyboard", "কিবোর্ড")) {
            SettingsItem(
                tr("Language & layout", "ভাষা ও লেআউট"),
                settings.enabledLayouts.joinToString(" · ") { if (it == com.likhon.nokshikeyboard.core.model.LayoutId.ENGLISH) tr("English", "ইংরেজি") else it.shortLabel },
                UiR.drawable.ms_language,
            ) { onOpen(Destination.LANGUAGES) };SettingsItem(tr("Packs","প্যাক"),tr("OTP, emoji, font, language and downloadable packs","ওটিপি, ইমোজি, ফন্ট, ভাষা ও ডাউনলোডযোগ্য প্যাক"),UiR.drawable.ms_language) { onOpen(Destination.PACKS) }
            SettingsItem(
                tr("Themes", "থিম"),
                tr("Black, Nokshi Kantha and 195 more", "কালো, নকশী কাঁথা আর আরও ১৯৫টি"),
                UiR.drawable.ms_palette,
            ) { onOpen(Destination.THEMES) }
            SettingsItem(
                tr("Size & layout", "আকার ও লেআউট"),
                listOfNotNull(
                    tr("Height ${settings.heightPortrait}%", "উচ্চতা ${num(settings.heightPortrait)}%"),
                    tr("number row", "সংখ্যার সারি").takeIf { settings.numberRow },
                ).joinToString(" · "),
                UiR.drawable.ms_height,
            ) { onOpen(Destination.SIZE) }
            SettingsItem(
                tr("Key font", "কী-এর ফন্ট"),
                settings.banglaKeyFont?.let { bn -> "${settings.keyFont.uiLabel} · ${bn.uiLabel}" } ?: settings.keyFont.uiLabel,
                UiR.drawable.ms_text_fields,
            ) { onOpen(Destination.KEY_FONT) }
            SettingsItem(
                tr("Sound & vibration", "শব্দ ও ভাইব্রেশন"),
                listOf(
                    if (settings.keySound) tr("Sound on", "শব্দ চালু") else tr("Sound off", "শব্দ বন্ধ"),
                    if (settings.haptics == HapticLevel.OFF) tr("no vibration", "ভাইব্রেশন বন্ধ") else tr("vibration on", "ভাইব্রেশন চালু"),
                ).joinToString(" · "),
                UiR.drawable.ms_vibration,
            ) { onOpen(Destination.SOUND) }
            SettingsItem(
                tr("Top bar & panels", "ওপরের বার ও প্যানেল"),
                settings.toolbar.joinToString(" · ") { toolbarName(it) }.ifEmpty { tr("None", "কিছু নেই") },
                UiR.drawable.ms_toolbar,
            ) { onOpen(Destination.TOOLBAR) }
        }
        SettingsGroup(tr("Writing", "লেখা")) {
            SettingsItem(
                tr("Typing", "টাইপিং"),
                tr("Capitals, full stop, swipe and hold", "বড় হাতের অক্ষর, দাঁড়ি, সোয়াইপ ও চেপে ধরা"),
                UiR.drawable.ms_keyboard,
            ) { onOpen(Destination.TYPING) }
            SettingsItem(
                tr("Suggestions & spelling", "সাজেশন ও বানান"),
                when {
                    !settings.showSuggestions -> tr("Off", "বন্ধ")
                    settings.autoCorrect -> tr("Suggestions and autocorrect on", "সাজেশন ও অটোকারেক্ট চালু")
                    else -> tr("Suggestions on, autocorrect off", "সাজেশন চালু, অটোকারেক্ট বন্ধ")
                },
                UiR.drawable.ms_spellcheck,
            ) { onOpen(Destination.SUGGESTIONS) }
            SettingsItem(
                tr("Dictionary", "অভিধান"),
                tr("Your own words", "আপনার নিজের শব্দ"),
                UiR.drawable.ms_menu_book,
            ) { onOpen(Destination.DICTIONARY) }
            SettingsItem(tr("Voice typing", "ভয়েস টাইপিং"), settings.voiceLanguage.uiLabel, UiR.drawable.ms_mic) { onOpen(Destination.VOICE) }
            SettingsItem(
                tr("Custom gestures", "নিজের মতো জেসচার"),
                if (!settings.gestures.enabled) tr("Off", "বন্ধ")
                else {
                    val n = settings.gestures.activeCount(
                        com.likhon.nokshikeyboard.core.gesture.BuiltIns(settings.cursorSwipe, settings.doubleSpacePeriod),
                    )
                    tr("$n shortcut${if (n == 1) "" else "s"} on", "${num(n)}টি শর্টকাট চালু")
                },
                UiR.drawable.ms_gesture,
            ) { onOpen(Destination.GESTURES) }
            SettingsItem(
                tr("Learn gestures", "জেসচার শিখুন"),
                tr("Swipe, hold and double-tap on a practice pad", "প্র্যাকটিস প্যাডে সোয়াইপ, হোল্ড ও ডাবল-ট্যাপ"),
                UiR.drawable.ms_gesture,
            ) { onOpen(Destination.LEARN_GESTURES) }
        }
        SettingsGroup(tr("Snippets & media", "স্নিপেট ও মিডিয়া")) {
            SettingsItem(
                tr("Clipboard & snippets", "ক্লিপবোর্ড ও স্নিপেট"),
                if (settings.clipboardHistory) tr("Copy history on", "কপির ইতিহাস চালু") else tr("Copy history off", "কপির ইতিহাস বন্ধ"),
                UiR.drawable.ms_content_paste,
            ) { onOpen(Destination.CLIPBOARD_SETTINGS) }
            SettingsItem(
                tr("Emoji, GIFs & stickers", "ইমোজি, GIF ও স্টিকার"),
                if (com.likhon.nokshikeyboard.ui.GifSources.name(settings) == null) tr("GIF search off", "GIF খোঁজা বন্ধ") else tr("GIF search on", "GIF খোঁজা চালু"),
                UiR.drawable.ms_add_reaction,
            ) { onOpen(Destination.MEDIA) }
        }
        SettingsGroup(tr("App", "অ্যাপ")) {
            SettingsItem(
                tr("App mode", "অ্যাপের মোড"),
                when (settings.appThemeMode) {
                    AppThemeMode.LIGHT -> tr("Light", "হালকা")
                    AppThemeMode.DARK -> tr("Dark", "গাঢ়")
                    AppThemeMode.SYSTEM -> tr("Same as the phone", "ফোনের মতো")
                },
                UiR.drawable.ms_dark_mode,
            ) { showMode = true }
            SettingsItem(
                tr("Easy setup", "সহজ সেটআপ"),
                tr("Set it up like Ridmik or Gboard in one tap", "এক ট্যাপে রিদমিক বা জিবোর্ডের মতো সাজান"),
                UiR.drawable.ms_tune,
            ) { onOpen(Destination.QUICK_SETUP) }
            SettingsItem(
                tr("Typing stats", "টাইপিংয়ের হিসাব"),
                tr("How much you type, by day and language", "দিন ও ভাষা অনুযায়ী কত লিখেছেন"),
                UiR.drawable.ms_history,
            ) { onOpen(Destination.STATS) }
            SettingsItem(
                tr("Backup & restore", "ব্যাকআপ ও রিস্টোর"),
                tr("Save settings and your words to a file", "সেটিংস ও আপনার শব্দ ফাইলে রাখুন"),
                UiR.drawable.ms_backup,
            ) { onOpen(Destination.BACKUP) }
            SettingsItem(
                tr("Privacy", "গোপনীয়তা"),
                if (settings.personalizedLearning) tr("Learning on · ${num(learnedWordCount)} words", "শেখা চালু · ${num(learnedWordCount)}টি শব্দ")
                else tr("Learning off", "শেখা বন্ধ"),
                UiR.drawable.ms_shield,
            ) { onOpen(Destination.PRIVACY) }
            SettingsItem(
                tr("About & community", "অ্যাপ সম্পর্কে ও কমিউনিটি"),
                tr("Version, changelog, Page, Group, Telegram, website", "ভার্সন, চেঞ্জলগ, পেজ, গ্রুপ, টেলিগ্রাম, ওয়েবসাইট"),
                UiR.drawable.ms_info,
            ) { onOpen(Destination.ABOUT) }
            SettingsItem(
                tr("Support Nokshi", "নকশী কিবোর্ডের পাশে থাকুন"),
                tr("bKash Send Money by QR — only if you wish", "QR দিয়ে bKash Send Money — শুধু চাইলে"),
                UiR.drawable.ms_auto_awesome,
            ) { openLink(context, NokshiLinks.SUPPORT) }
            SettingsItem(
                tr("How to use", "কীভাবে ব্যবহার করবেন"),
                tr("Five steps, in simple Bangla", "সহজ বাংলায় পাঁচটি ধাপ"),
                UiR.drawable.ms_lightbulb,
            ) { onOpen(Destination.TUTORIAL) }
            SettingsItem(
                tr("Report a problem", "সমস্যা জানান"),
                tr("Tell us what went wrong", "কী সমস্যা হলো আমাদের জানান"),
                UiR.drawable.ms_bug_report,
            ) { onOpen(Destination.REPORT_BUG) }
        }
    }
}

/** Light / Dark / same-as-phone for the app itself (the keyboard theme is separate). */
@Composable
private fun AppThemeModeDialog(
    current: AppThemeMode,
    onPick: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surfaceContainerHigh,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(tr("App mode", "অ্যাপের মোড"), style = MaterialTheme.typography.titleLarge, color = cs.primary) },
        text = {
            Column(Modifier.selectableGroup()) {
                AppThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = NokshiSize.touch)
                            .selectable(selected = mode == current, role = Role.RadioButton) { onPick(mode) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == current, onClick = null)
                        Text(
                            when (mode) {
                                AppThemeMode.LIGHT -> tr("Light", "হালকা")
                                AppThemeMode.DARK -> tr("Dark", "গাঢ়")
                                AppThemeMode.SYSTEM -> tr("Same as the phone", "ফোনের মতো")
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                }
            }
        },
        confirmButton = { QuietButton(tr("Close", "বন্ধ করুন"), onDismiss) },
    )
}

/**
 * The search field that opens the settings search, laid out as a wide keycap under the title
 * (it used to be a small icon in the top bar, easy to miss). Tapping it opens the search page.
 */
@Composable
private fun SearchKey(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val dash = MaterialTheme.nokshi.dash
    val shape = RoundedCornerShape(NokshiKey.radius)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = NokshiKey.lipSmall)
            .drawBehind {
                drawRoundRect(dash, Offset(0f, NokshiKey.lipSmall.toPx()), size, CornerRadius(NokshiKey.radius.toPx()))
            }
            .clip(shape)
            .background(cs.surfaceContainer)
            .border(1.dp, dash, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MsIcon(UiR.drawable.ms_search, null, tint = cs.primary)
            Spacer(Modifier.width(12.dp))
            Text(
                tr("Search settings", "সেটিংস খুঁজুন"),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant,
            )
        }
    }
}
