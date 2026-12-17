package com.likhon.nokshikeyboard

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.likhon.nokshikeyboard.core.model.LayoutId
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import com.likhon.nokshikeyboard.theme.KeyboardTheme
import com.likhon.nokshikeyboard.ui.KeyboardPalette
import com.likhon.nokshikeyboard.ui.R as UiR
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * Nokshi's home tab (redesign).
 *
 * One idea per screen: *this keyboard turns ami into আমি*. So the hero is a live, looping
 * mini-keyboard in a turmeric running-stitch frame, drawn in the theme you actually use. Under it sits
 * the screen's single red button, "লিখে দেখুন" (or, while setup is unfinished, the current setup step's
 * button — never both). Then VEXON's tip of the day, and a flat list of what the keyboard can do.
 *
 * Nothing floats over the content any more; there are no cards inside cards. [onTry] opens the
 * "try the keyboard" sheet (MainActivity owns that state). Every other parameter is unchanged.
 */
@Composable
fun HomeScreen(
    setup: SetupStatus,
    settings: KeyboardSettings,
    themeName: String,
    learnedWordCount: Int,
    onOpenKeyboardSettings: () -> Unit,
    onPickKeyboard: () -> Unit,
    onOpen: (Destination) -> Unit,
    themes: List<KeyboardTheme> = emptyList(),
    activeThemeId: String = "",
    onSelectTheme: (String) -> Unit = {},
    onTry: () -> Unit = {},
) {
    SettingsScaffold(
        tr("Nokshi Keyboard", "নকশী কিবোর্ড"),
        onBack = null,
        actions = { LanguageSwitch(Modifier.padding(end = 12.dp)) },
    ) {
        val setupDone = setup.enabled && setup.selected
        val banglaOn = settings.enabledLayouts.any { it != LayoutId.ENGLISH }
        val stepsDone = listOf(setup.enabled, setup.selected, banglaOn).count { it }

        // An update the automatic check found: the same card About shows, so it can be installed
        // from home. Nothing here while up to date (About keeps the manual "Check for updates").
        val updateState by AppUpdater.state.collectAsStateWithLifecycle()
        if (updateState is UpdateState.Available || updateState is UpdateState.Downloading ||
            updateState is UpdateState.Verifying || updateState is UpdateState.Installing ||
            updateState is UpdateState.NeedsPermission || updateState is UpdateState.SignedDifferently ||
            (updateState as? UpdateState.Failed)?.release != null
        ) {
            val context = LocalContext.current
            val version = remember { deviceInfo(context).appVersion }
            UpdateSection(updateState, version)
        }

        if (!setupDone) {
            SetupGuide(
                setup = setup,
                banglaOn = banglaOn,
                stepsDone = stepsDone,
                onOpenKeyboardSettings = onOpenKeyboardSettings,
                onPickKeyboard = onPickKeyboard,
                onOpenLayouts = { onOpen(Destination.LANGUAGES) },
            )
            Spacer(Modifier.height(8.dp))
        } else {
            ReadyLine(onPickKeyboard)
        }

        val active = themes.firstOrNull { it.id == activeThemeId }
        LivePreview(active)

        if (setupDone) {
            Spacer(Modifier.height(4.dp))
            PrimaryActionButton(tr("Try writing", "লিখে দেখুন"), onTry)
        }

        // The theme in use, as one quiet line: the preview above already wears it.
        Row(Modifier.fillMaxWidth().heightIn(min = NokshiSize.touch), verticalAlignment = Alignment.CenterVertically) {
            Text(
                tr("Theme: $themeName", "থিম: $themeName"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            QuietButton(tr("Change", "বদলান"), { onOpen(Destination.THEMES) })
        }

        val tips = remember { homeTips() }
        val tip = remember { tips[LocalDate.now().dayOfYear % tips.size] }
        VexonGuide(tip)

        SectionLabel(tr("Your keyboard", "আপনার কিবোর্ড"))
        CapabilityRow(
            UiR.drawable.ms_language,
            tr("Language & layout", "ভাষা ও লেআউট"),
            settings.enabledLayouts.joinToString(" · ") { shortName(it) },
        ) { onOpen(Destination.LANGUAGES) }
        StitchDivider()
        CapabilityRow(
            UiR.drawable.ms_keyboard,
            tr("Typing", "টাইপিং"),
            tr("Capitals, full stop, swipe and hold", "বড় হাতের অক্ষর, দাঁড়ি, সোয়াইপ ও চেপে ধরা"),
        ) { onOpen(Destination.TYPING) }
        StitchDivider()
        CapabilityRow(
            UiR.drawable.ms_spellcheck,
            tr("Suggestions & spelling", "সাজেশন ও বানান"),
            if (learnedWordCount > 0) {
                tr("$learnedWordCount words learned, on your phone", "${num(learnedWordCount)}টি শব্দ শেখা হয়েছে, আপনার ফোনেই")
            } else {
                tr("Learns your words, on your phone", "আপনার শব্দ শেখে, আপনার ফোনেই")
            },
        ) { onOpen(Destination.SUGGESTIONS) }
        StitchDivider()
        CapabilityRow(
            UiR.drawable.ms_content_paste,
            tr("Clipboard & snippets", "ক্লিপবোর্ড ও স্নিপেট"),
            if (settings.clipboardHistory) tr("Copy history on", "কপির ইতিহাস চালু") else tr("Copy history off", "কপির ইতিহাস বন্ধ"),
        ) { onOpen(Destination.CLIPBOARD_SETTINGS) }
        StitchDivider()
        CapabilityRow(
            UiR.drawable.ms_lightbulb,
            tr("How to use", "কীভাবে ব্যবহার করবেন"),
            tr("Five steps, in simple Bangla", "সহজ বাংলায় পাঁচটি ধাপ"),
        ) { onOpen(Destination.TUTORIAL) }

        Spacer(Modifier.height(8.dp))
        SearchPill { onOpen(Destination.SEARCH) }
    }
}

// ------------------------------------------------------------------------------ hero

/**
 * The hero: the active theme's keyboard, typing "ami" key by key and turning it into আমি, forever
 * (the loop stops with the screen). Inside the indigo running-stitch frame, so it reads the same in
 * Light and কাজল.
 */
@Composable
private fun LivePreview(theme: KeyboardTheme?) {
    val n = MaterialTheme.nokshi
    var typed by remember { mutableIntStateOf(0) }
    var pressed by remember { mutableStateOf<Char?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            typed = 0
            delay(900)
            for (c in SAMPLE) {
                pressed = c
                typed += 1
                delay(170)
                pressed = null
                delay(330)
            }
            delay(2600)
        }
    }
    val description = tr(
        "Preview: typing ami in Avro gives আমি",
        "নমুনা: অভ্র কিবোর্ডে ami লিখলে আমি হয়",
    )
    StitchFrame {
        Column(
            Modifier.clearAndSetSemantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (typed == 0) {
                    Text(
                        tr("Type: ami", "লিখুন: ami"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = n.onHeroMuted,
                    )
                } else {
                    Text(
                        SAMPLE.take(typed),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Medium),
                        color = n.onHero,
                    )
                }
                Box(Modifier.padding(start = 3.dp).size(width = 2.dp, height = 24.dp).background(n.stitch))
                Spacer(Modifier.weight(1f))
                AnimatedVisibility(visible = typed >= SAMPLE.length, enter = fadeIn()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("→", style = MaterialTheme.typography.titleLarge, color = n.onHeroMuted)
                        Spacer(Modifier.width(12.dp))
                        Text("আমি", style = MaterialTheme.typography.displaySmall, color = n.onHero)
                    }
                }
            }
            MiniKeyboard(theme, pressed)
        }
    }
}

private const val SAMPLE = "ami"

/** Three letter rows and a bottom row, in the theme's own key colours; [pressed] lights up one key. */
@Composable
private fun MiniKeyboard(theme: KeyboardTheme?, pressed: Char?) {
    val n = MaterialTheme.nokshi
    val context = LocalContext.current
    val palette = remember(theme, context) { theme?.let { KeyboardPalette.resolveDynamic(context, it) } }
    val bg = palette?.let { Color(it.background) } ?: lerp(n.hero, Color.Black, 0.28f)
    val key = palette?.let { Color(it.key) } ?: n.heroKey
    val fn = palette?.let { Color(it.functionKey) } ?: lerp(n.heroKey, Color.Black, 0.2f)
    val accent = palette?.let { Color(it.accent) } ?: n.thread
    val radius = palette?.let { (it.keyRadiusDp.dp / 2.5f).coerceIn(4.dp, 9.dp) } ?: 7.dp

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(bg).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LetterRow("qwertyuiop", pressed, key, accent, radius, 0.dp)
        LetterRow("asdfghjkl", pressed, key, accent, radius, 12.dp)
        LetterRow("zxcvbnm", pressed, key, accent, radius, 24.dp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            MiniKey("", fn, radius, 1.5f)
            MiniKey("", key, radius, 5f)
            MiniKey("", accent, radius, 1.5f)
        }
    }
}

@Composable
private fun LetterRow(
    letters: String,
    pressed: Char?,
    key: Color,
    accent: Color,
    radius: androidx.compose.ui.unit.Dp,
    side: androidx.compose.ui.unit.Dp,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = side), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        letters.forEach { c -> MiniKey(c.toString(), if (c == pressed) accent else key, radius, 1f) }
    }
}

@Composable
private fun RowScope.MiniKey(label: String, color: Color, radius: androidx.compose.ui.unit.Dp, weight: Float) {
    Box(
        Modifier.weight(weight).height(30.dp).clip(RoundedCornerShape(radius)).background(color),
        contentAlignment = Alignment.Center,
    ) {
        if (label.isNotEmpty()) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (color.luminance() > 0.5f) Color(0xFF1D1722) else Color(0xFFF2F2F2),
            )
        }
    }
}

// ------------------------------------------------------------------------------ status and setup

/** Setup done: a leaf-green dot, one line, and a quiet button to switch keyboards. */
@Composable
private fun ReadyLine(onPickKeyboard: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = NokshiSize.touch), verticalAlignment = Alignment.CenterVertically) {
        StatusDot(MaterialTheme.nokshi.ok, Modifier.padding(start = 4.dp), 10.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            tr("Nokshi is your keyboard", "নকশী কিবোর্ড এখন আপনার কিবোর্ড"),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
        )
        QuietButton(tr("Switch", "বদলান"), onPickKeyboard)
    }
}

/**
 * Guided setup on the thread: three steps, only the one to do now is open, and its button is the
 * screen's one red button. Finished steps close up under a leaf-green tick.
 */
@Composable
private fun SetupGuide(
    setup: SetupStatus,
    banglaOn: Boolean,
    stepsDone: Int,
    onOpenKeyboardSettings: () -> Unit,
    onPickKeyboard: () -> Unit,
    onOpenLayouts: () -> Unit,
) {
    val flags = listOf(setup.enabled, setup.selected, banglaOn)
    val current = flags.indexOfFirst { !it }.let { if (it < 0) 3 else it }
    val shown = (stepsDone + 1).coerceAtMost(3)
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                tr("Set up in 3 steps", "৩ ধাপে সেটআপ করুন"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                tr("Step $shown/3", "ধাপ ${num(shown)}/৩"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        SetupStep(
            1,
            tr("Turn on Nokshi Keyboard", "নকশী কিবোর্ড চালু করুন"),
            tr(
                "Switch on “${DevTools.keyboardName}” in the list. Android shows a warning; Nokshi keeps everything on your phone.",
                "তালিকায় “${DevTools.keyboardName}” চালু করুন। অ্যান্ড্রয়েড একটা সতর্কবার্তা দেখাবে; নকশী কিবোর্ড সব কিছু আপনার ফোনেই রাখে।",
            ),
            setup.enabled,
            tr("Open keyboard list", "কিবোর্ডের তালিকা খুলুন"),
            onOpenKeyboardSettings,
            enabled = true,
            current = current == 0,
        )
        SetupStep(
            2,
            tr("Choose Nokshi", "নকশী কিবোর্ড বেছে নিন"),
            tr("Pick “${DevTools.keyboardName}” in the keyboard chooser.", "কিবোর্ডের তালিকা থেকে “${DevTools.keyboardName}” বেছে নিন।"),
            setup.selected,
            tr("Choose keyboard", "কিবোর্ড বেছে নিন"),
            onPickKeyboard,
            enabled = setup.enabled,
            help = tr("List empty? Set it in keyboard settings", "তালিকা খালি? কিবোর্ড সেটিংস থেকে বেছে নিন") to onOpenKeyboardSettings,
            current = current == 1,
        )
        SetupStep(
            3,
            tr("Pick your layout", "লেআউট বেছে নিন"),
            tr("জাতীয়, Avro or প্রভাত — whichever you like writing with.", "জাতীয়, Avro না প্রভাত — যেটা দিয়ে লিখতে ভালো লাগে।"),
            banglaOn,
            tr("Choose layout", "লেআউট বেছে নিন"),
            onOpenLayouts,
            enabled = setup.enabled,
            current = current == 2,
            last = true,
        )
    }
}

/**
 * One numbered setup step on the thread (also used by the welcome flow's "turn on" page).
 * Only the current, unfinished step shows its detail and button. [primary] false swaps the red
 * button for the outline one, for pages that already carry their own red button. [last] ends the thread.
 */
@Composable
internal fun SetupStep(
    number: Int,
    title: String,
    detail: String,
    done: Boolean,
    action: String,
    onAction: () -> Unit,
    enabled: Boolean,
    help: Pair<String, () -> Unit>? = null,
    current: Boolean = !done,
    last: Boolean = false,
    primary: Boolean = true,
) {
    val n = MaterialTheme.nokshi
    val state = if (done) StepState.DONE else if (current) StepState.CURRENT else StepState.LATER
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (last) Modifier else Modifier.threadDown(if (done) n.ok else n.dash))
            .padding(bottom = if (last) 0.dp else 20.dp),
        verticalAlignment = Alignment.Top,
    ) {
        StepMarker(number, state)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = if (state == StepState.LATER || done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.heightIn(min = 32.dp).padding(top = 2.dp),
            )
            if (!done && current) {
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (primary) {
                    PrimaryActionButton(action, onAction, enabled = enabled)
                } else {
                    SecondaryButton(action, onAction, enabled = enabled)
                }
                if (help != null) QuietButton(help.first, help.second, enabled = enabled)
            }
        }
    }
}

// ------------------------------------------------------------------------------ list

/** One line of the flat capability list: a 24 dp indigo line icon, title, what it is set to, a chevron. */
@Composable
private fun CapabilityRow(@DrawableRes icon: Int, title: String, summary: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MsIcon(icon, null, Modifier.size(NokshiSize.icon), MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
            Text(
                summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        MsIcon(UiR.drawable.ms_chevron_right, null, Modifier.size(NokshiSize.iconSmall), MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** VEXON's tip of the day: one line, changing each day, all true of the keyboard as built. */
private fun homeTips(): List<String> = listOf(
    tr(
        "Slide your thumb along the space bar to move the cursor.",
        "স্পেস বারে আঙুল টেনে কার্সর সরাতে পারেন।",
    ),
    tr(
        "Slide left from ⌫ to delete whole words at once.",
        "⌫ থেকে বাঁয়ে টানলে পুরো শব্দ একসাথে মুছে যায়।",
    ),
    tr(
        "Hold a key to see the characters hidden under it.",
        "কী চেপে ধরলে তার নিচের লুকানো অক্ষরগুলো দেখা যায়।",
    ),
    tr(
        "Save a line you write every day as a snippet, then type its @shortcut and space.",
        "রোজ লেখেন এমন লাইন স্নিপেটে রাখুন; তারপর তার @শর্টকাট লিখে স্পেস চাপুন।",
    ),
    tr(
        "In Avro, other spellings show in the bar above the keys. Tap the one you want.",
        "অভ্রে অন্য বানানগুলো কী-গুলোর ওপরের বারে দেখায়। পছন্দেরটায় ট্যাপ করুন।",
    ),
    tr(
        "Everything you type stays on your phone. No ads, no account.",
        "আপনার লেখা আপনার ফোনেই থাকে। বিজ্ঞাপন নেই, অ্যাকাউন্ট লাগে না।",
    ),
)

/** "English" / "ইংরেজি" and the Bangla layouts' short names (অভ্র, জাতীয়, প্রভাত). */
private fun shortName(id: LayoutId): String = if (id == LayoutId.ENGLISH) tr("English", "ইংরেজি") else id.shortLabel

fun layoutBadge(id: LayoutId): String = when (id) {
    LayoutId.ENGLISH -> "En"
    LayoutId.AVRO -> "অ"
    LayoutId.NATIONAL -> "জা"
    LayoutId.PROBHAT -> "প্র"
    LayoutId.GBOARD -> "বা"
    LayoutId.BORNOKROMIK -> "বর্ণ"; LayoutId.NATIONAL_2018 -> "জা১৮"; LayoutId.ARABIC_HARAKAT -> "ع"; LayoutId.HINDI -> "हि"; LayoutId.URDU -> "اُ"; LayoutId.SANSKRIT -> "सं"; LayoutId.NEPALI -> "ने"; LayoutId.CHAKMA -> "𑄌"; LayoutId.SYLHETI -> "ꠍ"; LayoutId.GERMAN -> "DE"; LayoutId.SPANISH -> "ES"; LayoutId.PORTUGUESE -> "PT"; LayoutId.CHINESE -> "中"; LayoutId.JAPANESE -> "日"
}
