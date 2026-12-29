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

    private fun verifierContraste(texte: Color, fond: Color) {
        val clair = maxOf(texte.luminance(), fond.luminance())
        val fonce = minOf(texte.luminance(), fond.luminance())
        val ratio = (clair + 0.05f) / (fonce + 0.05f)
        assertTrue("Contraste insuffisant : $ratio", ratio >= 4.5f)
    }
}
