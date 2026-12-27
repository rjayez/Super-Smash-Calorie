package fr.rjayez.supersmashcalorie.app.feature.recipes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.EmptyScreen

@Composable
fun RecipesScreen(modifier: Modifier = Modifier) {
    EmptyScreen(titleRes = R.string.screen_recipes, modifier = modifier)
}
