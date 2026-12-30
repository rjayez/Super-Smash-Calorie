package fr.rjayez.supersmashcalorie.app.feature.savedmeals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.AlimentResultRow
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.ItemActionsMenu
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashFullScreenDialog
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison

@Composable
fun SavedMealsScreen(
    state: SavedMealsUiState,
    onAddClick: () -> Unit,
    onAjouterClick: (Combinaison) -> Unit,
    onAjoutCreneauChange: (Creneau) -> Unit,
    onAjoutConfirm: () -> Unit,
    onAjoutCancel: () -> Unit,
    onEditClick: (Combinaison) -> Unit,
    onDeleteClick: (Combinaison) -> Unit,
    onEditorNomChange: (String) -> Unit,
    onEditorQueryChange: (String) -> Unit,
    onEditorAlimentClick: (Aliment) -> Unit,
    onEditorQuantityChange: (String) -> Unit,
    onEditorAddLigne: () -> Unit,
    onEditorLigneQuantiteChange: (Int, String) -> Unit,
    onEditorRemoveLigne: (Int) -> Unit,
    onEditorConfirm: () -> Unit,
    onEditorCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacings.md),
        verticalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        SmashButton(onClick = onAddClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.combinaison_add))
        }
        if (state.combinaisons.isEmpty()) {
            SmashCard {
                Text(
                    text = stringResource(R.string.combinaison_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(R.string.combinaison_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacings.xs),
                )
            }
        }
        state.combinaisons.forEach { combinaison ->
            CombinaisonRow(
                combinaison = combinaison,
                onAjouterClick = { onAjouterClick(combinaison) },
                onEditClick = { onEditClick(combinaison) },
                onDeleteClick = { onDeleteClick(combinaison) },
            )
        }
    }
    val ajout = state.ajout
    if (ajout != null) {
        AjoutCombinaisonDialog(
            ajout = ajout,
            onCreneauChange = onAjoutCreneauChange,
            onConfirm = onAjoutConfirm,
            onCancel = onAjoutCancel,
        )
    }
    val editor = state.editor
    if (editor != null) {
        CombinaisonEditorDialog(
            editor = editor,
            onNomChange = onEditorNomChange,
            onQueryChange = onEditorQueryChange,
            onAlimentClick = onEditorAlimentClick,
            onQuantityChange = onEditorQuantityChange,
            onAddLigne = onEditorAddLigne,
            onLigneQuantiteChange = onEditorLigneQuantiteChange,
            onRemoveLigne = onEditorRemoveLigne,
            onConfirm = onEditorConfirm,
            onCancel = onEditorCancel,
        )
    }
}

@Composable
private fun CombinaisonRow(
    combinaison: Combinaison,
    onAjouterClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    SmashCard {
        Text(text = combinaison.nom, style = MaterialTheme.typography.titleMedium)
        combinaison.lignes.forEach { ligne ->
            Text(
                text = formatLigne(ligne),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = Spacings.xs),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmashTextButton(onClick = onAjouterClick) {
                Text(stringResource(R.string.add_action))
            }
            ItemActionsMenu(
                actionsDescription = stringResource(R.string.combinaison_actions),
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun AjoutCombinaisonDialog(
    ajout: AjoutCombinaisonUiState,
    onCreneauChange: (Creneau) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(ajout.combinaison.nom) },
        text = {
            Column {
                Text(stringResource(R.string.slot_label), style = MaterialTheme.typography.titleSmall)
                Creneau.entries.forEach { creneau ->
                    Row(
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).selectable(
                            selected = ajout.creneau == creneau,
                            onClick = { onCreneauChange(creneau) },
                            role = Role.RadioButton,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = ajout.creneau == creneau, onClick = null)
                        Text(stringResource(creneau.labelRes()))
                    }
                }
                ajout.erreur?.let { erreur ->
                    ErrorMessage(messageRes = erreur.messageRes())
                }
            }
        },
        confirmButton = {
            SmashTextButton(onClick = onConfirm, enabled = ajout.creneau != null && !ajout.enCours) {
                Text(stringResource(R.string.add_action))
            }
        },
        dismissButton = {
            SmashTextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}

@Composable
private fun formatLigne(ligne: LigneCombinaison): String = listOf(
    ligne.alimentNom,
    stringResource(R.string.entry_quantity, formatGrammes(ligne.quantiteG)),
).joinToString(" · ")

@Composable
private fun CombinaisonEditorDialog(
    editor: CombinaisonEditorUiState,
    onNomChange: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onAlimentClick: (Aliment) -> Unit,
    onQuantityChange: (String) -> Unit,
    onAddLigne: () -> Unit,
    onLigneQuantiteChange: (Int, String) -> Unit,
    onRemoveLigne: (Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    SmashFullScreenDialog(
        title = stringResource(
            if (editor.id == null) R.string.combinaison_new_title else R.string.combinaison_edit_title,
        ),
        onDismiss = onCancel,
        actions = {
            SmashTextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
            SmashTextButton(onClick = onConfirm) {
                Text(stringResource(R.string.confirm_action))
            }
        },
    ) {
        val nomError = editor.validationError?.takeIf { it == ErreurCombinaison.NOM_VIDE }
        val nomErrorMessage = nomError?.let { stringResource(it.messageRes()) }
        OutlinedTextField(
            value = editor.nom,
            onValueChange = onNomChange,
            label = { Text(stringResource(R.string.combinaison_name_label)) },
            singleLine = true,
            isError = nomError != null,
            supportingText = nomError?.let { erreur ->
                { ErrorMessage(erreur.messageRes()) }
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (nomErrorMessage != null) error(nomErrorMessage) },
        )
        editor.lignes.forEachIndexed { index, ligne ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = ligne.alimentNom, modifier = Modifier.weight(1f))
                SmashTextButton(onClick = { onRemoveLigne(index) }) {
                    Text(stringResource(R.string.combinaison_remove_line))
                }
            }
            QuantityField(
                value = ligne.quantiteInput,
                onValueChange = { saisie -> onLigneQuantiteChange(index, saisie) },
                error = ligne.quantiteError,
            )
        }
        OutlinedTextField(
            value = editor.query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.search_food)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 160.dp)) {
            items(editor.results, key = { it.id }) { aliment ->
                AlimentResultRow(aliment = aliment, onClick = { onAlimentClick(aliment) })
            }
        }
        val selectedAliment = editor.selectedAliment
        if (selectedAliment != null) {
            Text(
                text = selectedAliment.nom,
                style = MaterialTheme.typography.bodyLarge,
            )
            QuantityField(
                value = editor.quantityInput,
                onValueChange = onQuantityChange,
                error = editor.quantityError,
            )
            SmashTextButton(onClick = onAddLigne) {
                Text(stringResource(R.string.combinaison_add_line))
            }
        }
        editor.validationError?.takeIf { it != ErreurCombinaison.NOM_VIDE }?.let { erreur ->
            ErrorMessage(messageRes = erreur.messageRes())
        }
    }
}
