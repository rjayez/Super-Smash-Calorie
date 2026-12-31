package fr.rjayez.supersmashcalorie.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/** Dimensions communes des formulaires centrés et de leur mode paysage compact. */
internal object FormLayout {
    val maxWidth = 600.dp
    val compactTopSpacing = Spacings.xs
    val compactBottomSpacing = Spacings.xs
}

/**
 * Mode compact des formulaires : paysage avec clavier ouvert.
 * La détection utilise l'inset réel du clavier au lieu d'une hauteur d'écran fixe.
 */
@Composable
internal fun isCompactLandscapeForm(): Boolean {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    return configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
        WindowInsets.ime.getBottom(density) > 0
}

/** Inset supérieur réel : maximum entre la barre d'état et la découpe d'écran. */
@Composable
internal fun topSystemInset(): Dp {
    val density = LocalDensity.current
    val statusBar = WindowInsets.statusBars.getTop(density)
    val cutout = WindowInsets.displayCutout.getTop(density)
    val safeDrawing = WindowInsets.safeDrawing.getTop(density)
    return with(density) { maxOf(statusBar, cutout, safeDrawing).toDp() }
}
