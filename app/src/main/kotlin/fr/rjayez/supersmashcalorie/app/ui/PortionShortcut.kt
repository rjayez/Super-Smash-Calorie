package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SkewedShape
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.GRAMMES_PAR_CENTILITRE
import fr.rjayez.supersmashcalorie.domain.Unite

/** Raccourci penché de portion : un toucher remplit le champ de quantité avec la portion. */
@Composable
internal fun PortionShortcut(
    nom: String,
    grammes: Double,
    unite: Unite,
    personnelle: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val texte = when {
        personnelle && unite == Unite.CL -> stringResource(
            R.string.personal_portion_cl,
            nom,
            formatValeur(grammes / GRAMMES_PAR_CENTILITRE),
        )
        personnelle -> stringResource(R.string.personal_portion, nom, formatGrammes(grammes))
        unite == Unite.CL -> stringResource(
            R.string.default_portion_cl,
            nom,
            formatValeur(grammes / GRAMMES_PAR_CENTILITRE),
        )
        else -> stringResource(R.string.default_portion, nom, formatGrammes(grammes))
    }
    Box(
        modifier = modifier
            .clip(SkewedShape())
            .background(SmashColors.SurfaceHaute)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacings.compact, vertical = Spacings.sm),
    ) {
        Text(
            text = texte,
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
    }
}
