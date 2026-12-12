package com.yeamin.jolpai

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Spacing steps: 4 · 8 · 12 · 16 · 24 · 32. */
object NokshiSpace {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    /** Side margin of every page. */
    val page = 16.dp
}

/** Touch targets and icon sizes (first-time smartphone users: nothing under 44 dp, main buttons 56 dp). */
object NokshiSize {
    val touch = 48.dp
    val chip = 44.dp
    val button = 56.dp
    val icon = 24.dp
    val iconSmall = 20.dp
    val navPillWidth = 60.dp
    val navPillHeight = 32.dp
}

/** Elevation: none. Depth comes from tone and dashed stitch lines. Only sheets and dialogs lift. */
object NokshiElevation {
    val flat = 0.dp
    val sheet = 6.dp
}

/** Corner radii: 8 · 10 · 16 · 22 · 28, plus full pills (CircleShape) for buttons and chips. */
val NokshiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
