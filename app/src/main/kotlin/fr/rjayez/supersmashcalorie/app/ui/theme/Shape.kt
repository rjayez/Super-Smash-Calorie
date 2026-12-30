package fr.rjayez.supersmashcalorie.app.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.tan

/** Parallélogramme incliné à 12° par défaut, pour les bandeaux, onglets actifs, raccourcis et barres. */
class SkewedShape(private val slantDegrees: Float = 12f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val slant = (size.height * tan(Math.toRadians(slantDegrees.toDouble()))).toFloat()
            .coerceAtMost(size.width / 2f)
        val path = Path().apply {
            moveTo(slant, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - slant, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}
