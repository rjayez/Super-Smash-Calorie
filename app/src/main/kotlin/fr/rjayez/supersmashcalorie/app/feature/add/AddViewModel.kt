package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.GRAMMES_PAR_CENTILITRE
import fr.rjayez.supersmashcalorie.domain.PortionParDefaut
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.creerEntree
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.portionParDefaut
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
    val portionParDefaut: PortionParDefaut? = null,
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
        val unite = if (aliment.liquide) Unite.CL else Unite.G
        val portion = portionParDefaut(aliment)
        _state.value = _state.value.copy(
            selectedAliment = aliment,
            selectedCreneau = null,
            selectedUnite = unite,
            portionParDefaut = portion,
            quantityInput = quantiteDePortion(portion, unite),
            quantityError = null,
        )
    }

    fun onCreneauChange(creneau: Creneau) {
        _state.value = _state.value.copy(selectedCreneau = creneau)
    }

    fun onUniteChange(unite: Unite) {
        val current = _state.value
        val aliment = current.selectedAliment ?: return
        if (unite == Unite.CL && !aliment.liquide) return
        // Reconvertit la portion proposée si elle n'a pas été corrigée par l'utilisateur.
        val quantite = if (current.quantityInput == quantiteDePortion(current.portionParDefaut, current.selectedUnite)) {
            quantiteDePortion(current.portionParDefaut, unite)
        } else {
            current.quantityInput
        }
        _state.value = current.copy(selectedUnite = unite, quantityInput = quantite, quantityError = null)
    }

    fun onQuantityChange(saisie: String) {
        _state.value = _state.value.copy(quantityInput = saisie, quantityError = null)
    }

    fun onCancelAdd() {
        _state.value = _state.value.copy(
            selectedAliment = null,
            selectedCreneau = null,
            selectedUnite = Unite.G,
            portionParDefaut = null,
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
                    portionParDefaut = null,
                    quantityInput = "",
                    quantityError = null,
                )
                viewModelScope.launch(dispatcher) {
                    journalRepository.enregistrerEntree(entree)
                }
            }
        }
    }

    private fun quantiteDePortion(portion: PortionParDefaut?, unite: Unite): String =
        portion?.let {
            val dansUnite = if (unite == Unite.CL) it.grammes / GRAMMES_PAR_CENTILITRE else it.grammes
            formatValeur(dansUnite)
        }.orEmpty()
}
