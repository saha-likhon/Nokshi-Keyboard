package com.yeamin.jolpai

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The settings app's own look, in Nokshi Keyboard's brand colours: Deep Green #174B36,
 * Warm Cream #F4E8D0, Nakshi Red #A83232 (accents only) and Terracotta #B96545.
 * Light by default ([AppThemeMode.LIGHT]); Dark is a choice in settings. Surfaces are
 * near-black with a faint green tint in dark mode, and warm cream in light mode, so cards
 * and groups stay calm; green marks what is active (switches, sliders, selected items),
 * terracotta accents the tertiary groups.
 */
private val NokshiDark = darkColorScheme(
    primary = Color(0xFF57B98A),
    onPrimary = Color(0xFF06231A),
    primaryContainer = Color(0xFF174B36),
    onPrimaryContainer = Color(0xFFF4E8D0),
    inversePrimary = Color(0xFF2F7A58),

    secondary = Color(0xFFCFC7AE),
    onSecondary = Color(0xFF22301F),
    secondaryContainer = Color(0xFF2A3D2F),
    onSecondaryContainer = Color(0xFFDDE6CF),

    tertiary = Color(0xFFD08A5A),
    onTertiary = Color(0xFF3D2204),
    tertiaryContainer = Color(0xFF5A3A22),
    onTertiaryContainer = Color(0xFFFFE5C8),

    background = Color(0xFF0D1A13),
    onBackground = Color(0xFFF4E8D0),
    surface = Color(0xFF0D1A13),
    onSurface = Color(0xFFF4E8D0),
    surfaceVariant = Color(0xFF1E2F26),
    onSurfaceVariant = Color(0xFFC9D4C4),
    surfaceTint = Color(0xFF57B98A),
    inverseSurface = Color(0xFFF4E8D0),
    inverseOnSurface = Color(0xFF1A2B20),

    surfaceDim = Color(0xFF0D1A13),
    surfaceBright = Color(0xFF2A3D2F),
    surfaceContainerLowest = Color(0xFF091209),
    surfaceContainerLow = Color(0xFF122019),
    surfaceContainer = Color(0xFF16281F),
    surfaceContainerHigh = Color(0xFF1E2F26),
    surfaceContainerHighest = Color(0xFF283D31),

    outline = Color(0xFF7A8A7E),
    outlineVariant = Color(0xFF2A3A30),
    scrim = Color(0xFF000000),
)

private val NokshiLight = lightColorScheme(
    primary = Color(0xFF174B36),
    onPrimary = Color(0xFFF4E8D0),
    primaryContainer = Color(0xFFCDE8D6),
    onPrimaryContainer = Color(0xFF0B2E21),
    inversePrimary = Color(0xFF57B98A),

    secondary = Color(0xFF5A6B52),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE8D2),
    onSecondaryContainer = Color(0xFF1E2E1A),

    tertiary = Color(0xFF9A5A2E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3D9BE),
    onTertiaryContainer = Color(0xFF3D2204),

    background = Color(0xFFF4E8D0),
    onBackground = Color(0xFF12261C),
    surface = Color(0xFFF4E8D0),
    onSurface = Color(0xFF12261C),
    surfaceVariant = Color(0xFFE3D6BC),
    onSurfaceVariant = Color(0xFF4A5546),
    surfaceTint = Color(0xFF174B36),
    inverseSurface = Color(0xFF12261C),
    inverseOnSurface = Color(0xFFF4E8D0),

    surfaceDim = Color(0xFFE3D6BC),
    surfaceBright = Color(0xFFFFFBF2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF3DF),
    surfaceContainer = Color(0xFFF1E7CE),
    surfaceContainerHigh = Color(0xFFE9DCC0),
    surfaceContainerHighest = Color(0xFFDFD1B0),

    outline = Color(0xFF7A8A7E),
    outlineVariant = Color(0xFFC4B99A),
    scrim = Color(0xFF000000),
)

/** Background colour of the app window (also used for the launch screen). */
fun NokshiBackground(dark: Boolean): Color = if (dark) NokshiDark.background else NokshiLight.background

/** The settings app in Nokshi's brand colours: Light by default, Dark on choice. */
@Composable
fun NokshiTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) NokshiDark else NokshiLight,
        content = content,
    )
}
