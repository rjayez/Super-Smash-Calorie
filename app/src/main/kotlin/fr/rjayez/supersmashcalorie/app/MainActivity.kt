package fr.rjayez.supersmashcalorie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationScreen
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationState
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationViewModel
import fr.rjayez.supersmashcalorie.app.ui.SmashApp
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val preparationViewModel: PreparationViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state by preparationViewModel.state.collectAsState()
                if (state == PreparationState.Ready) {
                    SmashApp()
                } else {
                    PreparationScreen(state = state)
                }
            }
        }
    }
}
