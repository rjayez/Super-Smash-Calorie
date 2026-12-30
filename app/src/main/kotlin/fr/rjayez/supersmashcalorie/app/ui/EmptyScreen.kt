package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/** État vide commun : un titre centré quand l'écran n'a encore rien à montrer. */
@Composable
fun EmptyScreen(@StringRes titleRes: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(Spacings.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(titleRes).uppercase(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
    }
}
