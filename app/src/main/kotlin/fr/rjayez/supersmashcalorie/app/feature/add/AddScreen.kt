package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.Unite

@Composable
fun AddScreen(
    state: AddUiState,
    onQueryChange: (String) -> Unit,
    onAlimentClick: (Aliment) -> Unit,
    onCreneauChange: (Creneau) -> Unit,
    onUniteChange: (Unite) -> Unit,
    onQuantityChange: (String) -> Unit,
    onConfirmAdd: () -> Unit,
    onCancelAdd: () -> Unit,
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
                AlimentResultRow(aliment, onClick = { onAlimentClick(aliment) })
            }
        }
    }
    val selectedAliment = state.selectedAliment
    if (selectedAliment != null) {
        AddEntreeDialog(
            aliment = selectedAliment,
            state = state,
            onCreneauChange = onCreneauChange,
            onUniteChange = onUniteChange,
            onQuantityChange = onQuantityChange,
            onConfirmAdd = onConfirmAdd,
            onCancelAdd = onCancelAdd,
        )
    }
}

@Composable
private fun AlimentResultRow(aliment: Aliment, onClick: () -> Unit) {
    val sourceLabel = stringResource(
        when (aliment.source) {
            Source.CIQUAL -> R.string.source_ciqual
            Source.OPEN_FOOD_FACTS -> R.string.source_open_food_facts
        }
    )
    val marque = aliment.marque?.takeIf { it.isNotBlank() }
    Column(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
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

@Composable
private fun AddEntreeDialog(
    aliment: Aliment,
    state: AddUiState,
    onCreneauChange: (Creneau) -> Unit,
    onUniteChange: (Unite) -> Unit,
    onQuantityChange: (String) -> Unit,
    onConfirmAdd: () -> Unit,
    onCancelAdd: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelAdd,
        title = { Text(aliment.nom) },
        text = {
            Column {
                Text(stringResource(R.string.slot_label), style = MaterialTheme.typography.titleSmall)
                Creneau.entries.forEach { creneau ->
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(
                            selected = state.selectedCreneau == creneau,
                            onClick = { onCreneauChange(creneau) },
                            role = Role.RadioButton,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = state.selectedCreneau == creneau, onClick = null)
                        Text(stringResource(creneau.labelRes()))
                    }
                }
                if (aliment.liquide) {
                    Text(stringResource(R.string.unit_label), style = MaterialTheme.typography.titleSmall)
                    listOf(Unite.CL, Unite.G).forEach { unite ->
                        Row(
                            modifier = Modifier.fillMaxWidth().selectable(
                                selected = state.selectedUnite == unite,
                                onClick = { onUniteChange(unite) },
                                role = Role.RadioButton,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = state.selectedUnite == unite, onClick = null)
                            Text(
                                stringResource(
                                    if (unite == Unite.CL) R.string.unit_cl else R.string.unit_g,
                                ),
                            )
                        }
                    }
                }
                QuantityField(
                    value = state.quantityInput,
                    onValueChange = onQuantityChange,
                    error = state.quantityError,
                    unite = state.selectedUnite,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmAdd, enabled = state.selectedCreneau != null) {
                Text(stringResource(R.string.add_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelAdd) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}
