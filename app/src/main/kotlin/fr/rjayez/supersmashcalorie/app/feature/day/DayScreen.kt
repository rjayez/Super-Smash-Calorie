package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.EmptyScreen

@Composable
fun DayScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        EmptyScreen(titleRes = R.string.screen_day)
        Text(
            text = stringResource(R.string.mention_ciqual),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }
}
