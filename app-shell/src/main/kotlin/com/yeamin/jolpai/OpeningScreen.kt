package com.yeamin.jolpai

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yeamin.jolpai.ui.R as UiR
import com.likhon.nokshikeyboard.R
import kotlinx.coroutines.delay

/** The opening tagline, verbatim as the user wrote it. */
internal const val OPENING_TAGLINE = "লিখুন নিজের মতো, বাংলার টানে"

/** How long the opening stays up on its own before it gets out of the way. */
private const val INTRO_AUTO_MS = 1800L

/** Hind Siliguri, the keyboard's own font, for the opening. */
private val HindSiliguri = FontFamily(
    Font(UiR.font.hind_siliguri_regular, FontWeight.Normal),
    Font(UiR.font.hind_siliguri_medium, FontWeight.Medium),
)

/**
 * The opening interface (v1.0.4): the face of the app when it is opened — VEXON the ghost
 * guide, the name, and the tagline on deep green. It is only an overlay in MainActivity,
 * never in the keyboard service, so it shows on opening the app itself and never on a
 * keyboard popup. Quick and skippable by design: it leaves on its own after [INTRO_AUTO_MS],
 * a tap anywhere leaves at once, and Back leaves too — the welcome/home underneath is
 * already composed, so nothing ever blocks the user from the keyboard or settings.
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
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF174B36))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // VEXON, the ghost guide.
                Image(
                    painterResource(R.drawable.vexon_ghost),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "নকশী কিবোর্ড",
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Medium,
                    fontSize = 34.sp,
                    color = Color(0xFFF4E8D0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                // A kantha-stitch divider: short red dashes, as on the welcome page.
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                    repeat(12) {
                        Box(
                            Modifier
                                .size(width = 14.dp, height = 3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFA83232)),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    OPENING_TAGLINE,
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Normal,
                    fontSize = 22.sp,
                    color = Color(0xFFF4E8D0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFA83232),
                        contentColor = Color(0xFFF4E8D0),
                    ),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Text("শুরু করুন", fontFamily = HindSiliguri, fontWeight = FontWeight.Medium, fontSize = 18.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "ট্যাপ করলেই এগিয়ে যাবেন",
                    fontFamily = HindSiliguri,
                    fontSize = 13.sp,
                    color = Color(0xFFF4E8D0).copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
