package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.quantiteDansUnite

@Composable
fun DayScreen(
    state: DayUiState,
    onEditClick: (Entree) -> Unit,
    onEditQuantityChange: (String) -> Unit,
    onEditConfirm: () -> Unit,
    onEditCancel: () -> Unit,
    onDeleteClick: (Entree) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        state.creneaux.forEach { creneauUi ->
            CreneauSection(
                creneauUi = creneauUi,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
            )
        }
        Text(
            text = stringResource(R.string.mention_ciqual),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
    val editQuantity = state.editQuantity
    if (editQuantity != null) {
        EditQuantityDialog(
            editQuantity = editQuantity,
            onQuantityChange = onEditQuantityChange,
            onConfirm = onEditConfirm,
            onCancel = onEditCancel,
        )
    }
}

@Composable
private fun CreneauSection(
    creneauUi: CreneauUiState,
    onEditClick: (Entree) -> Unit,
    onDeleteClick: (Entree) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = stringResource(creneauUi.creneau.labelRes()),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(
                R.string.slot_total,
                formatKcal(creneauUi.total.kcal),
                formatGrammes(creneauUi.total.proteines),
                formatGrammes(creneauUi.total.glucides),
                formatGrammes(creneauUi.total.lipides),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (creneauUi.entrees.isEmpty()) {
            Text(
                text = stringResource(R.string.slot_empty),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        creneauUi.entrees.forEach { entreeUi ->
            EntreeRow(
                entreeUi = entreeUi,
                onEditClick = { onEditClick(entreeUi.entree) },
                onDeleteClick = { onDeleteClick(entreeUi.entree) },
            )
        }
        HorizontalDivider()
    }
}

@Composable
private fun EntreeRow(
    entreeUi: EntreeUiState,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val entree = entreeUi.entree
    val quantite = formatValeur(quantiteDansUnite(entree))
    val quantiteTexte = if (entree.unite == Unite.CL) {
        stringResource(R.string.entry_quantity_cl, quantite)
    } else {
        stringResource(R.string.entry_quantity, quantite)
    }
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = entree.alimentNom, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = listOf(
                quantiteTexte,
                stringResource(R.string.entry_kcal, formatKcal(entreeUi.apport.kcal)),
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = listOf(
                stringResource(R.string.entry_proteins, formatGrammes(entreeUi.apport.proteines)),
                stringResource(R.string.entry_carbs, formatGrammes(entreeUi.apport.glucides)),
                stringResource(R.string.entry_fat, formatGrammes(entreeUi.apport.lipides)),
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
        )
        Row {
            TextButton(onClick = onEditClick) {
                Text(stringResource(R.string.edit_action))
            }
            TextButton(onClick = onDeleteClick) {
                Text(stringResource(R.string.delete_action))
            }
        }
    }
}

@Composable
private fun EditQuantityDialog(
    editQuantity: EditQuantityUiState,
    onQuantityChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.edit_quantity_title)) },
        text = {
            Column {
                Text(text = editQuantity.entree.alimentNom, style = MaterialTheme.typography.bodyLarge)
                QuantityField(
                    value = editQuantity.quantityInput,
                    onValueChange = onQuantityChange,
                    error = editQuantity.quantityError,
                    unite = editQuantity.entree.unite,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.confirm_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}
