package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.ui.AddFeedback
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.CodeInconnu
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotCodesInconnus
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.ErreurPortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.GRAMMES_PAR_CENTILITRE
import fr.rjayez.supersmashcalorie.domain.PortionParDefaut
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.ResultatCodeBarres
import fr.rjayez.supersmashcalorie.domain.ResultatPortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.alimentsRecentsEtFrequents
import fr.rjayez.supersmashcalorie.domain.creerEntree
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.portionParDefaut
import fr.rjayez.supersmashcalorie.domain.validerCodeBarres
import fr.rjayez.supersmashcalorie.domain.validerPortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.validerQuantite
import fr.rjayez.supersmashcalorie.domain.valeursPourQuantite
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AddOnglet {
    ALIMENTS,
    REPAS,
    RECETTES,
}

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
    val onglet: AddOnglet = AddOnglet.ALIMENTS,
    val query: String = "",
    val results: List<Aliment> = emptyList(),
    val searchInProgress: Boolean = false,
    val recents: List<Aliment> = emptyList(),
    val frequents: List<Aliment> = emptyList(),
    val selectedAliment: Aliment? = null,
    val selectedCreneau: Creneau? = null,
    val selectedUnite: Unite = Unite.G,
    val portionParDefaut: PortionParDefaut? = null,
    val portionPersonnelle: PortionPersonnelle? = null,
    val portionNomInput: String = "",
    val portionNomError: ErreurPortionPersonnelle? = null,
    val portionSaved: Boolean = false,
    val quantityInput: String = "",
    val quantityError: ErreurQuantite? = null,
    val apercu: Apport? = null,
    val scan: ScanUiState? = null,
    val feedback: AddFeedback? = null,
)

class AddViewModel(
    private val alimentRepository: DepotAliments,
    private val journalRepository: DepotJournal,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
    // shortcut: ce scanner par défaut ne lit rien ; Koin fournit l'adaptateur caméra en production.
    private val scanner: ScannerCodeBarres = ScannerCodeBarres { null },
    // shortcut: dépôt inerte par défaut ; Koin fournit l'adaptateur Room en production.
    private val codesInconnus: DepotCodesInconnus = depotCodesInconnusInerte,
) : ViewModel() {
    private val _state = MutableStateFlow(AddUiState())
    val state: StateFlow<AddUiState> = _state.asStateFlow()
    private var searchJob: Job? = null
    private var scanJob: Job? = null
    private var selectionJob: Job? = null
    private var historyJob: Job? = null
    private var creneauSession: Creneau? = null
    private var feedbackId = 0L

    /** Prépare l'ouverture de l'écran d'ajout avec le créneau présélectionné de la session. */
    fun onOpen(creneau: Creneau? = null) {
        creneauSession = creneau ?: creneauSelonHeure(clock().toLocalTime())
        _state.value = _state.value.copy(
            onglet = AddOnglet.ALIMENTS,
            selectedCreneau = null,
            feedback = null,
        )
        rafraichirHistorique()
    }

    /** Ouvre l'ajout depuis le scan : garde le créneau de la session, sinon celui de l'heure. */
    fun onOpenForScan() {
        if (creneauSession == null) {
            creneauSession = creneauSelonHeure(clock().toLocalTime())
        }
        _state.value = _state.value.copy(
            onglet = AddOnglet.ALIMENTS,
            selectedCreneau = null,
            feedback = null,
        )
        rafraichirHistorique()
    }

    /** Change d'onglet et efface la recherche en cours. */
    fun onOngletChange(onglet: AddOnglet) {
        if (onglet == _state.value.onglet) return
        searchJob?.cancel()
        _state.value = _state.value.copy(
            onglet = onglet,
            query = "",
            searchInProgress = false,
            results = emptyList(),
        )
    }

    /** Créneau de la session : le dernier choisi, sinon celui de l'heure. */
    fun creneauCourant(): Creneau = creneauSession ?: creneauSelonHeure(clock().toLocalTime())

    fun onQueryChange(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.value = _state.value.copy(query = query, results = emptyList(), searchInProgress = false)
            return
        }
        _state.value = _state.value.copy(query = query, searchInProgress = true)
        searchJob = viewModelScope.launch(dispatcher) {
            val results = alimentRepository.rechercher(query)
            ensureActive()
            _state.value = _state.value.copy(results = results, searchInProgress = false)
        }
    }

    fun onAlimentClick(aliment: Aliment) {
        selectionJob?.cancel()
        selectionJob = viewModelScope.launch(dispatcher) {
            val portionPersonnelle = alimentRepository.portionPersonnelle(aliment.id)
            currentCoroutineContext().ensureActive()
            _state.value = etatSelection(aliment, portionPersonnelle)
        }
    }

    fun onCreneauChange(creneau: Creneau) {
        creneauSession = creneau
        _state.value = _state.value.copy(selectedCreneau = creneau)
    }

    fun onUniteChange(unite: Unite) {
        val current = _state.value
        val aliment = current.selectedAliment ?: return
        if (unite == Unite.CL && !aliment.liquide) return
        // Reconvertit la portion proposée si elle n'a pas été corrigée par l'utilisateur.
        val portion = portionProposee(current)
        val quantite = if (current.quantityInput == quantiteDePortion(portion, current.selectedUnite)) {
            quantiteDePortion(portion, unite)
        } else {
            current.quantityInput
        }
        _state.value = current.copy(
            selectedUnite = unite,
            quantityInput = quantite,
            quantityError = null,
            apercu = apercuPour(aliment, quantite, unite),
        )
    }

    fun onQuantityChange(saisie: String) {
        val current = _state.value
        _state.value = current.copy(
            quantityInput = saisie,
            quantityError = null,
            portionSaved = false,
            apercu = current.selectedAliment?.let { apercuPour(it, saisie, current.selectedUnite) },
        )
    }

    fun onPortionNomChange(saisie: String) {
        _state.value = _state.value.copy(
            portionNomInput = saisie,
            portionNomError = null,
            portionSaved = false,
        )
    }

    fun onSavePortionPersonnelle() {
        val current = _state.value
        val aliment = current.selectedAliment ?: return
        when (val result = validerQuantite(current.quantityInput, current.selectedUnite)) {
            is ResultatQuantite.Invalide -> {
                _state.value = current.copy(
                    quantityError = result.erreur,
                    portionNomError = null,
                    portionSaved = false,
                )
            }
            is ResultatQuantite.Valide -> {
                when (
                    val validation = validerPortionPersonnelle(
                        alimentId = aliment.id,
                        nom = current.portionNomInput,
                        grammes = result.grammes,
                    )
                ) {
                    is ResultatPortionPersonnelle.Invalide -> {
                        _state.value = current.copy(
                            quantityError = null,
                            portionNomError = validation.erreur,
                            portionSaved = false,
                        )
                    }
                    is ResultatPortionPersonnelle.Valide -> {
                        val portion = validation.portion
                        _state.value = current.copy(
                            portionPersonnelle = portion,
                            portionNomInput = "",
                            portionNomError = null,
                            portionSaved = true,
                            quantityError = null,
                        )
                        viewModelScope.launch(dispatcher) {
                            alimentRepository.enregistrerPortionPersonnelle(portion)
                        }
                    }
                }
            }
        }
    }

    fun onCancelAdd() {
        selectionJob?.cancel()
        selectionJob = null
        _state.value = _state.value.sansSelection()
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
        selectionJob?.cancel()
        selectionJob = null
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
            is ResultatCodeBarres.Valide -> {
                selectionJob?.cancel()
                selectionJob = viewModelScope.launch(dispatcher) { traiterCode(resultat.code) }
            }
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
                creneauSession = creneau
                searchJob?.cancel()
                historyJob?.cancel()
                _state.value = current.sansSelection().copy(
                    query = "",
                    results = emptyList(),
                    searchInProgress = false,
                    feedback = AddFeedback(creneau, ++feedbackId),
                )
                // La sauvegarde n'est jamais annulée par un rafraîchissement de l'historique.
                viewModelScope.launch(dispatcher) {
                    journalRepository.enregistrerEntree(entree)
                    chargerHistorique()
                }
            }
        }
    }

    /** Efface le retour affiché une fois qu'il a été montré à l'utilisateur. */
    fun onFeedbackShown() {
        _state.value = _state.value.copy(feedback = null)
    }

    private fun rafraichirHistorique() {
        historyJob?.cancel()
        historyJob = viewModelScope.launch(dispatcher) { chargerHistorique() }
    }

    private suspend fun chargerHistorique() {
        val entrees = journalRepository.toutesLesEntrees()
        // Les entrées de recette ne sont pas des aliments : elles sont retirées avant les quotas.
        val alimentsParId = entrees.map { it.alimentId }.distinct()
            .associateWith { alimentRepository.trouverParId(it) }
        val historique = alimentsRecentsEtFrequents(
            entrees = entrees.filter { alimentsParId[it.alimentId] != null },
            date = journeeDe(clock()),
        )
        val recents = historique.recents.mapNotNull { alimentsParId[it] }
        val frequents = historique.frequents.mapNotNull { alimentsParId[it] }
        currentCoroutineContext().ensureActive()
        _state.value = _state.value.copy(recents = recents, frequents = frequents)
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

    private suspend fun traiterCode(code: String) {
        val aliment = alimentRepository.trouverParCodeBarres(code)
        if (aliment == null) {
            codesInconnus.enregistrer(code, clock())
            _state.value = _state.value.copy(scan = ScanUiState.NotFound(code))
        } else {
            val portionPersonnelle = alimentRepository.portionPersonnelle(aliment.id)
            currentCoroutineContext().ensureActive()
            _state.value = etatSelection(aliment, portionPersonnelle)
        }
    }

    private fun etatSelection(
        aliment: Aliment,
        portionPersonnelle: PortionPersonnelle?,
    ): AddUiState {
        val unite = if (aliment.liquide) Unite.CL else Unite.G
        val portion = portionParDefaut(aliment)
        val portionProposee = portionPersonnelle?.enPortionParDefaut() ?: portion
        val quantite = quantiteDePortion(portionProposee, unite)
        return _state.value.copy(
            selectedAliment = aliment,
            selectedCreneau = creneauSession,
            selectedUnite = unite,
            portionParDefaut = portion,
            portionPersonnelle = portionPersonnelle,
            portionNomInput = "",
            portionNomError = null,
            portionSaved = false,
            quantityInput = quantite,
            quantityError = null,
            apercu = apercuPour(aliment, quantite, unite),
            scan = null,
        )
    }

    private fun apercuPour(aliment: Aliment, saisie: String, unite: Unite): Apport? =
        (validerQuantite(saisie, unite) as? ResultatQuantite.Valide)?.let { resultat ->
            valeursPourQuantite(
                valeursPour100g = Apport(
                    kcal = aliment.kcal,
                    proteines = aliment.proteines,
                    glucides = aliment.glucides,
                    lipides = aliment.lipides,
                ),
                grammes = resultat.grammes,
            )
        }

    private fun AddUiState.sansSelection(): AddUiState = copy(
        selectedAliment = null,
        selectedCreneau = null,
        selectedUnite = Unite.G,
        portionParDefaut = null,
        portionPersonnelle = null,
        portionNomInput = "",
        portionNomError = null,
        portionSaved = false,
        quantityInput = "",
        quantityError = null,
        apercu = null,
    )

    private fun portionProposee(current: AddUiState): PortionParDefaut? =
        current.portionPersonnelle?.enPortionParDefaut() ?: current.portionParDefaut

    private fun PortionPersonnelle.enPortionParDefaut(): PortionParDefaut =
        PortionParDefaut(nom = nom, grammes = grammes)

    private fun quantiteDePortion(portion: PortionParDefaut?, unite: Unite): String =
        portion?.let {
            val dansUnite = if (unite == Unite.CL) it.grammes / GRAMMES_PAR_CENTILITRE else it.grammes
            formatValeur(dansUnite)
        }.orEmpty()

    private fun creneauSelonHeure(heure: LocalTime): Creneau = when {
        heure >= LocalTime.of(5, 0) && heure < LocalTime.of(11, 0) -> Creneau.PETIT_DEJEUNER
        heure >= LocalTime.of(11, 0) && heure < LocalTime.of(15, 0) -> Creneau.DEJEUNER
        heure >= LocalTime.of(15, 0) && heure < LocalTime.of(18, 30) -> Creneau.COLLATION
        else -> Creneau.DINER
    }
}

private val depotCodesInconnusInerte = object : DepotCodesInconnus {
    override fun enregistrer(code: String, rencontre: LocalDateTime) = Unit
    override fun codes(): List<CodeInconnu> = emptyList()
}
