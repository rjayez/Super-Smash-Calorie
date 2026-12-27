package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Source

@Composable
fun AddScreen(
    state: AddUiState,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.search_food)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.results, key = { it.id }) { aliment ->
                AlimentResultRow(aliment)
            }
        }
    }
}

@Composable
private fun AlimentResultRow(aliment: Aliment) {
    val sourceLabel = stringResource(
        when (aliment.source) {
            Source.CIQUAL -> R.string.source_ciqual
            Source.OPEN_FOOD_FACTS -> R.string.source_open_food_facts
        }
    )
    val marque = aliment.marque?.takeIf { it.isNotBlank() }
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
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

