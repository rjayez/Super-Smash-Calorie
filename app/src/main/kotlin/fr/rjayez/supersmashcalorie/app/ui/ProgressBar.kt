package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.ui.theme.SkewedShape
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import kotlin.math.tan

/**
 * Barre commune à bouts coupés à 12°. Indéterminée si [progress] est nul,
 * sinon déterminée et bornée entre 0 et 1.
 */
@Composable
internal fun SmashProgressBar(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = SmashColors.SurfaceHaute,
    height: Dp = 12.dp,
) {
    val barModifier = modifier.fillMaxWidth().height(height)
    if (progress == null) {
        LinearProgressIndicator(
            modifier = barModifier.clip(SkewedShape()),
            color = color,
            trackColor = trackColor,
        )
        return
    }
    val cible = progress.coerceIn(0f, 1f)
    val remplissage = remember { Animatable(0f) }
    LaunchedEffect(cible) {
        remplissage.animateTo(cible, animationSpec = tween(durationMillis = 220))
    }
    Canvas(
        modifier = barModifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(cible, 0f..1f)
        },
    ) {
        val slant = size.height * tan(Math.toRadians(12.0)).toFloat()
        fun barre(gauche: Float, droite: Float, couleur: Color) {
            if (droite <= gauche) return
            val path = Path().apply {
                moveTo(gauche + slant, 0f)
                lineTo(droite, 0f)
                lineTo(maxOf(gauche, droite - slant), size.height)
                lineTo(gauche, size.height)
                close()
            }
            drawPath(path, couleur)
        }
        barre(0f, size.width, trackColor)
        val droite = size.width * remplissage.value
        if (droite > 0f) {
            barre(0f, droite, color)
        }
    }
}
