package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.creerEntree
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.validerQuantite
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddUiState(
    val query: String = "",
    val results: List<Aliment> = emptyList(),
    val selectedAliment: Aliment? = null,
    val selectedCreneau: Creneau? = null,
    val selectedUnite: Unite = Unite.G,
    val quantityInput: String = "",
    val quantityError: ErreurQuantite? = null,
)

class AddViewModel(
    private val alimentRepository: DepotAliments,
    private val journalRepository: DepotJournal,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(AddUiState())
    val state: StateFlow<AddUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.value = _state.value.copy(query = query)
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.value = _state.value.copy(results = emptyList())
            return
        }
        searchJob = viewModelScope.launch(dispatcher) {
            val results = alimentRepository.rechercher(query)
            ensureActive()
            _state.value = _state.value.copy(results = results)
        }
    }

    fun onAlimentClick(aliment: Aliment) {
        _state.value = _state.value.copy(
            selectedAliment = aliment,
            selectedCreneau = null,
            selectedUnite = if (aliment.liquide) Unite.CL else Unite.G,
            quantityInput = "",
            quantityError = null,
        )
    }

    fun onCreneauChange(creneau: Creneau) {
        _state.value = _state.value.copy(selectedCreneau = creneau)
    }

    fun onUniteChange(unite: Unite) {
        val aliment = _state.value.selectedAliment ?: return
        if (unite == Unite.CL && !aliment.liquide) return
        _state.value = _state.value.copy(selectedUnite = unite, quantityError = null)
    }

    fun onQuantityChange(saisie: String) {
        _state.value = _state.value.copy(quantityInput = saisie, quantityError = null)
    }

    fun onCancelAdd() {
        _state.value = _state.value.copy(
            selectedAliment = null,
            selectedCreneau = null,
            selectedUnite = Unite.G,
            quantityInput = "",
            quantityError = null,
        )
    }

    fun onConfirmAdd() {
        val current = _state.value
        val aliment = current.selectedAliment ?: return
        val creneau = current.selectedCreneau ?: return
        when (val result = validerQuantite(current.quantityInput, current.selectedUnite)) {
            is ResultatQuantite.Invalide -> {
                _state.value = current.copy(quantityError = result.erreur)
            }
            is ResultatQuantite.Valide -> {
                val entree = creerEntree(
                    jour = journeeDe(clock()),
                    creneau = creneau,
                    aliment = aliment,
                    grammes = result.grammes,
                    unite = current.selectedUnite,
                )
                _state.value = current.copy(
                    selectedAliment = null,
                    selectedCreneau = null,
                    selectedUnite = Unite.G,
                    quantityInput = "",
                    quantityError = null,
                )
                viewModelScope.launch(dispatcher) {
                    journalRepository.enregistrerEntree(entree)
                }
            }
        }
    }
}
