package fr.rjayez.supersmashcalorie.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/** Jetons de couleur de l'identité visuelle (ADR-0002 et document de design). */
object SmashColors {
    val Fond = Color(0xFF101217)
    val Surface = Color(0xFF1A1D25)
    val SurfaceHaute = Color(0xFF252A35)
    val Bordure = Color(0xFF353C4A)
    val Texte = Color(0xFFF5F7FB)
    val TexteSecondaire = Color(0xFFA9B2C3)
    val TexteDesactive = Color(0xFF8C95A6)
    val RougeAction = Color(0xFFDC2F3C)
    val TexteSurAccent = Color(0xFF101217)
    val Voile = Color(0x99101217)

    val AccentCyan = Color(0xFF38BDF8)
    val AccentVert = Color(0xFF3DDC97)
    val AccentOrange = Color(0xFFFB923C)
    val AccentViolet = Color(0xFFA78BFA)

    val Proteines = Color(0xFF4F8CFF)
    val Glucides = Color(0xFFFDE047)
    val Lipides = Color(0xFFFF6FA8)
    val Ambre = Color(0xFFFFB020)
}

/** Accent propre à chaque section de l'application. */
enum class SectionAccent(val color: Color) {
    CYAN(SmashColors.AccentCyan),
    VERT(SmashColors.AccentVert),
    ORANGE(SmashColors.AccentOrange),
    VIOLET(SmashColors.AccentViolet),
}

internal val SmashColorScheme = darkColorScheme(
    primary = SmashColors.AccentCyan,
    onPrimary = SmashColors.TexteSurAccent,
    primaryContainer = SmashColors.SurfaceHaute,
    onPrimaryContainer = SmashColors.AccentCyan,
    secondary = SmashColors.SurfaceHaute,
    onSecondary = SmashColors.Texte,
    secondaryContainer = SmashColors.SurfaceHaute,
    onSecondaryContainer = SmashColors.Texte,
    tertiary = SmashColors.AccentViolet,
    onTertiary = SmashColors.TexteSurAccent,
    tertiaryContainer = SmashColors.SurfaceHaute,
    onTertiaryContainer = SmashColors.Texte,
    background = SmashColors.Fond,
    onBackground = SmashColors.Texte,
    surface = SmashColors.Surface,
    onSurface = SmashColors.Texte,
    surfaceVariant = SmashColors.SurfaceHaute,
    onSurfaceVariant = SmashColors.TexteSecondaire,
    surfaceTint = Color.Transparent,
    inverseSurface = SmashColors.Texte,
    inverseOnSurface = SmashColors.Fond,
    inversePrimary = SmashColors.AccentCyan,
    outline = SmashColors.Bordure,
    outlineVariant = SmashColors.Bordure,
    scrim = SmashColors.Voile,
    surfaceBright = SmashColors.Surface,
    surfaceDim = SmashColors.Fond,
    surfaceContainerLowest = SmashColors.Fond,
    surfaceContainerLow = SmashColors.Surface,
    surfaceContainer = SmashColors.Surface,
    surfaceContainerHigh = SmashColors.SurfaceHaute,
    surfaceContainerHighest = SmashColors.SurfaceHaute,
    error = SmashColors.Ambre,
    onError = SmashColors.TexteSurAccent,
    errorContainer = SmashColors.SurfaceHaute,
    onErrorContainer = SmashColors.Ambre,
)
