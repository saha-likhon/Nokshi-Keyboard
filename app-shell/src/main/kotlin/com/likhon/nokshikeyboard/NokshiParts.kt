package com.likhon.nokshikeyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likhon.nokshikeyboard.ui.R as UiR

/*
 * Small shared pieces added in Batch 2 (they build only on NokshiColors / NokshiTokens /
 * NokshiComponents, and are reused by Home, Welcome and Tutorial).
 */

/** Where a numbered step is: finished (leaf green tick), the one to do now (indigo), or still ahead (outlined). */
enum class StepState { DONE, CURRENT, LATER }

/** The 32 dp numbered circle that sits on the thread. */
@Composable
fun StepMarker(number: Int, state: StepState, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val n = MaterialTheme.nokshi
    val fill: Color
    val content: Color
    val edge: Color?
    when (state) {
        StepState.DONE -> { fill = n.ok; content = n.onOk; edge = null }
        StepState.CURRENT -> { fill = cs.primary; content = cs.onPrimary; edge = null }
        StepState.LATER -> { fill = Color.Transparent; content = cs.onSurfaceVariant; edge = n.dash }
    }
    Box(
        modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(fill)
            .then(if (edge != null) Modifier.border(1.5.dp, edge, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (state == StepState.DONE) {
            MsIcon(UiR.drawable.ms_check, tr("Done", "হয়ে গেছে"), Modifier.size(18.dp), content)
        } else {
            Text(
                num(number),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = content,
            )
        }
    }
}

/**
 * Draws a dashed vertical thread behind a row, from [startY] (just under its marker) to the row's
 * bottom, at [centerX] (the marker's centre). Stack rows and the threads join into one line.
 */
fun Modifier.threadDown(color: Color, centerX: Dp = 16.dp, startY: Dp = 38.dp, width: Dp = 2.dp): Modifier =
    drawBehind {
        drawLine(
            color = color,
            start = Offset(centerX.toPx(), startY.toPx()),
            end = Offset(centerX.toPx(), size.height),
            strokeWidth = width.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
        )
    }

/**
 * The second-strongest button: an indigo outline pill, 48 dp. For screens that already have their
 * one red [PrimaryActionButton] but need another button (a step's "open the list").
 */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = NokshiSize.touch),
        enabled = enabled,
        shape = CircleShape,
        border = BorderStroke(1.5.dp, if (enabled) cs.primary else cs.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = cs.primary),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
    }
}
