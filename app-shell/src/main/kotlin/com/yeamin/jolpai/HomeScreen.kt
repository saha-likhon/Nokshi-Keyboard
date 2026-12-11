package com.yeamin.jolpai

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yeamin.jolpai.core.model.LayoutId
import com.yeamin.jolpai.core.settings.KeyboardSettings
import com.yeamin.jolpai.theme.KeyboardTheme
import com.yeamin.jolpai.ui.KeyboardPalette
import com.yeamin.jolpai.ui.R as UiR
import com.likhon.nokshikeyboard.R

/**
 * Nokshi's home tab — deliberately light, because the bottom nav now carries থিম, স্নিপেট and
 * সেটিংস as their own tabs:
 *
 * - A compact brand header (needle icon, নকশী কিবোর্ড, tagline, setup status) — not a big hero.
 * - Search, then the guided 3-step setup while it is unfinished; once done, a slim status row.
 * - One preview of the theme in use, tapping through to the থিম tab.
 * - Four quick cards for the things people open most. Everything else lives in the সেটিংস tab.
 * The keyboard itself (typing UI) is untouched.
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
) {
    SettingsScaffold(
        tr("Nokshi Keyboard", "নকশী কিবোর্ড"),
        onBack = null,
        actions = { LanguageSwitch(Modifier.padding(end = 12.dp)) },
    ) {
        val setupDone = setup.enabled && setup.selected
        val banglaOn = settings.enabledLayouts.any { it != LayoutId.ENGLISH }
        val stepsDone = listOf(setup.enabled, setup.selected, banglaOn).count { it }

        BrandHeader(setupDone)
        SearchPill { onOpen(Destination.SEARCH) }

        // An update the automatic check found: the same card About shows, so it can be
        // installed from home. Nothing here while up to date (the About page keeps the
        // manual "Check for updates" row).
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
            // Guided setup: three numbered steps, with progress. Always visible until done,
            // so a new user sees exactly what is left; once done it disappears from home.
            SetupStepsCard(
                setup = setup,
                banglaOn = banglaOn,
                stepsDone = stepsDone,
                onOpenKeyboardSettings = onOpenKeyboardSettings,
                onPickKeyboard = onPickKeyboard,
                onOpenLayouts = { onOpen(Destination.LANGUAGES) },
            )
        } else {
            SetupDoneRow(onPickKeyboard)
        }

        // The theme in use, as one preview card — tap to change it in the থিম tab.
        val active = themes.firstOrNull { it.id == activeThemeId }
        if (active != null) {
            SectionTitle(
                tr("Theme", "থিম"),
                tr("Change", "বদলান"),
            ) { onOpen(Destination.THEMES) }
            ActiveThemeCard(theme = active, displayName = themeName) { onOpen(Destination.THEMES) }
        }

        // The four things people open most — the rest is one tap away in the সেটিংস tab.
        SectionTitle(tr("Quick settings", "দ্রুত সেটিংস"), null, null)
        CardRow {
            NokshiCard(
                tr("Language & layout", "ভাষা ও লেআউট"),
                settings.enabledLayouts.joinToString(" · ") { shortName(it) },
                UiR.drawable.ms_language,
            ) { onOpen(Destination.LANGUAGES) }
            NokshiCard(
                tr("Typing", "টাইপিং"),
                tr("Capitals, full stop, swipe and hold", "বড় হাতের অক্ষর, দাঁড়ি, সোয়াইপ ও চেপে ধরা"),
                UiR.drawable.ms_keyboard,
            ) { onOpen(Destination.TYPING) }
        }
        CardRow {
            NokshiCard(
                tr("Clipboard & snippets", "ক্লিপবোর্ড ও স্নিপেট"),
                if (settings.clipboardHistory) tr("Copy history on", "কপির ইতিহাস চালু") else tr("Copy history off", "কপির ইতিহাস বন্ধ"),
                UiR.drawable.ms_content_paste,
            ) { onOpen(Destination.CLIPBOARD_SETTINGS) }
            NokshiCard(
                tr("How to use", "কীভাবে ব্যবহার করবেন"),
                tr("Five steps, in simple Bangla", "সহজ বাংলায় পাঁচটি ধাপ"),
                UiR.drawable.ms_lightbulb,
            ) { onOpen(Destination.TUTORIAL) }
        }
    }
}

/** Compact brand header: needle icon, name, tagline, and a setup-status pill. */
@Composable
private fun BrandHeader(setupDone: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF174B36)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(52.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                tr("Nokshi Keyboard", "নকশী কিবোর্ড"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                tr("Our own keyboard — Bangla, simple, beautiful", "আমাদের নিজের কিবোর্ড — বাংলা, সহজ, সুন্দর"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = if (setupDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Text(
                if (setupDone) tr("Ready", "তৈরি") else tr("Setup left", "সেটআপ বাকি"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (setupDone) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
    // A kantha-stitch divider: short red dashes.
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(12) {
            Box(
                Modifier
                    .size(width = 14.dp, height = 3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFA83232)),
            )
        }
    }
}

/** Slim status row once setup is done: a check, and a button to switch keyboards. */
@Composable
private fun SetupDoneRow(onPickKeyboard: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MsIcon(UiR.drawable.ms_check, null, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(
                tr("Nokshi is your keyboard", "নকশী কিবোর্ড এখন আপনার কীবোর্ড"),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onPickKeyboard) { Text(tr("Switch", "বদলান")) }
        }
    }
}

/** Guided setup: three numbered steps with progress, and a switch button once ready. */
@Composable
private fun SetupStepsCard(
    setup: SetupStatus,
    banglaOn: Boolean,
    stepsDone: Int,
    onOpenKeyboardSettings: () -> Unit,
    onPickKeyboard: () -> Unit,
    onOpenLayouts: () -> Unit,
) {
    val ready = setup.enabled && setup.selected
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("Set up in 3 steps", "৩ ধাপে সেটআপ করুন"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        tr("Step $stepsDone/3", "ধাপ ${num(stepsDone)}/৩"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            SetupStep(
                1,
                tr("Turn on Nokshi Keyboard", "নকশী কিবোর্ড চালু করুন"),
                tr(
                    "Switch on “${DevTools.keyboardName}” in the list. Android shows a warning; Nokshi keeps everything on your phone.",
                    "তালিকায় “${DevTools.keyboardName}” চালু করুন। অ্যান্ড্রয়েড একটা সতর্কবার্তা দেখাবে; নকশী কিবোর্ড সব কিছু আপনার ফোনেই রাখে।",
                ),
                setup.enabled,
                tr("Open keyboard list", "কীবোর্ডের তালিকা খুলুন"),
                onOpenKeyboardSettings,
                enabled = true,
            )
            SetupStep(
                2,
                tr("Choose Nokshi", "নকশী কিবোর্ড বেছে নিন"),
                tr("Pick “${DevTools.keyboardName}” in the keyboard chooser.", "কীবোর্ডের তালিকা থেকে “${DevTools.keyboardName}” বেছে নিন।"),
                setup.selected,
                tr("Choose keyboard", "কীবোর্ড বেছে নিন"),
                onPickKeyboard,
                enabled = setup.enabled,
                help = tr("List empty? Set it in keyboard settings", "তালিকা খালি? কীবোর্ড সেটিংস থেকে বেছে নিন") to onOpenKeyboardSettings,
            )
            SetupStep(
                3,
                tr("Pick your layout", "লেআউট বেছে নিন"),
                tr("জাতীয়, Avro or প্রভাত — whichever you like writing with.", "জাতীয়, Avro না প্রভাত — যেটা দিয়ে লিখতে ভালো লাগে।"),
                banglaOn,
                tr("Choose layout", "লেআউট বেছে নিন"),
                onOpenLayouts,
                enabled = setup.enabled,
            )
            if (ready) {
                Button(onClick = onPickKeyboard, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text(tr("Switch keyboard", "কীবোর্ড বদলান"))
                }
            }
        }
    }
}

/** A section heading with an optional "see all" action on the right. */
@Composable
private fun SectionTitle(title: String, action: String?, onAction: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        if (action != null && onAction != null) {
            Text(
                action,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onAction() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

/** The theme in use: a mini keyboard drawn in its colours, its name, and a "change" hint. */
@Composable
private fun ActiveThemeCard(theme: KeyboardTheme, displayName: String, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.97f else 1f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "themePress",
    )
    Surface(
        onClick = onClick,
        interactionSource = source,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NokshiMiniKeyboard(theme, Modifier.fillMaxWidth().aspectRatio(2.6f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                    Text(
                        tr("In use", "চালু আছে"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

/** A small keyboard drawn in [theme]'s colours: background, three rows of keys, accent Enter. */
@Composable
private fun NokshiMiniKeyboard(theme: KeyboardTheme, modifier: Modifier) {
    val context = LocalContext.current
    val palette = remember(theme, context) { KeyboardPalette.resolveDynamic(context, theme) }
    Canvas(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        val bg = palette.backgroundEnd?.let {
            Brush.verticalGradient(listOf(Color(palette.background), Color(it)))
        } ?: Brush.verticalGradient(listOf(Color(palette.background), Color(palette.background)))
        drawRect(bg)
        palette.glows.forEach { g ->
            val center = Offset(g.x * size.width, g.y * size.height)
            val radius = (g.radius * size.width).coerceAtLeast(1f)
            drawCircle(
                Brush.radialGradient(listOf(Color(g.color), Color(g.color).copy(alpha = 0f)), center, radius),
                radius,
                center,
            )
        }
        val pad = size.width * 0.06f
        val gap = size.width * 0.025f
        val rowHeight = (size.height - 2 * pad - 2 * gap) / 3
        val corner = CornerRadius((palette.keyRadiusDp.dp.toPx() / 2.5f).coerceAtMost(rowHeight / 2.5f))
        fun row(index: Int, units: List<Pair<Float, Int>>) {
            val total = units.sumOf { it.first.toDouble() }.toFloat()
            val unit = (size.width - 2 * pad - gap * (units.size - 1)) / total
            var x = pad
            val y = pad + index * (rowHeight + gap)
            units.forEach { (w, colour) ->
                drawRoundRect(Color(colour), Offset(x, y), Size(w * unit, rowHeight), corner)
                x += w * unit + gap
            }
        }
        val letter = 1f to palette.key
        row(0, List(6) { letter })
        row(1, List(6) { letter })
        row(2, listOf(1f to palette.functionKey, 3f to palette.key, 1f to palette.functionKey, 1f to palette.accent))
    }
}

/** Two cards side by side, both as tall as the taller one. */
@Composable
private fun CardRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/**
 * One large settings card: a rounded-square deep-green icon tile, then a Bengali title and
 * what it is set to now. Rounded-square tiles (not circles) and the taller card shape are
 * what make this read as Nokshi, not Jolpai's tile grid.
 */
@Composable
private fun RowScope.NokshiCard(
    title: String,
    summary: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "cardPress",
    )
    Surface(
        onClick = onClick,
        interactionSource = source,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF174B36)),
                contentAlignment = Alignment.Center,
            ) {
                MsIcon(icon, null, Modifier.size(28.dp), Color(0xFFF4E8D0))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** "English" / "ইংরেজি" and the Bangla layouts' short names (অভ্র, জাতীয়, প্রভাত). */
private fun shortName(id: LayoutId): String = if (id == LayoutId.ENGLISH) tr("English", "ইংরেজি") else id.shortLabel

@Composable
internal fun SetupStep(
    number: Int, title: String, detail: String, done: Boolean, action: String, onAction: () -> Unit, enabled: Boolean,
    help: Pair<String, () -> Unit>? = null,
) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(28.dp),
        ) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                if (done) {
                    MsIcon(UiR.drawable.ms_check, tr("Done", "হয়ে গেছে"), Modifier.size(18.dp), MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(num(number), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (!done) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onAction, enabled = enabled) { Text(action) }
                if (help != null) TextButton(onClick = help.second, enabled = enabled) { Text(help.first) }
            }
        }
    }
}

fun layoutBadge(id: LayoutId): String = when (id) {
    LayoutId.ENGLISH -> "En"
    LayoutId.AVRO -> "অ"
    LayoutId.NATIONAL -> "জা"
    LayoutId.PROBHAT -> "প্র"
    LayoutId.GBOARD -> "বা"
    LayoutId.SANSKRIT -> "सं"
}
