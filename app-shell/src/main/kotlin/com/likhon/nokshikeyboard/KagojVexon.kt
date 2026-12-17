package com.likhon.nokshikeyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/*
 * Shared Kagoj pieces used by the screens in this pack. Everything here reads only
 * MaterialTheme.colorScheme (outlineVariant = hairline, primary = the one accent), so it follows
 * whichever light / dark Kagoj palette is installed. Names start with "Kg" so they cannot clash
 * with the design-system files.
 */

/** The hairline rule: 1 dp, outlineVariant. Used between rows instead of cards and shadows. */
@Composable
fun KgRule(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

// VEXON's fixed ink colours: he is a white ghost with a black outline on any surface, light or dark.
private val VexonBody = Color(0xFFE9E9E9)
private val VexonShade = Color(0xFFC8C8C8)
private val VexonInk = Color(0xFF101010)
private val VexonMouth = Color(0xFF9E3B3B)

/**
 * VEXON, the guide: a white ghost with a dome head, two huge round black eyes (white ring, small
 * highlight), a tiny worried mouth, two little wing-arms and a zigzag bottom edge. Drawn as a
 * vector (no image file), 100 × 130 design units scaled to [size] wide.
 */
@Composable
fun KgVexon(modifier: Modifier = Modifier, size: Dp = 96.dp, shadow: Boolean = true, winter: Boolean = false) {
    val description = tr("VEXON, your guide", "ভেক্সন, আপনার গাইড")
    Canvas(
        modifier
            .size(size, size * 1.3f)
            .semantics { contentDescription = description },
    ) {
        val s = this.size.width / 100f
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        val line = Stroke(width = 3.2f * s, join = StrokeJoin.Round, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        val thin = Stroke(width = 2.2f * s, join = StrokeJoin.Round, cap = androidx.compose.ui.graphics.StrokeCap.Round)

        if (shadow) {
            drawOval(
                color = Color.Black.copy(alpha = 0.12f),
                topLeft = p(26f, 123f),
                size = Size(48f * s, 5f * s),
            )
        }

        // Little wing-arms, drawn first so the body outline sits over the joint.
        fun arm(mirror: Boolean): Path {
            fun x(v: Float) = (if (mirror) 100f - v else v) * s
            return Path().apply {
                moveTo(x(22f), 93f * s)
                cubicTo(x(14f), 96f * s, x(7f), 91f * s, x(5f), 82f * s)
                cubicTo(x(11f), 79f * s, x(17f), 82f * s, x(22f), 85f * s)
                close()
            }
        }
        for (m in listOf(false, true)) {
            val a = arm(m)
            drawPath(a, VexonBody, style = Fill)
            drawPath(a, VexonInk, style = thin)
        }

        // Body: dome head, straight sides, zigzag hem with five tips.
        val body = Path().apply {
            moveTo(p(20f, 110f).x, p(20f, 110f).y)
            lineTo(20f * s, 40f * s)
            arcTo(Rect(20f * s, 12f * s, 80f * s, 68f * s), 180f, 180f, false)
            lineTo(80f * s, 110f * s)
            var up = false
            var x = 74f
            while (x >= 20f) {
                lineTo(x * s, (if (up) 110f else 120f) * s)
                up = !up
                x -= 6f
            }
            close()
        }
        drawPath(body, VexonBody, style = Fill)
        clipPath(body) {
            // Soft shade down the left side and in the hem valleys.
            drawRect(VexonShade, topLeft = p(20f, 0f), size = Size(7f * s, 130f * s))
            drawRect(VexonShade.copy(alpha = 0.7f), topLeft = p(20f, 109f), size = Size(60f * s, 3f * s))
        }
        drawPath(body, VexonInk, style = line)

        // Eyes: shaded socket, white ring, big black pupil, one white highlight wedge.
        for (cx in listOf(37f, 63f)) {
            val cy = 66f
            drawCircle(VexonShade, radius = 12f * s, center = p(cx, cy + 2f))
            drawCircle(Color.White, radius = 11.5f * s, center = p(cx, cy))
            drawCircle(VexonInk, radius = 11.5f * s, center = p(cx, cy), style = thin)
            drawCircle(VexonInk, radius = 8.4f * s, center = p(cx + 0.6f, cy + 0.6f))
            val glint = Path().apply {
                moveTo((cx - 6f) * s, (cy + 4.8f) * s)
                lineTo((cx - 0.2f) * s, (cy + 0.2f) * s)
                lineTo((cx - 1.2f) * s, (cy + 5.2f) * s)
                close()
            }
            drawPath(glint, Color.White, style = Fill)
        }

        if (winter) {
            drawArc(Color(0xFFBE2D2D), 180f, 180f, false, topLeft = p(18f, 8f), size = Size(64f * s, 52f * s), style = Stroke(width = 13f * s))
            drawCircle(Color.White, radius = 7f * s, center = p(50f, 6f))
            drawCircle(VexonInk, radius = 7f * s, center = p(50f, 6f), style = thin)
        }

        // Tiny mouth.
        val mouth = Path().apply {
            moveTo(46f * s, 88f * s)
            quadraticTo(46f * s, 81.5f * s, 50f * s, 81.5f * s)
            quadraticTo(54f * s, 81.5f * s, 54f * s, 88f * s)
            quadraticTo(50f * s, 85.5f * s, 46f * s, 88f * s)
            close()
        }
        drawPath(mouth, VexonMouth, style = Fill)
        drawPath(mouth, VexonInk, style = Stroke(width = 1.8f * s, join = StrokeJoin.Round))
        if (winter) {
            drawRoundRect(Color(0xFF2D6EB4), topLeft = p(18f, 96f), size = Size(64f * s, 13f * s), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * s, 6f * s))
            drawRoundRect(Color(0xFF2D6EB4), topLeft = p(64f, 106f), size = Size(13f * s, 22f * s), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f * s, 5f * s))
            for (x in listOf(28f, 42f, 56f)) {
                drawLine(Color(0xFFFFD25A), p(x, 97f), p(x, 108f), strokeWidth = 2.4f * s)
            }
        }
    }
}

/** A speech bubble with its tail on the left, pointing at VEXON. */
private class KgBubbleShape(private val radius: Dp = 14.dp, private val tail: Dp = 10.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val d = with(density) { 1.dp.toPx() }
        val r = radius.value * d
        val t = tail.value * d
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(t + r, 0f)
            lineTo(w - r, 0f)
            arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
            lineTo(w, h - r)
            arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
            lineTo(t + r, h)
            arcTo(Rect(t, h - 2 * r, t + 2 * r, h), 90f, 90f, false)
            lineTo(t, h - r - 2 * d)
            lineTo(0f, h - r - 9 * d)
            lineTo(t, h - r - 16 * d)
            lineTo(t, r)
            arcTo(Rect(t, 0f, t + 2 * r, 2 * r), 180f, 90f, false)
            close()
        }
        return Outline.Generic(path)
    }
}

/** VEXON with a speech bubble: the way he gives a tip or says something on a screen. */
@Composable
fun KgVexonSays(text: String, modifier: Modifier = Modifier, vexonSize: Dp = 64.dp) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        KgVexon(size = vexonSize)
        Spacer(Modifier.width(2.dp))
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 16.dp)
                .heightIn(min = 52.dp),
            shape = KgBubbleShape(),
            color = cs.surfaceContainer,
            contentColor = cs.onSurface,
            border = BorderStroke(1.dp, cs.outlineVariant),
        ) {
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 24.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            )
        }
    }
}
