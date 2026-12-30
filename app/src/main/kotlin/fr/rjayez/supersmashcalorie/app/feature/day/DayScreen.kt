package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.EntreeRow
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashProgressBar
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatPourcentage
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.macrosSummary
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Entree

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
            .padding(Spacings.md),
        verticalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        SmashCard {
            Text(
                text = stringResource(R.string.day_consumed, formatKcal(state.consomme.kcal)),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = state.objectifKcal?.let { objectif ->
                    stringResource(R.string.day_goal, objectif.toString())
                } ?: stringResource(R.string.day_goal_missing),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = Spacings.xs),
            )
            Text(
                text = stringResource(R.string.day_remaining, formatKcal(state.resteKcal)),
                style = MaterialTheme.typography.titleMedium,
                color = if ((state.resteKcal ?: 0.0) < 0.0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.padding(top = Spacings.xs),
            )
            state.objectifsMacros?.let { objectifs ->
                MacroBar(
                    label = stringResource(R.string.macro_proteins),
                    consomme = state.consomme.proteines,
                    objectif = objectifs.proteines,
                )
                MacroBar(
                    label = stringResource(R.string.macro_fat),
                    consomme = state.consomme.lipides,
                    objectif = objectifs.lipides,
                )
                MacroBar(
                    label = stringResource(R.string.macro_carbs),
                    consomme = state.consomme.glucides,
                    objectif = objectifs.glucides,
                )
            }
        }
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Spacings.xs),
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
private fun MacroBar(
    label: String,
    consomme: Double?,
    objectif: Int,
) {
    Column(
        modifier = Modifier.padding(top = Spacings.sm),
        verticalArrangement = Arrangement.spacedBy(Spacings.xs),
    ) {
        Text(
            text = stringResource(
                R.string.day_macro,
                label,
                formatGrammes(consomme),
                objectif.toString(),
                formatPourcentage(consomme, objectif),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        val progress = if (consomme == null || objectif <= 0) 0f else (consomme / objectif).toFloat()
        SmashProgressBar(progress = progress)
    }
}

@Composable
private fun CreneauSection(
    creneauUi: CreneauUiState,
    onEditClick: (Entree) -> Unit,
    onDeleteClick: (Entree) -> Unit,
) {
    SmashCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(creneauUi.creneau.labelRes()),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.entry_kcal, formatKcal(creneauUi.total.kcal)),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = macrosSummary(creneauUi.total),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (creneauUi.entrees.isEmpty()) {
            Text(
                text = stringResource(R.string.slot_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacings.xs),
            )
        }
        creneauUi.entrees.forEachIndexed { index, entreeUi ->
            if (index > 0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            EntreeRow(
                entree = entreeUi.entree,
                apport = entreeUi.apport,
                onEditClick = { onEditClick(entreeUi.entree) },
                onDeleteClick = { onDeleteClick(entreeUi.entree) },
            )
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
            SmashTextButton(onClick = onConfirm) {
                Text(stringResource(R.string.confirm_action))
            }
        },
        dismissButton = {
            SmashTextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}
