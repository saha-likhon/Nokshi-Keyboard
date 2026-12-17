package com.likhon.nokshikeyboard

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

/** Corner radii: 6 · 8 · 12 · 16 · 24. Keys are rounded rectangles, never pills. */
val NokshiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** The keycap: every pressable thing has a firm lip under it, like a key. */
object NokshiKey {
    val lip = 4.dp
    val lipSmall = 3.dp
    val radius = 14.dp
    val radiusSmall = 10.dp
}
