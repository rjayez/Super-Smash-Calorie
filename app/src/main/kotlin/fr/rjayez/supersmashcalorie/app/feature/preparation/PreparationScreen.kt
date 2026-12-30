package fr.rjayez.supersmashcalorie.app.feature.preparation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashProgressBar
import fr.rjayez.supersmashcalorie.app.ui.SmashScreenFrame
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

@Composable
fun PreparationScreen(state: PreparationState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    SmashScreenFrame(titleRes = R.string.app_name, modifier = modifier) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Spacings.md),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                PreparationState.InProgress -> SmashCard(
                    verticalArrangement = Arrangement.spacedBy(Spacings.md),
                ) {
                    SmashProgressBar()
                    Text(
                        text = stringResource(R.string.preparation_en_cours),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmashColors.TexteSecondaire,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                PreparationState.Failed -> SmashCard(
                    verticalArrangement = Arrangement.spacedBy(Spacings.md),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        ErrorMessage(messageRes = R.string.preparation_echec)
                    }
                    SmashButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.preparation_retry))
                    }
                }
                PreparationState.Ready -> Unit
            }
        }
    }
}
