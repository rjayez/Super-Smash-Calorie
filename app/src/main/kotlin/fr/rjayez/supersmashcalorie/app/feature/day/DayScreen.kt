package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.CreneauChips
import fr.rjayez.supersmashcalorie.app.ui.EntreeRow
import fr.rjayez.supersmashcalorie.app.ui.PortionShortcut
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.SmashBottomSheet
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashPlusButton
import fr.rjayez.supersmashcalorie.app.ui.SmashProgressBar
import fr.rjayez.supersmashcalorie.app.ui.SmashSecondaryButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatPourcentage
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.macrosSummary
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.GRAMMES_PAR_CENTILITRE
import fr.rjayez.supersmashcalorie.domain.Unite

@Composable
fun DayScreen(
    state: DayUiState,
    onEditClick: (Entree) -> Unit,
    onEditQuantityChange: (String) -> Unit,
    onEditConfirm: () -> Unit,
    onEditCancel: () -> Unit,
    onDeleteClick: (Entree) -> Unit,
    modifier: Modifier = Modifier,
    onAddClick: (Creneau) -> Unit = {},
    onEditCreneauChange: (Creneau) -> Unit = {},
    onDeleteConfirm: () -> Unit = {},
    onDeleteCancel: () -> Unit = {},
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            Row(
                modifier = Modifier.fillMaxSize().padding(Spacings.md),
                horizontalArrangement = Arrangement.spacedBy(Spacings.md),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacings.compact),
                ) {
                    DaySummary(state = state)
                    MentionCiqual()
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacings.compact),
                ) {
                    state.creneaux.forEach { creneauUi ->
                        CreneauSection(
                            creneauUi = creneauUi,
                            onEditClick = onEditClick,
                            onAddClick = { onAddClick(creneauUi.creneau) },
                        )
                    }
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
                DaySummary(state = state)
                state.creneaux.forEach { creneauUi ->
                    CreneauSection(
                        creneauUi = creneauUi,
                        onEditClick = onEditClick,
                        onAddClick = { onAddClick(creneauUi.creneau) },
                    )
                }
                MentionCiqual()
            }
        }
    }
    val editEntree = state.editEntree
    if (editEntree != null) {
        EditEntreeSheet(
            editEntree = editEntree,
            onQuantityChange = onEditQuantityChange,
            onCreneauChange = onEditCreneauChange,
            onConfirm = onEditConfirm,
            onCancel = onEditCancel,
            onDeleteClick = if (state.suppressionEntree == null) {
                { onDeleteClick(editEntree.entree) }
            } else {
                null
            },
        )
    }
    val suppression = state.suppressionEntree
    if (editEntree != null && suppression != null) {
        DeleteEntreeDialog(
            nom = suppression.alimentNom,
            onConfirm = onDeleteConfirm,
            onCancel = onDeleteCancel,
        )
    }
}

@Composable
private fun DaySummary(state: DayUiState) {
    val resteNegatif = (state.resteKcal ?: 0.0) < 0.0
    val resteTexte = formatKcal(state.resteKcal).replace('-', '−')
    SmashCard(verticalArrangement = Arrangement.spacedBy(Spacings.compact)) {
        if (resteNegatif) {
            Text(
                text = stringResource(R.string.day_exceeded).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = SmashColors.Ambre,
            )
        } else {
            Text(
                text = stringResource(R.string.day_remaining_label),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacings.xs),
        ) {
            Text(
                text = resteTexte,
                style = MaterialTheme.typography.headlineLarge,
                color = when {
                    resteNegatif -> SmashColors.Ambre
                    state.resteKcal == null -> SmashColors.TexteDesactive
                    else -> SmashColors.Texte
                },
            )
            Text(
                text = stringResource(R.string.day_kcal_unit),
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.TexteSecondaire,
                modifier = Modifier.padding(bottom = Spacings.sm),
            )
        }
        Text(
            text = listOf(
                stringResource(R.string.day_consumed, formatKcal(state.consomme.kcal)),
                "·",
                state.objectifKcal?.let { objectif ->
                    stringResource(R.string.day_goal, objectif.toString())
                } ?: stringResource(R.string.day_goal_missing),
            ).joinToString(" "),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        val objectif = state.objectifKcal
        val consommeKcal = state.consomme.kcal
        val jauge = if (objectif != null && objectif > 0 && consommeKcal != null) {
            (consommeKcal / objectif).toFloat()
        } else {
            0f
        }
        SmashProgressBar(
            progress = jauge,
            color = if (resteNegatif) SmashColors.Ambre else MaterialTheme.colorScheme.primary,
        )
        state.objectifsMacros?.let { objectifs ->
            MacroBar(
                label = stringResource(R.string.macro_proteins),
                color = SmashColors.Proteines,
                consomme = state.consomme.proteines,
                objectif = objectifs.proteines,
            )
            MacroBar(
                label = stringResource(R.string.macro_carbs),
                color = SmashColors.Glucides,
                consomme = state.consomme.glucides,
                objectif = objectifs.glucides,
            )
            MacroBar(
                label = stringResource(R.string.macro_fat),
                color = SmashColors.Lipides,
                consomme = state.consomme.lipides,
                objectif = objectifs.lipides,
            )
        }
    }
}

@Composable
private fun MentionCiqual() {
    Text(
        text = stringResource(R.string.mention_ciqual),
        style = MaterialTheme.typography.bodySmall,
        color = SmashColors.TexteSecondaire,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = Spacings.xs),
    )
}

@Composable
private fun MacroBar(
    label: String,
    color: Color,
    consomme: Double?,
    objectif: Int,
) {
    val texte = stringResource(
        R.string.day_macro,
        label,
        formatGrammes(consomme),
        objectif.toString(),
        formatPourcentage(consomme, objectif),
    )
    val style = MaterialTheme.typography.bodyMedium
    val texteColore = buildAnnotatedString {
        val separateur = " : "
        val index = texte.indexOf(separateur)
        if (index >= 0) {
            withStyle(SpanStyle(color = color)) { append(texte.substring(0, index)) }
            withStyle(SpanStyle(color = SmashColors.TexteSecondaire)) { append(texte.substring(index)) }
        } else {
            append(texte)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacings.xs)) {
        Text(text = texteColore, style = style)
        val progress = if (consomme == null || objectif <= 0) 0f else (consomme / objectif).toFloat()
        SmashProgressBar(progress = progress, color = color, height = 10.dp)
    }
}

@Composable
private fun CreneauSection(
    creneauUi: CreneauUiState,
    onEditClick: (Entree) -> Unit,
    onAddClick: () -> Unit,
) {
    var deplie by remember(creneauUi.creneau) { mutableStateOf(true) }
    SmashCard(accentColor = SmashColors.AccentCyan) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { deplie = !deplie }
                .padding(vertical = Spacings.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(creneauUi.creneau.labelRes()).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = SmashColors.Texte,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.entry_kcal, formatKcal(creneauUi.total.kcal)),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            SmashPlusButton(
                onClick = onAddClick,
                contentDescription = stringResource(
                    R.string.add_to_creneau,
                    stringResource(creneauUi.creneau.labelRes()),
                ),
                size = 32.dp,
            )
        }
        if (deplie) {
            if (creneauUi.entrees.isEmpty()) {
                Text(
                    text = stringResource(R.string.slot_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmashColors.TexteSecondaire,
                    modifier = Modifier.padding(top = Spacings.xs),
                )
            } else {
                creneauUi.entrees.forEachIndexed { index, entreeUi ->
                    if (index > 0) {
                        HorizontalDivider(color = SmashColors.Bordure)
                    }
                    EntreeRow(
                        entree = entreeUi.entree,
                        apport = entreeUi.apport,
                        onClick = { onEditClick(entreeUi.entree) },
                    )
                }
                Text(
                    text = macrosSummary(creneauUi.total),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmashColors.TexteSecondaire,
                    modifier = Modifier.padding(top = Spacings.xs),
                )
            }
        }
    }
}

/** Fiche de modification d'une Entrée : quantité dans son unité, aperçu et créneau. */
@Composable
private fun EditEntreeSheet(
    editEntree: EditEntreeUiState,
    onQuantityChange: (String) -> Unit,
    onCreneauChange: (Creneau) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDeleteClick: (() -> Unit)?,
) {
    SmashBottomSheet(
        onDismiss = onCancel,
        title = editEntree.entree.alimentNom,
        actions = {
            if (onDeleteClick != null) {
                BoutonSupprimerNeutre(onClick = onDeleteClick)
            }
            SmashButton(onClick = onConfirm) {
                Text(stringResource(R.string.editor_save_action))
            }
        },
    ) {
        editEntree.portion?.let { portion ->
            val quantitePortion = if (editEntree.entree.unite == Unite.CL) {
                portion.grammes / GRAMMES_PAR_CENTILITRE
            } else {
                portion.grammes
            }
            PortionShortcut(
                nom = portion.nom,
                grammes = portion.grammes,
                unite = editEntree.entree.unite,
                personnelle = portion.personnelle,
                onClick = { onQuantityChange(formatValeur(quantitePortion)) },
            )
        }
        QuantityField(
            value = editEntree.quantityInput,
            onValueChange = onQuantityChange,
            error = editEntree.quantityError,
            unite = editEntree.entree.unite,
        )
        Text(
            text = stringResource(R.string.entry_preview, formatKcal(editEntree.apercu?.kcal)),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        ApercuMacros(apport = editEntree.apercu)
        Text(
            text = stringResource(R.string.slot_label),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        CreneauChips(
            selected = editEntree.creneau,
            onSelect = onCreneauChange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Aperçu des trois macros avec leur nom coloré et leur valeur, « ? » si inconnue. */
@Composable
private fun ApercuMacros(apport: Apport?) {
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

private fun AnnotatedString.Builder.appendMacro(nom: String, grammes: Double?, couleur: Color) {
    withStyle(SpanStyle(color = couleur)) { append(nom) }
    withStyle(SpanStyle(color = SmashColors.TexteSecondaire)) { append(" ${formatGrammes(grammes)} g") }
}

/** Bouton secondaire « Supprimer » neutre, avec icône corbeille, jamais rouge. */
@Composable
private fun BoutonSupprimerNeutre(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
) {
    SmashSecondaryButton(onClick = onClick, modifier = modifier, contentPadding = contentPadding) {
        Icon(
            painter = painterResource(R.drawable.ic_delete),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = stringResource(R.string.delete_action),
            modifier = Modifier.padding(start = Spacings.xs),
        )
    }
}

/** Boîte de confirmation de suppression d'une Entrée : Annuler principal, Supprimer neutre. */
@Composable
private fun DeleteEntreeDialog(
    nom: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = SmashColors.Surface,
        titleContentColor = SmashColors.Texte,
        textContentColor = SmashColors.Texte,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = stringResource(R.string.delete_entree_title),
                style = MaterialTheme.typography.titleSmall,
                color = SmashColors.Texte,
            )
        },
        text = {
            Text(
                text = nom,
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.Texte,
            )
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
            ) {
                val padding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                BoutonSupprimerNeutre(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    contentPadding = padding,
                )
                SmashButton(onClick = onCancel, modifier = Modifier.weight(1f), contentPadding = padding) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        },
    )
}
