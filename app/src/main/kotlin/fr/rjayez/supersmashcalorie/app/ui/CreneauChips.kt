package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Creneau

/** Quatre raccourcis penchés de créneau, à choix unique, sur deux lignes. */
@Composable
internal fun CreneauChips(
    selected: Creneau?,
    onSelect: (Creneau) -> Unit,
    modifier: Modifier = Modifier,
) {
    SmashChipGroup(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacings.xs)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                Creneau.entries.take(2).forEach { creneau ->
                    SmashChip(
                        label = stringResource(creneau.labelRes()),
                        selected = selected == creneau,
                        onClick = { onSelect(creneau) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                Creneau.entries.drop(2).forEach { creneau ->
                    SmashChip(
                        label = stringResource(creneau.labelRes()),
                        selected = selected == creneau,
                        onClick = { onSelect(creneau) },
                    )
                }
            }
        }
    }
}
