package fr.rjayez.supersmashcalorie.app.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {
    @Test
    fun `le thème unique est sombre et utilise les jetons de l'identité`() {
        assertEquals(SmashColors.Fond, SmashColorScheme.background)
        assertEquals(SmashColors.Surface, SmashColorScheme.surface)
        assertEquals(SmashColors.Texte, SmashColorScheme.onSurface)
        assertTrue(SmashColorScheme.background.luminance() < 0.05f)
    }

    @Test
    fun `les textes ont un contraste suffisant sur les fonds`() {
        verifierContrasteTexte(SmashColors.Texte, SmashColors.Fond)
        verifierContrasteTexte(SmashColors.Texte, SmashColors.Surface)
        verifierContrasteTexte(SmashColors.Texte, SmashColors.SurfaceHaute)
        verifierContrasteTexte(SmashColors.TexteSecondaire, SmashColors.Fond)
        verifierContrasteTexte(SmashColors.TexteSecondaire, SmashColors.Surface)
        verifierContrasteTexte(SmashColors.TexteSecondaire, SmashColors.SurfaceHaute)
        verifierContrasteTexte(SmashColors.TexteDesactive, SmashColors.Surface)
        verifierContrasteTexte(SmashColors.Ambre, SmashColors.Surface)
        SectionAccent.entries.forEach { accent ->
            verifierContrasteTexte(SmashColors.TexteSurAccent, accent.color)
        }
    }

    @Test
    fun `les accents, les macros et le rouge d'action se distinguent des fonds`() {
        SectionAccent.entries.forEach { accent ->
            verifierContrasteNonTexte(accent.color, SmashColors.Fond)
            verifierContrasteNonTexte(accent.color, SmashColors.Surface)
        }
        listOf(SmashColors.Proteines, SmashColors.Glucides, SmashColors.Lipides).forEach { couleur ->
            verifierContrasteNonTexte(couleur, SmashColors.Fond)
            verifierContrasteNonTexte(couleur, SmashColors.Surface)
        }
        verifierContrasteNonTexte(SmashColors.RougeAction, SmashColors.Surface)
        verifierContrasteNonTexte(SmashColors.Ambre, SmashColors.Surface)
    }

    @Test
    fun `l échelle typographique hiérarchise les titres et les corps de texte`() {
        val typo = SmashTypography
        assertTrue(typo.headlineLarge.fontSize.value > typo.headlineMedium.fontSize.value)
        assertTrue(typo.headlineMedium.fontSize.value > typo.headlineSmall.fontSize.value)
        assertTrue(typo.headlineSmall.fontSize.value > typo.titleMedium.fontSize.value)
        assertTrue(typo.titleMedium.fontSize.value > typo.titleSmall.fontSize.value)
        assertTrue(typo.titleSmall.fontSize.value > typo.bodyLarge.fontSize.value)
        assertTrue(typo.bodyLarge.fontSize.value > typo.bodyMedium.fontSize.value)
        assertTrue(typo.bodyMedium.fontSize.value > typo.bodySmall.fontSize.value)
        assertEquals(BarlowCondensed, typo.titleLarge.fontFamily)
        assertEquals(RobotoText, typo.bodyMedium.fontFamily)
        assertTrue(typo.titleMedium.fontFamily != FontFamily.Default)
    }

    @Test
    fun `les espacements communs sont croissants`() {
        assertTrue(Spacings.xs > 0.dp)
        assertTrue(Spacings.sm > Spacings.xs)
        assertTrue(Spacings.compact > Spacings.sm)
        assertTrue(Spacings.md > Spacings.compact)
        assertTrue(Spacings.lg > Spacings.md)
        assertTrue(Spacings.xl > Spacings.lg)
    }

    @Test
    fun `les formes ont des rayons croissants`() {
        val taille = Size(100f, 100f)
        val densite = Density(1f)
        val petit = SmashShapes.small.topStart.toPx(taille, densite)
        val moyen = SmashShapes.medium.topStart.toPx(taille, densite)
        val grand = SmashShapes.large.topStart.toPx(taille, densite)
        assertTrue(grand > moyen)
        assertTrue(moyen > petit)
    }

    private fun verifierContrasteTexte(texte: Color, fond: Color) {
        val ratio = ratioContraste(texte, fond)
        assertTrue("Contraste de texte insuffisant : $ratio", ratio >= 4.5f)
    }

    private fun verifierContrasteNonTexte(premier: Color, second: Color) {
        val ratio = ratioContraste(premier, second)
        assertTrue("Contraste non textuel insuffisant : $ratio", ratio >= 3f)
    }

    private fun ratioContraste(a: Color, b: Color): Float {
        val clair = maxOf(a.luminance(), b.luminance())
        val fonce = minOf(a.luminance(), b.luminance())
        return (clair + 0.05f) / (fonce + 0.05f)
    }
}
