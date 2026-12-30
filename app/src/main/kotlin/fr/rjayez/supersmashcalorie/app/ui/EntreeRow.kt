package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.quantiteDansUnite

/** Ligne d'entrée : nom, quantité, kcal et macronutriments, avec un menu d'actions Modifier et Supprimer. */
@Composable
internal fun EntreeRow(
    entree: Entree,
    apport: Apport,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val quantite = formatValeur(quantiteDansUnite(entree))
    val quantiteTexte = if (entree.unite == Unite.CL) {
        stringResource(R.string.entry_quantity_cl, quantite)
    } else {
        stringResource(R.string.entry_quantity, quantite)
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = Spacings.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entree.alimentNom,
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.Texte,
            )
            Text(
                text = listOf(
                    quantiteTexte,
                    stringResource(R.string.entry_kcal, formatKcal(apport.kcal)),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
            )
            Text(
                text = macrosSummary(apport),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
            )
        }
        ItemActionsMenu(
            actionsDescription = stringResource(R.string.entry_actions),
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

/** Ligne de macronutriments d'un apport : protéines, glucides et lipides, valeurs inconnues en « ? ». */
@Composable
internal fun macrosSummary(apport: Apport): String = listOf(
    stringResource(R.string.entry_proteins, formatGrammes(apport.proteines)),
    stringResource(R.string.entry_carbs, formatGrammes(apport.glucides)),
    stringResource(R.string.entry_fat, formatGrammes(apport.lipides)),
).joinToString(" · ")
