package fr.rjayez.supersmashcalorie.app.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {
    @Test
    fun `la palette claire et la palette sombre sont distinctes`() {
        assertNotEquals(LightColors.background, DarkColors.background)
        assertNotEquals(LightColors.primary, DarkColors.primary)
        assertNotEquals(LightColors.onSurface, DarkColors.onSurface)
    }

    @Test
    fun `les paires texte et fond ont un contraste suffisant en mode clair`() {
        verifierContraste(LightColors.onBackground, LightColors.background)
        verifierContraste(LightColors.onSurface, LightColors.surface)
        verifierContraste(LightColors.onPrimary, LightColors.primary)
        verifierContraste(LightColors.onError, LightColors.error)
        verifierContraste(LightColors.onSurfaceVariant, LightColors.surfaceVariant)
        verifierContraste(LightColors.onSurface, LightColors.surfaceContainerHigh)
        verifierContraste(LightColors.onSurfaceVariant, LightColors.surfaceContainer)
        verifierContraste(LightColors.onSurface, LightColors.background)
        verifierContraste(LightColors.onSurfaceVariant, LightColors.surface)
        verifierContraste(LightColors.onSurfaceVariant, LightColors.background)
        verifierContraste(LightColors.onSurfaceVariant, LightColors.surfaceContainerHigh)
        verifierContraste(LightColors.primary, LightColors.surfaceVariant)
        verifierContraste(LightColors.primary, LightColors.surface)
        verifierContraste(LightColors.primary, LightColors.background)
        verifierContraste(LightColors.primary, LightColors.surfaceContainerHigh)
        verifierContraste(LightColors.error, LightColors.surfaceVariant)
        verifierContraste(LightColors.error, LightColors.surface)
        verifierContraste(LightColors.error, LightColors.background)
        verifierContraste(LightColors.error, LightColors.surfaceContainerHigh)
        verifierContraste(LightColors.inverseOnSurface, LightColors.inverseSurface)
        verifierContraste(LightColors.onSecondaryContainer, LightColors.secondaryContainer)
    }

    @Test
    fun `les paires texte et fond ont un contraste suffisant en mode sombre`() {
        verifierContraste(DarkColors.onBackground, DarkColors.background)
        verifierContraste(DarkColors.onSurface, DarkColors.surface)
        verifierContraste(DarkColors.onPrimary, DarkColors.primary)
        verifierContraste(DarkColors.onError, DarkColors.error)
        verifierContraste(DarkColors.onSurfaceVariant, DarkColors.surfaceVariant)
        verifierContraste(DarkColors.onSurface, DarkColors.surfaceContainerHigh)
        verifierContraste(DarkColors.onSurfaceVariant, DarkColors.surfaceContainer)
        verifierContraste(DarkColors.onSurface, DarkColors.background)
        verifierContraste(DarkColors.onSurfaceVariant, DarkColors.surface)
        verifierContraste(DarkColors.onSurfaceVariant, DarkColors.background)
        verifierContraste(DarkColors.onSurfaceVariant, DarkColors.surfaceContainerHigh)
        verifierContraste(DarkColors.primary, DarkColors.surfaceVariant)
        verifierContraste(DarkColors.primary, DarkColors.surface)
        verifierContraste(DarkColors.primary, DarkColors.background)
        verifierContraste(DarkColors.primary, DarkColors.surfaceContainerHigh)
        verifierContraste(DarkColors.error, DarkColors.surfaceVariant)
        verifierContraste(DarkColors.error, DarkColors.surface)
        verifierContraste(DarkColors.error, DarkColors.background)
        verifierContraste(DarkColors.error, DarkColors.surfaceContainerHigh)
        verifierContraste(DarkColors.inverseOnSurface, DarkColors.inverseSurface)
        verifierContraste(DarkColors.onSecondaryContainer, DarkColors.secondaryContainer)
    }

    @Test
    fun `l échelle typographique hiérarchise les titres et les corps de texte`() {
        val typo = SmashTypography
        assertTrue(typo.headlineMedium.fontSize.value > typo.titleLarge.fontSize.value)
        assertTrue(typo.titleLarge.fontSize.value > typo.titleMedium.fontSize.value)
        assertTrue(typo.titleMedium.fontSize.value > typo.titleSmall.fontSize.value)
        assertTrue(typo.titleMedium.fontSize.value > typo.bodyLarge.fontSize.value)
        assertTrue(typo.bodyLarge.fontSize.value > typo.bodyMedium.fontSize.value)
        assertTrue(typo.bodyMedium.fontSize.value > typo.bodySmall.fontSize.value)
    }

    @Test
    fun `les espacements communs sont croissants`() {
        assertTrue(Spacings.xs > 0.dp)
        assertTrue(Spacings.sm > Spacings.xs)
        assertTrue(Spacings.md > Spacings.sm)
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

    @Test
    fun `les contours des champs ont un contraste suffisant en mode clair et en mode sombre`() {
        verifierContrasteNonTexte(LightColors.outline, LightColors.surface)
        verifierContrasteNonTexte(LightColors.outline, LightColors.surfaceVariant)
        verifierContrasteNonTexte(LightColors.outline, LightColors.surfaceContainerHigh)
        verifierContrasteNonTexte(DarkColors.outline, DarkColors.surface)
        verifierContrasteNonTexte(DarkColors.outline, DarkColors.surfaceVariant)
        verifierContrasteNonTexte(DarkColors.outline, DarkColors.surfaceContainerHigh)
    }

    private fun verifierContraste(texte: Color, fond: Color) {
        val ratio = ratioContraste(texte, fond)
        assertTrue("Contraste insuffisant : $ratio", ratio >= 4.5f)
    }

    private fun verifierContrasteNonTexte(premier: Color, second: Color) {
        val ratio = ratioContraste(premier, second)
        assertTrue("Contraste insuffisant : $ratio", ratio >= 3f)
    }

    private fun ratioContraste(a: Color, b: Color): Float {
        val clair = maxOf(a.luminance(), b.luminance())
        val fonce = minOf(a.luminance(), b.luminance())
        return (clair + 0.05f) / (fonce + 0.05f)
    }
}
