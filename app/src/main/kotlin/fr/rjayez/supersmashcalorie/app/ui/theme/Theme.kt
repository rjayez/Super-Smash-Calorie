package fr.rjayez.supersmashcalorie.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

internal val SmashShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

/** Thème unique sombre de l'application, avec l'accent de la section affichée. */
@Composable
fun SmashTheme(accent: SectionAccent = SectionAccent.CYAN, content: @Composable () -> Unit) {
    val colorScheme = remember(accent) {
        SmashColorScheme.copy(
            primary = accent.color,
            onPrimary = SmashColors.TexteSurAccent,
            inversePrimary = accent.color,
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SmashTypography,
        shapes = SmashShapes,
        content = content,
    )
}
