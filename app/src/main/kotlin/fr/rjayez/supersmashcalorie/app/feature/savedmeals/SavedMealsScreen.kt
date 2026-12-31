package fr.rjayez.supersmashcalorie.app.feature.savedmeals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.AlimentResultRow
import fr.rjayez.supersmashcalorie.app.ui.CreneauChips
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.ItemActionsMenu
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.SmashBottomSheet
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashFullScreenDialog
import fr.rjayez.supersmashcalorie.app.ui.SmashSecondaryButton
import fr.rjayez.supersmashcalorie.app.ui.SmashTextField
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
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
        return
    }
    Column(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            if (maxWidth > maxHeight) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Spacings.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacings.compact),
                    verticalArrangement = Arrangement.spacedBy(Spacings.compact),
                ) {
                    if (state.combinaisons.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            CombinaisonEmptyCard()
                        }
                    }
                    gridItems(state.combinaisons, key = { it.id }) { combinaison ->
                        CombinaisonRow(
                            combinaison = combinaison,
                            onAjouterClick = { onAjouterClick(combinaison) },
                            onEditClick = { onEditClick(combinaison) },
                            onDeleteClick = { onDeleteClick(combinaison) },
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(Spacings.md),
                    verticalArrangement = Arrangement.spacedBy(Spacings.compact),
                ) {
                    if (state.combinaisons.isEmpty()) {
                        CombinaisonEmptyCard()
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
            }
        }
        SmashButton(
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacings.md, vertical = Spacings.compact),
        ) {
            Text(stringResource(R.string.combinaison_add))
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
}

@Composable
private fun CombinaisonEmptyCard() {
    SmashCard {
        Text(
            text = stringResource(R.string.combinaison_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = SmashColors.Texte,
        )
        Text(
            text = stringResource(R.string.combinaison_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
            modifier = Modifier.padding(top = Spacings.xs),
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
        Text(
            text = combinaison.nom.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = SmashColors.Texte,
        )
        combinaison.lignes.forEach { ligne ->
            Text(
                text = formatLigne(ligne),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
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
    SmashBottomSheet(
        onDismiss = onCancel,
        title = ajout.combinaison.nom,
        actions = {
            SmashSecondaryButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
            SmashButton(
                onClick = onConfirm,
                enabled = ajout.creneau != null && !ajout.enCours,
            ) {
                Text(stringResource(R.string.add_action))
            }
        },
    ) {
        ajout.erreur?.let { erreur ->
            ErrorMessage(messageRes = erreur.messageRes())
        }
        Text(
            text = stringResource(R.string.slot_label),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        CreneauChips(
            selected = ajout.creneau,
            onSelect = onCreneauChange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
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
            SmashSecondaryButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
            SmashButton(onClick = onConfirm) {
                Text(stringResource(R.string.editor_save_action))
            }
        },
    ) {
        val nomError = editor.validationError?.takeIf { it == ErreurCombinaison.NOM_VIDE }
        SmashTextField(
            value = editor.nom,
            onValueChange = onNomChange,
            labelRes = R.string.combinaison_name_label,
            errorRes = nomError?.messageRes(),
        )
        editor.lignes.forEachIndexed { index, ligne ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ligne.alimentNom,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SmashColors.Texte,
                    modifier = Modifier.weight(1f),
                )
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
        SmashTextField(
            value = editor.query,
            onValueChange = onQueryChange,
            labelRes = R.string.search_food,
        )
        val selectedAliment = editor.selectedAliment
        if (selectedAliment != null) {
            Text(
                text = selectedAliment.nom,
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.Texte,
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
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 160.dp)) {
            items(editor.results, key = { it.id }) { aliment ->
                AlimentResultRow(aliment = aliment, onClick = { onAlimentClick(aliment) })
            }
        }
        editor.validationError?.takeIf { it != ErreurCombinaison.NOM_VIDE }?.let { erreur ->
            ErrorMessage(messageRes = erreur.messageRes())
        }
    }
}
