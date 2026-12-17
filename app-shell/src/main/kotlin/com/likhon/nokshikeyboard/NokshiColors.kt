package com.likhon.nokshikeyboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The "keycap" palette. The app is a keyboard, so it looks like one: keys with a firm lip, a
 * paper ground, one lit key.
 *
 *  - Nil    #4B2A6E  jamun plum (kept as "Nil" so call sites stay valid) — structure: titles, icons, selected states
 *  - Khadi  #FAF7F2  warm paper — the ground
 *  - Alta   #C2410C  burnt orange — the one action key per screen, nothing else
 *  - Holud  #E8A317  marigold — shortcut tags and the stitch line
 *  - Pata   #2F7A4F  leaf — "on" / "ok"
 *  - Kajol  #14101A  aubergine-black — the dark ground
 *
 * Light is the default; Dark ("কাজল") is a choice in settings. Flat: no gradients, no blur.
 * Depth is the key lip (see NokshiKey) and tone.
 */
object NokshiBrand {
    val Nil = Color(0xFF4B2A6E)
    val Khadi = Color(0xFFFAF7F2)
    val Alta = Color(0xFFC2410C)
    val Holud = Color(0xFFE8A317)
    val Pata = Color(0xFF2F7A4F)
    val Kajol = Color(0xFF14101A)
}

/** Colours Material 3 has no role for: the thread, the stitch, "ok", the hero panel and the dashed line. */
@Immutable
class NokshiExtras(
    val thread: Color,
    val onThread: Color,
    val stitch: Color,
    val stitchSoft: Color,
    val onStitchSoft: Color,
    val ok: Color,
    val onOk: Color,
    val dash: Color,
    /** The indigo panel (Home preview, opening, speech bubbles): the same in light and dark. */
    val hero: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val heroKey: Color,
    val isDark: Boolean,
)

private val LightExtras = NokshiExtras(
    thread = Color(0xFFC2410C),
    onThread = Color(0xFFFFFFFF),
    stitch = Color(0xFFE8A317),
    stitchSoft = Color(0xFFF6D9A8),
    onStitchSoft = Color(0xFF3A2700),
    ok = Color(0xFF2F7A4F),
    onOk = Color(0xFFFFFFFF),
    dash = Color(0xFFE2D9CC),
    hero = Color(0xFF2A1740),
    onHero = Color(0xFFF5EEFB),
    onHeroMuted = Color(0xFFC9B8E0),
    heroKey = Color(0xFF4B2A6E),
    isDark = false,
)

private val DarkExtras = NokshiExtras(
    thread = Color(0xFFFF8A57),
    onThread = Color(0xFF2B1000),
    stitch = Color(0xFFF2B33D),
    stitchSoft = Color(0xFF4A3512),
    onStitchSoft = Color(0xFFFBE6B0),
    ok = Color(0xFF7FD0A0),
    onOk = Color(0xFF14101A),
    dash = Color(0xFF2D2538),
    hero = Color(0xFF241438),
    onHero = Color(0xFFF5EEFB),
    onHeroMuted = Color(0xFFC9B8E0),
    heroKey = Color(0xFF4B2A6E),
    isDark = true,
)

val LocalNokshi = staticCompositionLocalOf { LightExtras }

/** `MaterialTheme.nokshi.thread`, `.stitch`, `.ok`, `.dash`… */
val MaterialTheme.nokshi: NokshiExtras
    @Composable @ReadOnlyComposable get() = LocalNokshi.current

private val NokshiDark = darkColorScheme(
    primary = Color(0xFFD2BDF0),
    onPrimary = Color(0xFF2A1240),
    primaryContainer = Color(0xFF33254A),
    onPrimaryContainer = Color(0xFFEADFF5),
    inversePrimary = Color(0xFF4B2A6E),

    secondary = Color(0xFFC4BBD0),
    onSecondary = Color(0xFF251C30),
    secondaryContainer = Color(0xFF2B2237),
    onSecondaryContainer = Color(0xFFE3DCEC),

    tertiary = Color(0xFFF0BC4E),
    onTertiary = Color(0xFF3A2700),
    tertiaryContainer = Color(0xFF4A3A12),
    onTertiaryContainer = Color(0xFFFBE6B0),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    background = Color(0xFF14101A),
    onBackground = Color(0xFFF2ECF7),
    surface = Color(0xFF14101A),
    onSurface = Color(0xFFF2ECF7),
    surfaceVariant = Color(0xFF2B2237),
    onSurfaceVariant = Color(0xFFA89FB4),
    surfaceTint = Color(0xFFD2BDF0),
    inverseSurface = Color(0xFFF2ECF7),
    inverseOnSurface = Color(0xFF1E1827),

    surfaceDim = Color(0xFF14101A),
    surfaceBright = Color(0xFF2D2538),
    surfaceContainerLowest = Color(0xFF0F0C14),
    surfaceContainerLow = Color(0xFF191421),
    surfaceContainer = Color(0xFF1E1827),
    surfaceContainerHigh = Color(0xFF261E31),
    surfaceContainerHighest = Color(0xFF30273D),

    outline = Color(0xFF7D748A),
    outlineVariant = Color(0xFF2D2538),
    scrim = Color(0xFF000000),
)

private val NokshiLight = lightColorScheme(
    primary = Color(0xFF4B2A6E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADFF5),
    onPrimaryContainer = Color(0xFF2A1240),
    inversePrimary = Color(0xFFD2BDF0),

    secondary = Color(0xFF665A78),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE5D8),
    onSecondaryContainer = Color(0xFF4B2A6E),

    tertiary = Color(0xFF8A5F00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF6D9A8),
    onTertiaryContainer = Color(0xFF3A2700),

    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),

    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF1D1722),
    surface = Color(0xFFFAF7F2),
    onSurface = Color(0xFF1D1722),
    surfaceVariant = Color(0xFFEFE8DC),
    onSurfaceVariant = Color(0xFF6B6275),
    surfaceTint = Color(0xFF4B2A6E),
    inverseSurface = Color(0xFF2A1740),
    inverseOnSurface = Color(0xFFF5EEFB),

    surfaceDim = Color(0xFFEFE8DC),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F0E7),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF1EBE0),
    surfaceContainerHighest = Color(0xFFEAE2D5),

    outline = Color(0xFF857B90),
    outlineVariant = Color(0xFFE2D9CC),
    scrim = Color(0xFF000000),
)

/** Background colour of the app window (also used for the launch screen). */
fun NokshiBackground(dark: Boolean): Color = if (dark) NokshiDark.background else NokshiLight.background

/** The settings app in Nokshi's colours, type and shapes: Light by default, Dark ("কাজল") on choice. */
@Composable
fun NokshiTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNokshi provides if (dark) DarkExtras else LightExtras) {
        MaterialTheme(
            colorScheme = if (dark) NokshiDark else NokshiLight,
            typography = NokshiTypography,
            shapes = NokshiShapes,
            content = content,
        )
    }
}
