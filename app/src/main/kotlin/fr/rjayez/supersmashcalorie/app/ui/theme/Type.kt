package fr.rjayez.supersmashcalorie.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import fr.rjayez.supersmashcalorie.app.R

/** Barlow Condensed ExtraBold Italique (OFL) pour les titres, bandeaux et grands chiffres. */
val BarlowCondensed: FontFamily = FontFamily(
    Font(
        resId = R.font.barlow_condensed_extrabold_italic,
        weight = FontWeight.ExtraBold,
        style = FontStyle.Italic,
    ),
)

/** Roboto (Apache 2.0) pour le texte courant, les champs, les listes et les boutons. */
val RobotoText: FontFamily = FontFamily(
    Font(resId = R.font.roboto_regular, weight = FontWeight.Normal, style = FontStyle.Normal),
    Font(resId = R.font.roboto_medium, weight = FontWeight.Medium, style = FontStyle.Normal),
    Font(resId = R.font.roboto_bold, weight = FontWeight.Bold, style = FontStyle.Normal),
)

private fun barlow(size: Int, lineHeight: Int): TextStyle = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = FontWeight.ExtraBold,
    fontStyle = FontStyle.Italic,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

private fun roboto(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
): TextStyle = TextStyle(
    fontFamily = RobotoText,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

internal val SmashTypography = Typography(
    displayLarge = barlow(64, 68),
    displayMedium = barlow(48, 52),
    displaySmall = barlow(36, 40),
    headlineLarge = barlow(64, 68),
    headlineMedium = barlow(48, 52),
    headlineSmall = barlow(30, 34),
    titleLarge = barlow(30, 34),
    titleMedium = barlow(24, 28),
    titleSmall = barlow(20, 24),
    bodyLarge = roboto(16, 22),
    bodyMedium = roboto(14, 18),
    bodySmall = roboto(12, 16),
    labelLarge = roboto(16, 22, FontWeight.Medium),
    labelMedium = roboto(14, 18, FontWeight.Medium),
    labelSmall = roboto(12, 16, FontWeight.Medium),
)
