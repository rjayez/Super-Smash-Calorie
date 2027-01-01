package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Apport

/** Aperçu d'un apport : kcal puis les trois macros nommées et colorées, « ? » si inconnu. */
@Composable
internal fun ApercuApport(apport: Apport?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacings.xs)) {
        Text(
            text = stringResource(R.string.entry_preview, formatKcal(apport?.kcal)),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        val valeurs = apport ?: Apport(null, null, null, null)
        val texte = buildAnnotatedString {
            appendMacro(stringResource(R.string.macro_proteins), valeurs.proteines, SmashColors.Proteines)
            append(" · ")
            appendMacro(stringResource(R.string.macro_carbs), valeurs.glucides, SmashColors.Glucides)
            append(" · ")
            appendMacro(stringResource(R.string.macro_fat), valeurs.lipides, SmashColors.Lipides)
        }
        Text(text = texte, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun AnnotatedString.Builder.appendMacro(nom: String, grammes: Double?, couleur: Color) {
    withStyle(SpanStyle(color = couleur)) { append(nom) }
    withStyle(SpanStyle(color = SmashColors.TexteSecondaire)) { append(" ${formatGrammes(grammes)} g") }
}
