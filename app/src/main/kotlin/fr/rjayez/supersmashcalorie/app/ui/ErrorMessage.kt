package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

/** Message d'erreur commun, dans la couleur d'erreur du thème. */
@Composable
internal fun ErrorMessage(@StringRes messageRes: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(messageRes),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier,
    )
}
