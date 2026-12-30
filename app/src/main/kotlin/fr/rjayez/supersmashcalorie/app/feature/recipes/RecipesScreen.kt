package fr.rjayez.supersmashcalorie.app.feature.recipes

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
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
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.messageRes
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacings.md),
        verticalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        SmashButton(onClick = onAddClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.recette_add))
        }
        if (state.recettes.isEmpty()) {
            SmashCard {
                Text(
                    text = stringResource(R.string.recette_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(R.string.recette_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacings.xs),
                )
            }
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
    val fiche = state.fiche
    if (fiche != null) {
        RecetteFicheDialog(fiche = fiche, onClose = onFicheClose)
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
        Text(text = item.recette.nom, style = MaterialTheme.typography.titleMedium)
        Text(
            text = formatValeursPour100g(item.valeursPour100g),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.recette_poids_part, formatGrammes(item.poidsPartG)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(ajout.recette.nom) },
        text = {
            Column {
                Text(stringResource(R.string.slot_label), style = MaterialTheme.typography.titleSmall)
                Creneau.entries.forEach { creneau ->
                    RadioOption(
                        labelRes = creneau.labelRes(),
                        selected = ajout.creneau == creneau,
                        onClick = { onCreneauChange(creneau) },
                    )
                }
                Text(stringResource(R.string.unit_label), style = MaterialTheme.typography.titleSmall)
                UnitePortion.entries.forEach { unite ->
                    RadioOption(
                        labelRes = if (unite == UnitePortion.PARTS) R.string.unit_parts else R.string.unit_g,
                        selected = ajout.unite == unite,
                        onClick = { onUniteChange(unite) },
                    )
                }
                val quantiteErrorMessage = ajout.quantiteError?.let {
                    stringResource(it.messageRes(ajout.unite))
                }
                OutlinedTextField(
                    value = ajout.quantiteInput,
                    onValueChange = onQuantiteChange,
                    label = {
                        Text(
                            stringResource(
                                if (ajout.unite == UnitePortion.PARTS) {
                                    R.string.recette_quantity_label_parts
                                } else {
                                    R.string.quantity_label
                                },
                            ),
                        )
                    },
                    singleLine = true,
                    isError = ajout.quantiteError != null,
                    supportingText = ajout.quantiteError?.let { erreur ->
                        { ErrorMessage(erreur.messageRes(ajout.unite)) }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { if (quantiteErrorMessage != null) error(quantiteErrorMessage) },
                )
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
private fun RadioOption(
    @StringRes labelRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(stringResource(labelRes))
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
            SmashTextButton(onClick = onClose) {
                Text(stringResource(R.string.close_action))
            }
        },
    ) {
        SmashCard {
            Text(
                text = formatValeursPour100g(fiche.valeursPour100g),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(R.string.recette_poids_part, formatGrammes(fiche.poidsPartG)),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = Spacings.sm),
            )
            Text(
                text = formatValeursPart(fiche.valeursPart),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            text = stringResource(R.string.recette_ingredients_label),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = Spacings.xs),
        )
        SmashCard {
            fiche.recette.ingredients.forEachIndexed { index, ingredient ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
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
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.entry_quantity, formatGrammes(ingredient.quantiteG)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            SmashTextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
            SmashTextButton(onClick = onConfirm) {
                Text(stringResource(R.string.confirm_action))
            }
        },
    ) {
        val nomError = editor.validationError?.takeIf { it == ErreurRecette.NOM_VIDE }
        val nomErrorMessage = nomError?.let { stringResource(it.messageRes()) }
        OutlinedTextField(
            value = editor.nom,
            onValueChange = onNomChange,
            label = { Text(stringResource(R.string.recette_name_label)) },
            singleLine = true,
            isError = nomError != null,
            supportingText = nomError?.let { erreur ->
                { ErrorMessage(erreur.messageRes()) }
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (nomErrorMessage != null) error(nomErrorMessage) },
        )
        editor.ingredients.forEachIndexed { index, ingredient ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = ingredient.alimentNom, modifier = Modifier.weight(1f))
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
            SmashTextButton(onClick = onAddIngredient) {
                Text(stringResource(R.string.recette_add_ingredient))
            }
        }
        val poidsCuitErrorMessage = editor.poidsCuitError?.let { stringResource(it.messageRes()) }
        OutlinedTextField(
            value = editor.poidsCuitInput,
            onValueChange = onPoidsCuitChange,
            label = { Text(stringResource(R.string.recette_poids_cuit_label)) },
            singleLine = true,
            isError = editor.poidsCuitError != null,
            supportingText = editor.poidsCuitError?.let { erreur ->
                { ErrorMessage(erreur.messageRes()) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (poidsCuitErrorMessage != null) error(poidsCuitErrorMessage) },
        )
        val nombrePartsErrorMessage = editor.nombrePartsError?.let { stringResource(it.messageRes()) }
        OutlinedTextField(
            value = editor.nombrePartsInput,
            onValueChange = onNombrePartsChange,
            label = { Text(stringResource(R.string.recette_nombre_parts_label)) },
            singleLine = true,
            isError = editor.nombrePartsError != null,
            supportingText = editor.nombrePartsError?.let { erreur ->
                { ErrorMessage(erreur.messageRes()) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (nombrePartsErrorMessage != null) error(nombrePartsErrorMessage) },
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
