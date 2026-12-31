package fr.rjayez.supersmashcalorie.app.feature.recipes

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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
import fr.rjayez.supersmashcalorie.app.ui.SmashChip
import fr.rjayez.supersmashcalorie.app.ui.SmashChipGroup
import fr.rjayez.supersmashcalorie.app.ui.SmashFullScreenDialog
import fr.rjayez.supersmashcalorie.app.ui.SmashSecondaryButton
import fr.rjayez.supersmashcalorie.app.ui.SmashTextField
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurRecette
import fr.rjayez.supersmashcalorie.domain.UnitePortion

@Composable
fun RecipesScreen(
    state: RecipesUiState,
    onAddClick: () -> Unit,
    onRecetteClick: (RecetteAfficheeUiState) -> Unit,
    onFicheClose: () -> Unit,
    onAjouterClick: (RecetteAfficheeUiState) -> Unit,
    onAjoutCreneauChange: (Creneau) -> Unit,
    onAjoutUniteChange: (UnitePortion) -> Unit,
    onAjoutQuantiteChange: (String) -> Unit,
    onAjoutConfirm: () -> Unit,
    onAjoutCancel: () -> Unit,
    onEditClick: (RecetteAfficheeUiState) -> Unit,
    onDeleteClick: (RecetteAfficheeUiState) -> Unit,
    onEditorNomChange: (String) -> Unit,
    onEditorPoidsCuitChange: (String) -> Unit,
    onEditorNombrePartsChange: (String) -> Unit,
    onEditorQueryChange: (String) -> Unit,
    onEditorAlimentClick: (Aliment) -> Unit,
    onEditorQuantityChange: (String) -> Unit,
    onEditorAddIngredient: () -> Unit,
    onEditorIngredientQuantiteChange: (Int, String) -> Unit,
    onEditorRemoveIngredient: (Int) -> Unit,
    onEditorConfirm: () -> Unit,
    onEditorCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val editor = state.editor
    if (editor != null) {
        RecetteEditorDialog(
            editor = editor,
            onNomChange = onEditorNomChange,
            onPoidsCuitChange = onEditorPoidsCuitChange,
            onNombrePartsChange = onEditorNombrePartsChange,
            onQueryChange = onEditorQueryChange,
            onAlimentClick = onEditorAlimentClick,
            onQuantityChange = onEditorQuantityChange,
            onAddIngredient = onEditorAddIngredient,
            onIngredientQuantiteChange = onEditorIngredientQuantiteChange,
            onRemoveIngredient = onEditorRemoveIngredient,
            onConfirm = onEditorConfirm,
            onCancel = onEditorCancel,
        )
        return
    }
    val fiche = state.fiche
    if (fiche != null) {
        RecetteFicheDialog(fiche = fiche, onClose = onFicheClose)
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
                    if (state.recettes.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            RecetteEmptyCard()
                        }
                    }
                    gridItems(state.recettes, key = { it.recette.id }) { item ->
                        RecetteRow(
                            item = item,
                            onClick = { onRecetteClick(item) },
                            onAjouterClick = { onAjouterClick(item) },
                            onEditClick = { onEditClick(item) },
                            onDeleteClick = { onDeleteClick(item) },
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
                    if (state.recettes.isEmpty()) {
                        RecetteEmptyCard()
                    }
                    state.recettes.forEach { item ->
                        RecetteRow(
                            item = item,
                            onClick = { onRecetteClick(item) },
                            onAjouterClick = { onAjouterClick(item) },
                            onEditClick = { onEditClick(item) },
                            onDeleteClick = { onDeleteClick(item) },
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
            Text(stringResource(R.string.recette_add))
        }
    }
    val ajout = state.ajout
    if (ajout != null) {
        AjoutRecetteDialog(
            ajout = ajout,
            onCreneauChange = onAjoutCreneauChange,
            onUniteChange = onAjoutUniteChange,
            onQuantiteChange = onAjoutQuantiteChange,
            onConfirm = onAjoutConfirm,
            onCancel = onAjoutCancel,
        )
    }
}

@Composable
private fun RecetteEmptyCard() {
    SmashCard {
        Text(
            text = stringResource(R.string.recette_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = SmashColors.Texte,
        )
        Text(
            text = stringResource(R.string.recette_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
            modifier = Modifier.padding(top = Spacings.xs),
        )
    }
}

@Composable
private fun RecetteRow(
    item: RecetteAfficheeUiState,
    onClick: () -> Unit,
    onAjouterClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    SmashCard(modifier = Modifier.clickable(onClick = onClick)) {
        Text(
            text = item.recette.nom.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = SmashColors.Texte,
        )
        Text(
            text = formatValeursPour100g(item.valeursPour100g),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        Text(
            text = stringResource(R.string.recette_poids_part, formatGrammes(item.poidsPartG)),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = Spacings.xs),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmashTextButton(onClick = onAjouterClick) {
                Text(stringResource(R.string.add_action))
            }
            ItemActionsMenu(
                actionsDescription = stringResource(R.string.recette_actions),
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun AjoutRecetteDialog(
    ajout: AjoutRecetteUiState,
    onCreneauChange: (Creneau) -> Unit,
    onUniteChange: (UnitePortion) -> Unit,
    onQuantiteChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    SmashBottomSheet(
        onDismiss = onCancel,
        title = ajout.recette.nom,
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
        Text(
            text = stringResource(R.string.unit_label),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        SmashChipGroup {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                UnitePortion.entries.forEach { unite ->
                    SmashChip(
                        label = stringResource(
                            if (unite == UnitePortion.PARTS) {
                                R.string.recipe_unit_parts_toggle
                            } else {
                                R.string.recipe_unit_grams_toggle
                            },
                        ),
                        selected = ajout.unite == unite,
                        onClick = { onUniteChange(unite) },
                    )
                }
            }
        }
        SmashTextField(
            value = ajout.quantiteInput,
            onValueChange = onQuantiteChange,
            labelRes = if (ajout.unite == UnitePortion.PARTS) {
                R.string.recette_quantity_label_parts
            } else {
                R.string.quantity_label
            },
            errorRes = ajout.quantiteError?.messageRes(ajout.unite),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
}

@Composable
private fun RecetteFicheDialog(
    fiche: RecetteAfficheeUiState,
    onClose: () -> Unit,
) {
    SmashFullScreenDialog(
        title = fiche.recette.nom,
        onDismiss = onClose,
        actions = {
            SmashButton(onClick = onClose) {
                Text(stringResource(R.string.close_action))
            }
        },
    ) {
        SmashCard {
            Text(
                text = formatValeursPour100g(fiche.valeursPour100g),
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.Texte,
            )
            Text(
                text = stringResource(R.string.recette_poids_part, formatGrammes(fiche.poidsPartG)),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
                modifier = Modifier.padding(top = Spacings.sm),
            )
            Text(
                text = formatValeursPart(fiche.valeursPart),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
            )
        }
        Text(
            text = stringResource(R.string.recette_ingredients_label).uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = SmashColors.Texte,
            modifier = Modifier.padding(top = Spacings.xs),
        )
        SmashCard {
            fiche.recette.ingredients.forEachIndexed { index, ingredient ->
                if (index > 0) {
                    HorizontalDivider(
                        color = SmashColors.Bordure,
                        modifier = Modifier.padding(vertical = Spacings.xs),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = ingredient.alimentNom,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SmashColors.Texte,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.entry_quantity, formatGrammes(ingredient.quantiteG)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmashColors.TexteSecondaire,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecetteEditorDialog(
    editor: RecetteEditorUiState,
    onNomChange: (String) -> Unit,
    onPoidsCuitChange: (String) -> Unit,
    onNombrePartsChange: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onAlimentClick: (Aliment) -> Unit,
    onQuantityChange: (String) -> Unit,
    onAddIngredient: () -> Unit,
    onIngredientQuantiteChange: (Int, String) -> Unit,
    onRemoveIngredient: (Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    SmashFullScreenDialog(
        title = stringResource(
            if (editor.id == null) R.string.recette_new_title else R.string.recette_edit_title,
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
        val nomError = editor.validationError?.takeIf { it == ErreurRecette.NOM_VIDE }
        SmashTextField(
            value = editor.nom,
            onValueChange = onNomChange,
            labelRes = R.string.recette_name_label,
            errorRes = nomError?.messageRes(),
        )
        editor.ingredients.forEachIndexed { index, ingredient ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ingredient.alimentNom,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SmashColors.Texte,
                    modifier = Modifier.weight(1f),
                )
                SmashTextButton(onClick = { onRemoveIngredient(index) }) {
                    Text(stringResource(R.string.recette_remove_ingredient))
                }
            }
            QuantityField(
                value = ingredient.quantiteInput,
                onValueChange = { saisie -> onIngredientQuantiteChange(index, saisie) },
                error = ingredient.quantiteError,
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
            SmashTextButton(onClick = onAddIngredient) {
                Text(stringResource(R.string.recette_add_ingredient))
            }
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 160.dp)) {
            items(editor.results, key = { it.id }) { aliment ->
                AlimentResultRow(aliment = aliment, onClick = { onAlimentClick(aliment) })
            }
        }
        SmashTextField(
            value = editor.poidsCuitInput,
            onValueChange = onPoidsCuitChange,
            labelRes = R.string.recette_poids_cuit_label,
            errorRes = editor.poidsCuitError?.messageRes(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        SmashTextField(
            value = editor.nombrePartsInput,
            onValueChange = onNombrePartsChange,
            labelRes = R.string.recette_nombre_parts_label,
            errorRes = editor.nombrePartsError?.messageRes(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        editor.validationError?.takeIf { it != ErreurRecette.NOM_VIDE }?.let { erreur ->
            ErrorMessage(messageRes = erreur.messageRes())
        }
    }
}

@Composable
private fun formatValeursPour100g(valeurs: Apport): String = stringResource(
    R.string.recette_valeurs_pour_100g,
    formatKcal(valeurs.kcal),
    formatValeur(valeurs.proteines),
    formatValeur(valeurs.glucides),
    formatValeur(valeurs.lipides),
)

@Composable
private fun formatValeursPart(valeurs: Apport): String = stringResource(
    R.string.recette_valeurs_part,
    formatKcal(valeurs.kcal),
    formatValeur(valeurs.proteines),
    formatValeur(valeurs.glucides),
    formatValeur(valeurs.lipides),
)
