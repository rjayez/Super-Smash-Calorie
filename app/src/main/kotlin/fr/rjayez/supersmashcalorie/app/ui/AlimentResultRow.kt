package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Source

/** Ligne de résultat de recherche d'aliment : nom, source, marque et kcal pour 100 g. */
@Composable
internal fun AlimentResultRow(aliment: Aliment, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sourceLabel = stringResource(
        when (aliment.source) {
            Source.CIQUAL -> R.string.source_ciqual
            Source.OPEN_FOOD_FACTS -> R.string.source_open_food_facts
        }
    )
    val marque = aliment.marque?.takeIf { it.isNotBlank() }
    Column(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
    ) {
        Text(text = aliment.nom, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = listOfNotNull(sourceLabel, marque).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.kcal_per_100g, formatKcal(aliment.kcal)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
