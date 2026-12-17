package com.likhon.nokshikeyboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likhon.nokshikeyboard.R
import kotlinx.coroutines.delay

/** The opening tagline, verbatim as the user wrote it. */
internal const val OPENING_TAGLINE = "লিখুন নিজের মতো, বাংলার টানে"

/** How long the opening stays up on its own before it gets out of the way. */
private const val INTRO_AUTO_MS = 1800L

/**
 * The opening interface, keycap layout: the screen is the plum hero ground, read top to bottom as
 * a keyboard would be: three big keycaps spell ন ক শী with VEXON peeking from the right, the app
 * name and tagline set left-aligned under them, and one orange key (শুরু করুন) pinned at the bottom
 * where the thumb is.
 *
 * Behaviour is unchanged: an overlay in MainActivity only, leaves on its own after [INTRO_AUTO_MS],
 * a tap anywhere leaves at once, Back leaves too.
 */
@Composable
fun IntroOverlay(visible: Boolean, onDismiss: () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300)),
        exit = fadeOut(tween(300)),
        modifier = Modifier.fillMaxSize(),
    ) {
        BackHandler { onDismiss() }
        LaunchedEffect(Unit) {
            delay(INTRO_AUTO_MS)
            onDismiss()
        }
        val n = MaterialTheme.nokshi
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(n.hero)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() }
                .systemBarsPadding(),
        ) {
            val compact = maxHeight < 600.dp
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OpeningKey("ন", n.onHero, if (compact) 56.dp else 68.dp)
                        OpeningKey("ক", n.onHero, if (compact) 56.dp else 68.dp)
                        OpeningKey("শী", n.onHero, if (compact) 56.dp else 68.dp)
                    }
                    Spacer(Modifier.weight(1f))
                    KgVexon(size = if (compact) 76.dp else 104.dp, shadow = false, winter = true)
                }
                Spacer(Modifier.height(if (compact) 20.dp else 36.dp))
                Text(
                    tr("Nokshi Keyboard", "নকশী কিবোর্ড"),
                    style = MaterialTheme.typography.displayLarge,
                    color = n.onHero,
                )
                Spacer(Modifier.height(8.dp))
                // The marigold running stitch, now short and left-aligned under the name.
                StitchDivider(Modifier.width(96.dp), color = n.stitch)
                Spacer(Modifier.height(16.dp))
                Text(
                    OPENING_TAGLINE,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 32.sp),
                    color = n.onHeroMuted,
                )
                Spacer(Modifier.weight(1f))
                PrimaryActionButton(
                    text = tr("Get started", "শুরু করুন"),
                    onClick = onDismiss,
                    edge = n.onHero.copy(alpha = 0.55f),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    tr("Tap anywhere to continue", "ট্যাপ করলেই এগিয়ে যাবেন"),
                    style = MaterialTheme.typography.bodySmall,
                    color = n.onHeroMuted,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** One big decorative keycap of the opening: a letter on a lifted key with a dark lip. */
@Composable
private fun OpeningKey(letter: String, ink: Color, size: androidx.compose.ui.unit.Dp) {
    val radius = 16.dp
    Box(
        Modifier
            .size(size)
            .drawBehind {
                drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(0f, 5.dp.toPx()), this.size, CornerRadius(radius.toPx()))
            }
            .clip(RoundedCornerShape(radius))
            .background(ink.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letter,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, lineHeight = 44.sp),
            color = ink,
        )
    }
}
