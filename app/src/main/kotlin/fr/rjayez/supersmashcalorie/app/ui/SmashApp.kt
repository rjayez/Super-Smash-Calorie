package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.feature.add.AddScreen
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayScreen
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightScreen
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesScreen
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsScreen

enum class AppDestination(@StringRes val labelRes: Int) {
    DAY(R.string.screen_day),
    ADD(R.string.screen_add),
    SAVED_MEALS(R.string.screen_saved_meals),
    RECIPES(R.string.screen_recipes),
    PROFILE_WEIGHT(R.string.screen_profile_weight),
}

@Composable
fun SmashApp(addViewModel: AddViewModel) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.DAY) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destination = item },
                        icon = { Text(stringResource(item.labelRes).take(1)) },
                        label = { Text(stringResource(item.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (destination) {
                AppDestination.DAY -> DayScreen()
                AppDestination.ADD -> {
                    val state by addViewModel.state.collectAsState()
                    AddScreen(state = state, onQueryChange = addViewModel::onQueryChange)
                }
                AppDestination.SAVED_MEALS -> SavedMealsScreen()
                AppDestination.RECIPES -> RecipesScreen()
                AppDestination.PROFILE_WEIGHT -> ProfileWeightScreen()
            }
        }
    }
}
