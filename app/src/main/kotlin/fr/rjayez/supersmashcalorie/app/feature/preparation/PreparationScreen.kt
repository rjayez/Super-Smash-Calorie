package fr.rjayez.supersmashcalorie.app.feature.preparation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.SmashProgressBar
import fr.rjayez.supersmashcalorie.app.ui.SmashScreenFrame
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

@Composable
fun PreparationScreen(state: PreparationState, modifier: Modifier = Modifier) {
    SmashScreenFrame(titleRes = R.string.screen_preparation, modifier = modifier) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Spacings.md),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                PreparationState.InProgress -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SmashProgressBar(modifier = Modifier.width(240.dp))
                    Spacer(modifier = Modifier.height(Spacings.md))
                    Text(
                        text = stringResource(R.string.preparation_en_cours),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PreparationState.Failed -> ErrorMessage(messageRes = R.string.preparation_echec)
                PreparationState.Ready -> Unit
            }
        }
    }
}
