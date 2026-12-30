package fr.rjayez.supersmashcalorie.app.feature.preparation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.data.aliments.DatabasePreparation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PreparationState {
    data object InProgress : PreparationState
    data object Ready : PreparationState
    data object Failed : PreparationState
}

class PreparationViewModel(
    private val databasePreparation: DatabasePreparation,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _state = MutableStateFlow<PreparationState>(PreparationState.InProgress)
    val state: StateFlow<PreparationState> = _state.asStateFlow()

    init {
        if (databasePreparation.isPrepared()) {
            _state.value = PreparationState.Ready
        } else {
            prepare()
        }
    }

    /** Relance la préparation après un échec, sans fermer l'application. */
    fun retry() {
        if (_state.value == PreparationState.Failed) {
            prepare()
        }
    }

    private fun prepare() {
        _state.value = PreparationState.InProgress
        viewModelScope.launch(dispatcher) {
            try {
                databasePreparation.prepare()
                _state.value = PreparationState.Ready
            } catch (e: Exception) {
                _state.value = PreparationState.Failed
            }
        }
    }
}
