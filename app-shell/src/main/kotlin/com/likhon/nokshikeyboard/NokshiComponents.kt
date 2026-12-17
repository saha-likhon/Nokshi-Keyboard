package com.likhon.nokshikeyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likhon.nokshikeyboard.ui.R as UiR

/*
 * Shared Nokshi components. They know only MaterialTheme.colorScheme and MaterialTheme.nokshi,
 * so they follow Light and কাজল automatically.
 */

/** The running stitch: a dashed hairline, used under list rows and between sections. */
@Composable
fun StitchDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.nokshi.dash,
    thickness: Dp = 1.5.dp,
) {
    Canvas(modifier.fillMaxWidth().height(thickness)) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = thickness.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())),
        )
    }
}

/**
 * The hero panel: an indigo block with a turmeric running-stitch frame inside it. Used once per
 * screen for the one thing that matters (Home's live keyboard preview). Children stack with 8 dp gaps.
 */
@Composable
fun StitchFrame(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val n = MaterialTheme.nokshi
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(n.hero)
            .padding(8.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRoundRect(
                        color = n.stitch.copy(alpha = 0.7f),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())),
                        ),
                    )
                }
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/**
 * The one red button of a screen: full width, 56 dp, pill, flat. Red is reserved for this — if a
 * screen needs a second button, make it [QuietButton]. [edge] draws a thin outline (used on the
 * indigo opening screen, where red on indigo needs help to read as a button).
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    edge: Color? = null,
) {
    val n = MaterialTheme.nokshi
    val shape = RoundedCornerShape(NokshiKey.radius)
    val lip = lerp(n.thread, Color.Black, 0.32f).copy(alpha = if (enabled) 1f else 0.35f)
    // The key's lip is drawn behind the button, 4 dp lower, so the key sits on it like a real keycap.
    Box(modifier.fillMaxWidth().padding(bottom = NokshiKey.lip)) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NokshiSize.button)
                .drawBehind {
                    drawRoundRect(
                        color = lip,
                        topLeft = Offset(0f, NokshiKey.lip.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(NokshiKey.radius.toPx()),
                    )
                },
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = n.thread,
                contentColor = n.onThread,
                disabledContainerColor = n.thread.copy(alpha = 0.35f),
                disabledContentColor = n.onThread.copy(alpha = 0.7f),
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            border = edge?.let { BorderStroke(1.5.dp, it) },
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text(
                text,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}

/** A quiet, text-only button (for "পরে করব", "খুলুন ›"): indigo text, 48 dp tall, no fill. */
@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = NokshiSize.touch),
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
    }
}

/** A small bold section label in indigo ("আপনার কিবোর্ড", "লেখা"). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp),
    )
}

/** A filter chip: outlined with a stitch-coloured line, filled indigo when selected. 44 dp tall. */
@Composable
fun NokshiChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val lip = if (selected) lerp(cs.primary, Color.Black, 0.3f) else MaterialTheme.nokshi.dash
    Surface(
        onClick = onClick,
        modifier = modifier
            .padding(bottom = NokshiKey.lipSmall)
            .heightIn(min = NokshiSize.chip)
            .drawBehind {
                drawRoundRect(
                    color = lip,
                    topLeft = Offset(0f, NokshiKey.lipSmall.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(NokshiKey.radiusSmall.toPx()),
                )
            },
        shape = RoundedCornerShape(NokshiKey.radiusSmall),
        color = if (selected) cs.primary else cs.surfaceContainer,
        contentColor = if (selected) cs.onPrimary else cs.onSurface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.nokshi.dash),
    ) {
        Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                maxLines = 1,
            )
        }
    }
}

/** The small turmeric tag that shows a snippet's shortcut (@as, @gm…). */
@Composable
fun ShortcutTag(text: String, modifier: Modifier = Modifier) {
    val n = MaterialTheme.nokshi
    Surface(modifier = modifier, shape = RoundedCornerShape(6.dp), color = n.stitchSoft, contentColor = n.onStitchSoft) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

/** A small round status dot (the "keyboard on" light). */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(CircleShape).background(color))
}

/**
 * The bottom navigation: হোম · থিম · স্নিপেট · সেটিংস. The active tab is a filled plum keycap
 * (not orange: orange is reserved for the one action on a screen). [tab] and [onTab] use the ids
 * "HOME", "THEMES", "SNIPPETS", "SETTINGS", as MainActivity already does.
 */
@Composable
internal fun NokshiBottomNav(tab: String, onTab: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val items = listOf(
        Triple("HOME", tr("Home", "হোম"), UiR.drawable.ms_home),
        Triple("THEMES", tr("Themes", "থিম"), UiR.drawable.ms_palette),
        Triple("SNIPPETS", tr("Snippets", "স্নিপেট"), UiR.drawable.ms_content_paste),
        Triple("SETTINGS", tr("Settings", "সেটিংস"), UiR.drawable.ms_settings),
    )
    Surface(color = cs.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column {
            HorizontalDivider(color = cs.outlineVariant)
            Row(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                items.forEach { (id, label, icon) ->
                    val selected = tab == id
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .selectable(selected = selected, role = Role.Tab, onClick = { onTab(id) })
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(NokshiSize.navPillWidth, NokshiSize.navPillHeight)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) cs.primary else Color.Transparent),
                            contentAlignment = Alignment.Center,
                        ) {
                            MsIcon(
                                icon,
                                null,
                                Modifier.size(NokshiSize.icon),
                                if (selected) cs.onPrimary else cs.onSurfaceVariant,
                            )
                        }
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
