package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashSecondaryButton
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.PropositionAjustement
import fr.rjayez.supersmashcalorie.domain.SensAjustement

/** Carte de proposition d'ajustement affichée en haut du Profil après « Plus tard ». */
@Composable
internal fun PropositionAjustementCard(
    proposition: PropositionAjustement,
    onAccepter: () -> Unit,
    onRefuser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SmashCard(
        modifier = modifier,
        accentColor = SmashColors.AccentViolet,
        verticalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        PropositionAjustementContenu(proposition)
        PropositionAjustementActions(
            onAccepter = onAccepter,
            onRefuser = onRefuser,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Popup de proposition d'ajustement, affichée au lancement tant que la réponse attend. */
@Composable
internal fun PropositionAjustementPopup(
    proposition: PropositionAjustement,
    onAccepter: () -> Unit,
    onRefuser: () -> Unit,
    onPlusTard: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onPlusTard,
        containerColor = SmashColors.Surface,
        titleContentColor = SmashColors.Texte,
        textContentColor = SmashColors.Texte,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = stringResource(R.string.proposition_titre),
                style = MaterialTheme.typography.titleSmall,
                color = SmashColors.Texte,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                PropositionAjustementContenu(proposition)
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacings.sm),
            ) {
                PropositionAjustementActions(
                    onAccepter = onAccepter,
                    onRefuser = onRefuser,
                    modifier = Modifier.fillMaxWidth(),
                )
                SmashTextButton(
                    onClick = onPlusTard,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.proposition_plus_tard))
                }
            }
        },
    )
}

@Composable
private fun PropositionAjustementActions(
    onAccepter: () -> Unit,
    onRefuser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        val padding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
        SmashButton(
            onClick = onAccepter,
            modifier = Modifier.weight(1f),
            contentPadding = padding,
        ) {
            Text(stringResource(R.string.proposition_accepter))
        }
        SmashSecondaryButton(
            onClick = onRefuser,
            modifier = Modifier.weight(1f),
            contentPadding = padding,
        ) {
            Text(stringResource(R.string.proposition_refuser))
        }
    }
}

@Composable
private fun PropositionAjustementContenu(proposition: PropositionAjustement) {
    val (causeRes, ecartRes) = when (proposition.sens) {
        SensAjustement.BAISSER_OBJECTIF ->
            R.string.proposition_perte_lente to R.string.proposition_ecart_moins
        SensAjustement.AUGMENTER_OBJECTIF ->
            R.string.proposition_perte_rapide to R.string.proposition_ecart_plus
    }
    Text(
        text = stringResource(causeRes),
        style = MaterialTheme.typography.titleSmall,
        color = SmashColors.Texte,
    )
    Text(
        text = stringResource(ecartRes),
        style = MaterialTheme.typography.bodyLarge,
        color = SmashColors.TexteSecondaire,
    )
    Text(
        text = stringResource(
            R.string.proposition_objectif,
            proposition.objectifActuel,
            proposition.nouvelObjectif,
        ),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}
