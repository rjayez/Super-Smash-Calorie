package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.EmptyScreen

@Composable
fun ProfileWeightScreen(modifier: Modifier = Modifier) {
    EmptyScreen(titleRes = R.string.screen_profile_weight, modifier = modifier)
}
