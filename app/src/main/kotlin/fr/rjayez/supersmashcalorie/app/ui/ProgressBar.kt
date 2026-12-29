package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Barre de progression commune : indéterminée si [progress] est nul,
 * sinon déterminée et bornée entre 0 et 1.
 */
@Composable
internal fun SmashProgressBar(
    progress: Float? = null,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val barModifier = modifier.fillMaxWidth()
    if (progress == null) {
        LinearProgressIndicator(modifier = barModifier, color = color, trackColor = trackColor)
    } else {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = barModifier,
            color = color,
            trackColor = trackColor,
        )
    }
}
