package com.yeamin.jolpai

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.yeamin.jolpai.ui.R as UiR

/*
 * Nokshi's settings design layer, in the Nokshi system (NokshiColors / NokshiType / NokshiTokens /
 * NokshiComponents). Every settings screen in the app is built from these few pieces, so
 * replacing this one file restyles all of them without touching their logic:
 *
 *  - SettingsScaffold  a quiet top bar (Tiro Bangla title on tab roots, Anek on sub-pages, a round
 *                      48 dp back button) that grows a running-stitch line once you scroll.
 *  - SettingsGroup     an indigo section label, then a flat list: no card, no fill, rows
 *                      separated by a dashed stitch hairline.
 *  - rows              64 dp, a line icon in indigo, a title, a state subtitle, a chevron or a
 *                      control. Switches are leaf green when on (পাতা = "on").
 *  - SettingsChoice    outlined stitch chips, filled indigo when selected.
 *
 * Page margin is 16 dp (the scaffold); rows add 4 dp of their own, so row text starts at 20 dp.
 * Anything you place by hand inside a group should use [GroupContentPadding].
 */

/** A Material Symbol from keyboard-ui's drawables. */
@Composable
fun MsIcon(@DrawableRes res: Int, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) =
    Icon(painterResource(res), contentDescription, modifier, tint)

/**
 * A settings screen: title bar, then [content] in a column with the standard 16 dp side margins.
 * [scrollable] false lets the content hold its own lazy list (give that list `Modifier.weight(1f)`).
 * [onBack] null means a tab root: the title is set large in Tiro Bangla and there is no back arrow.
 */
@Composable
fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)?,
    scrollable: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val showStitch by remember(scrollable) { derivedStateOf { !scrollable || scrollState.value > 0 } }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { NokshiTopBar(title, onBack, actions, showStitch) },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .imePadding()
                .fillMaxSize()
                .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier)
                .padding(horizontal = NokshiSpace.page),
        ) {
            content()
            // Room under the last row for the floating "try the keyboard" button.
            if (scrollable) Spacer(Modifier.height(FabClearance))
        }
    }
}

@Composable
private fun NokshiTopBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit, showStitch: Boolean) {
    val cs = MaterialTheme.colorScheme
    Surface(color = cs.surface) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(start = if (onBack != null) 4.dp else NokshiSpace.page, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.size(NokshiSize.touch)) {
                        MsIcon(UiR.drawable.ms_arrow_back, tr("Back", "পেছনে"), tint = cs.primary)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    title,
                    modifier = Modifier.weight(1f),
                    style = if (onBack == null) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleLarge,
                    color = cs.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                actions()
            }
            if (showStitch) StitchDivider(Modifier.padding(horizontal = NokshiSpace.page)) else Spacer(Modifier.height(1.5.dp))
        }
    }
}

/**
 * A titled, flat list of rows. Each row is followed by a running-stitch hairline (drawn here, so
 * hand-made rows inside a group get one too). The [tone] only tints the icons: indigo for
 * PRIMARY and SECONDARY, turmeric-brown for TERTIARY.
 */
@Composable
fun SettingsGroup(title: String? = null, tone: GroupTone = GroupTone.SECONDARY, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalGroupTone provides tone) {
        Column(Modifier.fillMaxWidth()) {
            if (title != null) SectionLabel(title) else Spacer(Modifier.height(NokshiSpace.s))
            // `content` needs a ColumnScope; the enclosing Column supplies it as the implicit receiver.
            StitchedLayout { content() }
        }
    }
}

/** Stacks its children like a Column and draws a dashed hairline under each one. */
@Composable
private fun StitchedLayout(content: @Composable () -> Unit) {
    val dash = MaterialTheme.nokshi.dash
    val lines = remember { ArrayList<Float>() }
    Layout(
        content = content,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                val effect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))
                lines.forEach { y ->
                    drawLine(dash, Offset(0f, y - stroke / 2f), Offset(size.width, y - stroke / 2f), stroke, StrokeCap.Round, effect)
                }
            },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val childConstraints = Constraints(minWidth = width, maxWidth = width, minHeight = 0, maxHeight = constraints.maxHeight)
        val placeables = measurables.map { it.measure(childConstraints) }
        lines.clear()
        var total = 0
        placeables.forEach { total += it.height; lines.add(total.toFloat()) }
        layout(width, total) {
            var top = 0
            placeables.forEach { it.placeRelative(0, top); top += it.height }
        }
    }
}

/** Colour family for a group's icons. */
enum class GroupTone { PRIMARY, SECONDARY, TERTIARY }

val LocalGroupTone = compositionLocalOf { GroupTone.SECONDARY }

@Composable
private fun toneTint(tone: GroupTone): Color = with(MaterialTheme.colorScheme) {
    if (tone == GroupTone.TERTIARY) tertiary else primary
}

/**
 * The line icon that leads each row, in a 40 dp slot (so titles line up at 56 dp from the row
 * start). No filled tile any more: Nokshi's icons are drawn as thread, not stamped as badges.
 * [container] stays available for the rare row that wants a tint behind the icon.
 */
@Composable
fun IconBadge(
    @DrawableRes icon: Int,
    container: Color = Color.Transparent,
    tint: Color = toneTint(LocalGroupTone.current),
    size: Int = 40,
) {
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        MsIcon(icon, null, Modifier.size(NokshiSize.icon), tint)
    }
}

/** The on/off switch: leaf green when on, a quiet outline when off. */
@Composable
fun NokshiSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)? = null, enabled: Boolean = true) {
    val n = MaterialTheme.nokshi
    val cs = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = n.onOk,
            checkedTrackColor = n.ok,
            checkedBorderColor = n.ok,
            uncheckedThumbColor = cs.outline,
            uncheckedTrackColor = cs.surfaceVariant,
            uncheckedBorderColor = cs.outline,
        ),
    )
}

/** Row layout shared by every item: icon, title + state subtitle, trailing control. 64 dp minimum. */
@Composable
private fun RowBody(
    @DrawableRes icon: Int?,
    title: String,
    summary: String?,
    enabled: Boolean,
    modifier: Modifier,
    trailing: @Composable (() -> Unit)?,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .alpha(if (enabled) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconBadge(icon)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
            if (!summary.isNullOrEmpty()) {
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** A row that opens something: line icon, title, state subtitle and a chevron. */
@Composable
fun SettingsItem(
    title: String,
    summary: String? = null,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
    showChevron: Boolean = true,
    trailing: @Composable (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    RowBody(
        icon, title, summary, enabled,
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        trailing ?: if (showChevron) {
            { MsIcon(UiR.drawable.ms_chevron_right, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            null
        },
    )
}

/** A row that only shows something (a name, a fact): same look as [SettingsItem], not tappable. */
@Composable
fun SettingsInfo(title: String, summary: String? = null, @DrawableRes icon: Int? = null) {
    RowBody(icon, title, summary, true, Modifier, null)
}

/** An on/off setting: the whole row toggles. */
@Composable
fun SettingsSwitch(
    title: String,
    summary: String? = null,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
) {
    RowBody(
        icon, title, summary, enabled,
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
    ) { NokshiSwitch(checked = checked, enabled = enabled) }
}

/**
 * One choice of a few, in a single row: icon, title and a short explanation, with the choices as
 * stitch-outlined chips underneath (the chosen one filled indigo). It replaces a group of radio
 * rows plus a separate note, so a page shows the same options in less space.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> SettingsChoice(
    title: String,
    summary: String?,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .alpha(if (enabled) 1f else 0.45f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                IconBadge(icon)
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
                if (!summary.isNullOrEmpty()) {
                    Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        // Choices line up with the title, past the icon slot (40 dp + 16 dp gap).
        val indent = if (icon != null) Modifier.padding(start = 56.dp) else Modifier
        FlowRow(
            indent,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { (value, label) ->
                NokshiChip(label, value == selected, onClick = { if (enabled) onSelect(value) })
            }
        }
    }
}

/** One choice of several: the whole row selects. */
@Composable
fun SettingsRadio(title: String, summary: String? = null, selected: Boolean, enabled: Boolean = true, onSelect: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = 56.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .alpha(if (enabled) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (summary != null) Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Explanatory text under a group or at the top of a screen. */
@Composable
fun SettingsNote(text: String, modifier: Modifier = Modifier) =
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 8.dp),
    )

/** Space to leave under a page's last row so the floating keyboard button never covers it. */
val FabClearance = 96.dp

/** Padding for text and controls placed directly inside a [SettingsGroup]. */
val GroupContentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
