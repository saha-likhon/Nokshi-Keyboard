package com.yeamin.jolpai

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likhon.nokshikeyboard.R
import kotlinx.coroutines.delay

/** The opening tagline, verbatim as the user wrote it. */
internal const val OPENING_TAGLINE = "লিখুন নিজের মতো, বাংলার টানে"

/** How long the opening stays up on its own before it gets out of the way. */
private const val INTRO_AUTO_MS = 1800L

/**
 * The opening interface (v1.0.4), redesigned: the whole screen is Nil indigo (the same in Light and
 * কাজল), VEXON large in the middle, the name in Tiro Bangla, a turmeric running stitch, the tagline,
 * and one red "শুরু করুন". Red on indigo is low-contrast, so the button gets a thin khadi edge.
 *
 * Behaviour is unchanged: it is only an overlay in MainActivity (never in the keyboard service),
 * leaves on its own after [INTRO_AUTO_MS], a tap anywhere leaves at once, Back leaves too — the
 * welcome/home underneath is already composed, so nothing ever blocks the user.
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
        Box(
            Modifier
                .fillMaxSize()
                .background(n.hero)
                // The whole screen is the tap target, with no ripple over the art.
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() }
                .systemBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // VEXON, the ghost guide — large.
                Image(
                    painterResource(R.drawable.vexon_ghost),
                    contentDescription = null,
                    modifier = Modifier.size(168.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    tr("Nokshi Keyboard", "নকশী কিবোর্ড"),
                    style = MaterialTheme.typography.displayLarge,
                    color = n.onHero,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                // The running stitch, in turmeric.
                StitchDivider(Modifier.width(160.dp), color = n.stitch)
                Spacer(Modifier.height(16.dp))
                Text(
                    OPENING_TAGLINE,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 32.sp),
                    color = n.onHero,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(40.dp))
                PrimaryActionButton(
                    text = tr("Get started", "শুরু করুন"),
                    onClick = onDismiss,
                    edge = n.onHero.copy(alpha = 0.55f),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    tr("Tap anywhere to continue", "ট্যাপ করলেই এগিয়ে যাবেন"),
                    style = MaterialTheme.typography.bodySmall,
                    color = n.onHeroMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
