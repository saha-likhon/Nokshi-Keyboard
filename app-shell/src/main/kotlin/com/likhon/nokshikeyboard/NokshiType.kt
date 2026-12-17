package com.likhon.nokshikeyboard

import com.likhon.nokshikeyboard.R
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.likhon.nokshikeyboard.ui.R as UiR

/*
 * Nokshi's type: Anek Bangla for everything you read and tap (Bangla and Latin from one design,
 * so mixed lines like "Avro, জাতীয়" sit on one baseline), Anek Bangla ExtraBold for the app name and
 * big titles (same family, so display and body share one skeleton; Tiro Bangla is no longer used).
 *
 * Font files (see the handover notes): app-shell/src/main/res/font/
 *     anek_bangla.ttf            (the variable font AnekBangla[wdth,wght].ttf, renamed)
 *     tiro_bangla_regular.ttf    (TiroBangla-Regular.ttf, renamed)
 * Both are SIL Open Font License 1.1.
 *
 * Bangla rules baked into the scale: line height is about 1.6 × size (vowel signs above and below
 * the line must never touch the next line), letter-spacing is always 0 (tracking pulls conjuncts
 * apart), and the smallest size is 13 sp.
 */

/** Flip to true to draw the whole app in Hind Siliguri again, if a conjunct ever renders badly on a real phone. */
internal val NokshiUseHindFallback = false

private fun anek(weight: FontWeight) = Font(
    R.font.anek_bangla,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val AnekFamily = FontFamily(
    anek(FontWeight.Normal),
    anek(FontWeight.Medium),
    anek(FontWeight.SemiBold),
    anek(FontWeight.Bold),
    anek(FontWeight.ExtraBold),
)

val TiroFamily = FontFamily(Font(R.font.tiro_bangla_regular, FontWeight.Normal))

/** Hind Siliguri (the keyboard's own font, already in keyboard-ui); only Regular and Medium exist. */
val HindFamily = FontFamily(
    Font(UiR.font.hind_siliguri_regular, FontWeight.Normal),
    Font(UiR.font.hind_siliguri_medium, FontWeight.Medium),
    Font(UiR.font.hind_siliguri_medium, FontWeight.SemiBold),
    Font(UiR.font.hind_siliguri_medium, FontWeight.Bold),
)

/** Body / UI family. */
val NokshiBody: FontFamily = if (NokshiUseHindFallback) HindFamily else AnekFamily

/** Display family: app name and big titles, 24 sp and up, Normal weight only. */
val NokshiDisplay: FontFamily = if (NokshiUseHindFallback) HindFamily else AnekFamily

private val BanglaLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun text(family: FontFamily, weight: FontWeight, size: Int, line: Int) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp,
    lineHeightStyle = BanglaLineHeight,
)

/**
 * The scale (size / line height, sp):
 *  display  40/56 · 32/48 · 28/40   Anek ExtraBold — opening name, tab titles
 *  headline 26/38 · 24/36 · 22/34   Anek SemiBold
 *  title    22/34 · 17/26 · 15/24   Anek SemiBold — screen titles, row titles
 *  body     16/26 · 15/24 · 13/20   Anek Regular — reading text, summaries, captions
 *  label    14/22 · 13/20 · 13/20   Anek Medium — buttons, chips, nav labels
 */
val NokshiTypography = Typography(
    displayLarge = text(NokshiDisplay, FontWeight.ExtraBold, 40, 56),
    displayMedium = text(NokshiDisplay, FontWeight.ExtraBold, 32, 48),
    displaySmall = text(NokshiDisplay, FontWeight.ExtraBold, 28, 40),
    headlineLarge = text(NokshiBody, FontWeight.SemiBold, 26, 38),
    headlineMedium = text(NokshiBody, FontWeight.SemiBold, 24, 36),
    headlineSmall = text(NokshiBody, FontWeight.SemiBold, 22, 34),
    titleLarge = text(NokshiBody, FontWeight.SemiBold, 22, 34),
    titleMedium = text(NokshiBody, FontWeight.SemiBold, 17, 26),
    titleSmall = text(NokshiBody, FontWeight.SemiBold, 15, 24),
    bodyLarge = text(NokshiBody, FontWeight.Normal, 16, 26),
    bodyMedium = text(NokshiBody, FontWeight.Normal, 15, 24),
    bodySmall = text(NokshiBody, FontWeight.Normal, 13, 20),
    labelLarge = text(NokshiBody, FontWeight.Medium, 14, 22),
    labelMedium = text(NokshiBody, FontWeight.Medium, 13, 20),
    labelSmall = text(NokshiBody, FontWeight.Medium, 13, 20),
)
