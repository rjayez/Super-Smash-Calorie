package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.quantiteDansUnite

/** Ligne d'entrée : nom, quantité, kcal et macronutriments, avec les actions Modifier et Supprimer. */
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
    Column(modifier = modifier.fillMaxWidth().padding(vertical = Spacings.xs)) {
        Text(text = entree.alimentNom, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = listOf(
                quantiteTexte,
                stringResource(R.string.entry_kcal, formatKcal(apport.kcal)),
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = listOf(
                stringResource(R.string.entry_proteins, formatGrammes(apport.proteines)),
                stringResource(R.string.entry_carbs, formatGrammes(apport.glucides)),
                stringResource(R.string.entry_fat, formatGrammes(apport.lipides)),
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
