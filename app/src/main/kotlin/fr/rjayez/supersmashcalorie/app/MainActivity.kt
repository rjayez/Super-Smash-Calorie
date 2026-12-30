package fr.rjayez.supersmashcalorie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import fr.rjayez.supersmashcalorie.app.data.scan.ApercuScannerCodeBarres
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationScreen
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationState
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.app.ui.SmashApp
import fr.rjayez.supersmashcalorie.app.ui.theme.SectionAccent
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val preparationViewModel: PreparationViewModel by viewModel()
    private val addViewModel: AddViewModel by viewModel()
    private val dayViewModel: DayViewModel by viewModel()
    private val savedMealsViewModel: SavedMealsViewModel by viewModel()
    private val recipesViewModel: RecipesViewModel by viewModel()
    private val profileWeightViewModel: ProfileWeightViewModel by viewModel()
    private val scanner: ScannerCodeBarres by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by preparationViewModel.state.collectAsState()
            SmashTheme(
                accent = if (state == PreparationState.Ready) SectionAccent.CYAN else SectionAccent.VIOLET,
            ) {
                if (state == PreparationState.Ready) {
                    val scanPreview: (@Composable () -> Unit)? =
                        (scanner as? ApercuScannerCodeBarres)?.let { apercu ->
                            { apercu.Apercu() }
                        }
                    SmashApp(
                        addViewModel = addViewModel,
                        dayViewModel = dayViewModel,
                        savedMealsViewModel = savedMealsViewModel,
                        recipesViewModel = recipesViewModel,
                        profileWeightViewModel = profileWeightViewModel,
                        scanPreview = scanPreview,
                    )
                } else {
                    PreparationScreen(state = state, onRetry = preparationViewModel::retry)
                }
            }
        }
    }
}
