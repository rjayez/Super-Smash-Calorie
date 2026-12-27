package fr.rjayez.supersmashcalorie.app.feature.savedmeals

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.EmptyScreen

@Composable
fun SavedMealsScreen(modifier: Modifier = Modifier) {
    EmptyScreen(titleRes = R.string.screen_saved_meals, modifier = modifier)
}
