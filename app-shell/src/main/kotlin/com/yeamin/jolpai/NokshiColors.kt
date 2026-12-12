package com.yeamin.jolpai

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
 * Nokshi's own palette, drawn from the cloth itself rather than from a tech palette:
 *
 *  - Nil    #1E3557  indigo, the traditional Bengali dye — structure (titles, icons, selected states)
 *  - Khadi  #F2ECDF  undyed handwoven cotton — the ground
 *  - Alta   #C23B22  lac-dye red — the one action thread (the main button on a screen, nothing else)
 *  - Holud  #E3A72F  turmeric — the stitch accent (dashed frames, shortcut tags)
 *  - Pata   #4D7A57  leaf green — "on" / "ok"
 *  - Kajol  #0F1620  lamp-black night — the dark ground
 *
 * Light is the default ([AppThemeMode.LIGHT]); Dark ("কাজল") is a choice in settings.
 * Everything flat: no gradients, no shadows. Depth comes from tone and dashed "running stitch" lines.
 */
object NokshiBrand {
    val Nil = Color(0xFF1E3557)
    val Khadi = Color(0xFFF2ECDF)
    val Alta = Color(0xFFC23B22)
    val Holud = Color(0xFFE3A72F)
    val Pata = Color(0xFF4D7A57)
    val Kajol = Color(0xFF0F1620)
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
    thread = Color(0xFFC23B22),
    onThread = Color(0xFFFFF8EC),
    stitch = Color(0xFFE3A72F),
    stitchSoft = Color(0xFFF3DFA8),
    onStitchSoft = Color(0xFF1B1F24),
    ok = Color(0xFF4D7A57),
    onOk = Color(0xFFFFFFFF),
    dash = Color(0xFFCFC5AD),
    hero = Color(0xFF1E3557),
    onHero = Color(0xFFF2ECDF),
    onHeroMuted = Color(0xFFAFC0DC),
    heroKey = Color(0xFF2D4A78),
    isDark = false,
)

private val DarkExtras = NokshiExtras(
    thread = Color(0xFFF0735C),
    onThread = Color(0xFF2A0D07),
    stitch = Color(0xFFF0BC4E),
    stitchSoft = Color(0xFF4A3A12),
    onStitchSoft = Color(0xFFFBE6B0),
    ok = Color(0xFF7FB28A),
    onOk = Color(0xFF0F1620),
    dash = Color(0xFF2A3646),
    hero = Color(0xFF1E3557),
    onHero = Color(0xFFF2ECDF),
    onHeroMuted = Color(0xFFAFC0DC),
    heroKey = Color(0xFF2D4A78),
    isDark = true,
)

val LocalNokshi = staticCompositionLocalOf { LightExtras }

/** `MaterialTheme.nokshi.thread`, `.stitch`, `.ok`, `.dash`… */
val MaterialTheme.nokshi: NokshiExtras
    @Composable @ReadOnlyComposable get() = LocalNokshi.current

private val NokshiDark = darkColorScheme(
    primary = Color(0xFFA9BDE0),
    onPrimary = Color(0xFF0F1B30),
    primaryContainer = Color(0xFF26406B),
    onPrimaryContainer = Color(0xFFDCE3EF),
    inversePrimary = Color(0xFF1E3557),

    secondary = Color(0xFFB4BDCB),
    onSecondary = Color(0xFF1C2430),
    secondaryContainer = Color(0xFF232F40),
    onSecondaryContainer = Color(0xFFD5DCE8),

    tertiary = Color(0xFFF0BC4E),
    onTertiary = Color(0xFF3A2700),
    tertiaryContainer = Color(0xFF4A3A12),
    onTertiaryContainer = Color(0xFFFBE6B0),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    background = Color(0xFF0F1620),
    onBackground = Color(0xFFEDE6D6),
    surface = Color(0xFF0F1620),
    onSurface = Color(0xFFEDE6D6),
    surfaceVariant = Color(0xFF232F40),
    onSurfaceVariant = Color(0xFFA9B4C4),
    surfaceTint = Color(0xFFA9BDE0),
    inverseSurface = Color(0xFFEDE6D6),
    inverseOnSurface = Color(0xFF17212E),

    surfaceDim = Color(0xFF0F1620),
    surfaceBright = Color(0xFF2A3646),
    surfaceContainerLowest = Color(0xFF0B111A),
    surfaceContainerLow = Color(0xFF131C28),
    surfaceContainer = Color(0xFF17212E),
    surfaceContainerHigh = Color(0xFF1F2B3A),
    surfaceContainerHighest = Color(0xFF28364A),

    outline = Color(0xFF6F7C90),
    outlineVariant = Color(0xFF2A3646),
    scrim = Color(0xFF000000),
)

private val NokshiLight = lightColorScheme(
    primary = Color(0xFF1E3557),
    onPrimary = Color(0xFFF2ECDF),
    primaryContainer = Color(0xFFDCE3EF),
    onPrimaryContainer = Color(0xFF12223B),
    inversePrimary = Color(0xFFA9BDE0),

    secondary = Color(0xFF4B5B73),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6DECB),
    onSecondaryContainer = Color(0xFF1E3557),

    tertiary = Color(0xFF8A5F00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF6E3B0),
    onTertiaryContainer = Color(0xFF3A2700),

    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),

    background = Color(0xFFF2ECDF),
    onBackground = Color(0xFF1B1F24),
    surface = Color(0xFFF2ECDF),
    onSurface = Color(0xFF1B1F24),
    surfaceVariant = Color(0xFFE6DECB),
    onSurfaceVariant = Color(0xFF5B5A52),
    surfaceTint = Color(0xFF1E3557),
    inverseSurface = Color(0xFF1E3557),
    inverseOnSurface = Color(0xFFF2ECDF),

    surfaceDim = Color(0xFFE6DECB),
    surfaceBright = Color(0xFFFBF8F1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2E6),
    surfaceContainer = Color(0xFFFBF8F1),
    surfaceContainerHigh = Color(0xFFEFE8D8),
    surfaceContainerHighest = Color(0xFFE6DECB),

    outline = Color(0xFF7C7766),
    outlineVariant = Color(0xFFD6CDB8),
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
