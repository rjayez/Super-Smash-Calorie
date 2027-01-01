package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.quantiteDansUnite

/** Ligne d'Entrée du Jour : nom, quantité et macros en secondaire, kcal à droite ; un toucher ouvre la fiche de modification. */
@Composable
internal fun EntreeRow(
    entree: Entree,
    apport: Apport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val quantite = formatValeur(quantiteDansUnite(entree))
    val quantiteTexte = if (entree.unite == Unite.CL) {
        stringResource(R.string.entry_quantity_cl, quantite)
    } else {
        stringResource(R.string.entry_quantity, quantite)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = Spacings.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entree.alimentNom,
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.Texte,
            )
            Text(
                text = listOf(quantiteTexte, macrosSummary(apport)).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
            )
        }
        Text(
            text = stringResource(R.string.entry_kcal, formatKcal(apport.kcal)),
            style = MaterialTheme.typography.bodyLarge,
            color = SmashColors.Texte,
            modifier = Modifier.padding(start = Spacings.sm),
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
