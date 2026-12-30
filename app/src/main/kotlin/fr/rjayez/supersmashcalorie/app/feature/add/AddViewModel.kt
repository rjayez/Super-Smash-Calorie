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
import fr.rjayez.supersmashcalorie.domain.ResultatCodeBarres
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.creerEntree
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.portionParDefaut
import fr.rjayez.supersmashcalorie.domain.validerCodeBarres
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

sealed interface ScanUiState {
    data object Scanning : ScanUiState
    data object Failed : ScanUiState
    data class NotFound(val code: String) : ScanUiState
    data class ManualEntry(
        val codeInput: String = "",
        val codeInvalide: Boolean = false,
    ) : ScanUiState
}

data class AddUiState(
    val query: String = "",
    val results: List<Aliment> = emptyList(),
    val selectedAliment: Aliment? = null,
    val selectedCreneau: Creneau? = null,
    val selectedUnite: Unite = Unite.G,
    val portionParDefaut: PortionParDefaut? = null,
    val quantityInput: String = "",
    val quantityError: ErreurQuantite? = null,
    val scan: ScanUiState? = null,
)

class AddViewModel(
    private val alimentRepository: DepotAliments,
    private val journalRepository: DepotJournal,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
    // shortcut: ce scanner par défaut ne lit rien ; Koin fournit l'adaptateur caméra en production.
    private val scanner: ScannerCodeBarres = ScannerCodeBarres { null },
) : ViewModel() {
    private val _state = MutableStateFlow(AddUiState())
    val state: StateFlow<AddUiState> = _state.asStateFlow()
    private var searchJob: Job? = null
    private var scanJob: Job? = null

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
        _state.value = etatSelection(aliment)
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

    fun onScanClick() {
        demarrerScan()
    }

    fun onScanRetry() {
        val scan = _state.value.scan
        if (scan is ScanUiState.NotFound || scan == ScanUiState.Failed) demarrerScan()
    }

    fun onScanCancel() {
        scanJob?.cancel()
        scanJob = null
        _state.value = _state.value.copy(scan = null)
    }

    fun onManualCodeClick() {
        val scan = _state.value.scan
        if (scan is ScanUiState.ManualEntry) return
        if (scan == ScanUiState.Scanning) {
            scanJob?.cancel()
            scanJob = null
        }
        _state.value = _state.value.copy(scan = ScanUiState.ManualEntry())
    }

    fun onManualCodeChange(saisie: String) {
        val scan = _state.value.scan as? ScanUiState.ManualEntry ?: return
        _state.value = _state.value.copy(scan = scan.copy(codeInput = saisie, codeInvalide = false))
    }

    fun onManualCodeConfirm() {
        val scan = _state.value.scan as? ScanUiState.ManualEntry ?: return
        when (val resultat = validerCodeBarres(scan.codeInput)) {
            ResultatCodeBarres.Invalide -> {
                _state.value = _state.value.copy(scan = scan.copy(codeInvalide = true))
            }
            is ResultatCodeBarres.Valide -> traiterCode(resultat.code)
        }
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

    private fun demarrerScan() {
        scanJob?.cancel()
        _state.value = _state.value.copy(scan = ScanUiState.Scanning)
        scanJob = viewModelScope.launch(dispatcher) {
            val code = scanner.scanner()
            ensureActive()
            if (code == null) {
                _state.value = _state.value.copy(scan = ScanUiState.Failed)
            } else {
                traiterCode(code)
            }
        }
    }

    private fun traiterCode(code: String) {
        val aliment = alimentRepository.trouverParCodeBarres(code)
        if (aliment == null) {
            _state.value = _state.value.copy(scan = ScanUiState.NotFound(code))
        } else {
            _state.value = etatSelection(aliment)
        }
    }

    private fun etatSelection(aliment: Aliment): AddUiState {
        val unite = if (aliment.liquide) Unite.CL else Unite.G
        val portion = portionParDefaut(aliment)
        return _state.value.copy(
            selectedAliment = aliment,
            selectedCreneau = null,
            selectedUnite = unite,
            portionParDefaut = portion,
            quantityInput = quantiteDePortion(portion, unite),
            quantityError = null,
            scan = null,
        )
    }

    private fun quantiteDePortion(portion: PortionParDefaut?, unite: Unite): String =
        portion?.let {
            val dansUnite = if (unite == Unite.CL) it.grammes / GRAMMES_PAR_CENTILITRE else it.grammes
            formatValeur(dansUnite)
        }.orEmpty()
}
