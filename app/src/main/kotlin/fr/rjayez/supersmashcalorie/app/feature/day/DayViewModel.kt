package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.app.ui.formatSaisie
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.Journee
import fr.rjayez.supersmashcalorie.domain.ObjectifsMacros
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.apport
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.objectifCalorique
import fr.rjayez.supersmashcalorie.domain.objectifsMacros
import fr.rjayez.supersmashcalorie.domain.portionParDefaut
import fr.rjayez.supersmashcalorie.domain.quantiteDansUnite
import fr.rjayez.supersmashcalorie.domain.resteCalorique
import fr.rjayez.supersmashcalorie.domain.totalApport
import fr.rjayez.supersmashcalorie.domain.validerQuantite
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EntreeUiState(
    val entree: Entree,
    val apport: Apport,
)

data class CreneauUiState(
    val creneau: Creneau,
    val entrees: List<EntreeUiState>,
    val total: Apport,
)

/** Raccourci de portion proposé pour un aliment : portion par défaut ou portion personnelle. */
data class PortionRaccourciUiState(
    val nom: String,
    val grammes: Double,
    val personnelle: Boolean,
)

/** Fiche de modification d'une Entrée : quantité dans son unité, créneau et aperçu recalculé. */
data class EditEntreeUiState(
    val entree: Entree,
    val quantityInput: String,
    val creneau: Creneau = entree.creneau,
    val quantityError: ErreurQuantite? = null,
    val apercu: Apport? = null,
    val portion: PortionRaccourciUiState? = null,
)

data class DayUiState(
    val jour: LocalDate,
    val creneaux: List<CreneauUiState> = emptyList(),
    val consomme: Apport = Apport(kcal = 0.0, proteines = 0.0, glucides = 0.0, lipides = 0.0),
    val objectifKcal: Int? = null,
    val objectifsMacros: ObjectifsMacros? = null,
    val resteKcal: Double? = null,
    val editEntree: EditEntreeUiState? = null,
    val suppressionEntree: Entree? = null,
    val feedback: ActionFeedback? = null,
)

class DayViewModel(
    private val journalRepository: DepotJournal,
    private val profilRepository: DepotProfil,
    private val alimentRepository: DepotAliments,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(DayUiState(jour = journeeDe(clock())))
    val state: StateFlow<DayUiState> = _state.asStateFlow()
    private var portionJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        val jour = journeeDe(clock())
        _state.value = _state.value.copy(jour = jour)
        viewModelScope.launch(dispatcher) {
            val entrees = journalRepository.entreesDuJour(jour)
            val profil = profilRepository.profil()
            ensureActive()
            appliquer(jour, entrees, profil)
        }
    }

    /** Ouvre la fiche de modification d'une Entrée avec son créneau et son aperçu. */
    fun onEditClick(entree: Entree) {
        portionJob?.cancel()
        portionJob = null
        _state.value = _state.value.copy(
            editEntree = EditEntreeUiState(
                entree = entree,
                quantityInput = formatSaisie(quantiteDansUnite(entree)),
                creneau = entree.creneau,
                apercu = apport(entree),
            ),
            suppressionEntree = null,
        )
        // Pas de raccourci de portion pour une recette : l'instantané ne garde ni poids cuit ni nombre de parts.
        if (entree.alimentId.startsWith("recette:")) return
        portionJob = viewModelScope.launch(dispatcher) {
            val aliment = alimentRepository.trouverParId(entree.alimentId)
            val portion = aliment?.let { trouve ->
                alimentRepository.portionPersonnelle(trouve.id)?.let { personnelle ->
                    PortionRaccourciUiState(personnelle.nom, personnelle.grammes, personnelle = true)
                } ?: portionParDefaut(trouve)?.let { defaut ->
                    PortionRaccourciUiState(defaut.nom, defaut.grammes, personnelle = false)
                }
            }
            ensureActive()
            val edit = _state.value.editEntree
            if (edit != null && edit.entree.id == entree.id) {
                _state.value = _state.value.copy(editEntree = edit.copy(portion = portion))
            }
        }
    }

    fun onEditQuantityChange(saisie: String) {
        val edit = _state.value.editEntree ?: return
        _state.value = _state.value.copy(
            editEntree = edit.copy(
                quantityInput = saisie,
                quantityError = null,
                apercu = apercuPour(edit.entree, saisie),
            ),
        )
    }

    fun onEditCreneauChange(creneau: Creneau) {
        val edit = _state.value.editEntree ?: return
        _state.value = _state.value.copy(editEntree = edit.copy(creneau = creneau))
    }

    fun onEditCancel() {
        portionJob?.cancel()
        portionJob = null
        _state.value = _state.value.copy(editEntree = null, suppressionEntree = null)
    }

    fun onEditConfirm() {
        val edit = _state.value.editEntree ?: return
        when (val result = validerQuantite(edit.quantityInput, edit.entree.unite)) {
            is ResultatQuantite.Invalide -> {
                _state.value = _state.value.copy(
                    editEntree = edit.copy(quantityError = result.erreur, apercu = null),
                )
            }
            is ResultatQuantite.Valide -> {
                portionJob?.cancel()
                portionJob = null
                val modifiee = edit.entree.copy(
                    quantiteG = result.grammes,
                    creneau = edit.creneau,
                )
                _state.value = _state.value.copy(
                    editEntree = null,
                    suppressionEntree = null,
                    feedback = ActionFeedback.ENTREE_MODIFIEE,
                )
                viewModelScope.launch(dispatcher) {
                    journalRepository.modifierEntree(modifiee)
                    reload()
                }
            }
        }
    }

    /** Demande la confirmation de suppression de l'Entrée ouverte dans la fiche de modification. */
    fun onDeleteClick(entree: Entree) {
        if (_state.value.editEntree == null) return
        _state.value = _state.value.copy(suppressionEntree = entree)
    }

    fun onDeleteConfirm() {
        val entree = _state.value.suppressionEntree ?: return
        portionJob?.cancel()
        portionJob = null
        _state.value = _state.value.copy(editEntree = null, suppressionEntree = null)
        viewModelScope.launch(dispatcher) {
            journalRepository.supprimerEntree(entree.id)
            _state.value = _state.value.copy(feedback = ActionFeedback.ENTREE_SUPPRIMEE)
            reload()
        }
    }

    fun onDeleteCancel() {
        _state.value = _state.value.copy(suppressionEntree = null)
    }

    /** Efface le retour affiché une fois qu'il a été montré à l'utilisateur. */
    fun onFeedbackShown() {
        _state.value = _state.value.copy(feedback = null)
    }

    private suspend fun CoroutineScope.reload() {
        val jour = _state.value.jour
        val entrees = journalRepository.entreesDuJour(jour)
        val profil = profilRepository.profil()
        ensureActive()
        appliquer(jour, entrees, profil)
    }

    /** Ignore le résultat d'une requête sur une journée qui n'est plus celle affichée. */
    private fun appliquer(jour: LocalDate, entrees: List<Entree>, profil: Profil?) {
        if (_state.value.jour != jour) return
        val journee = Journee(jour, entrees)
        val consomme = totalApport(entrees)
        val objetifKcal = profil?.let { objectifCalorique(it) }
        _state.value = _state.value.copy(
            creneaux = buildCreneaux(journee),
            consomme = consomme,
            objectifKcal = objetifKcal,
            objectifsMacros = profil?.let { objectifsMacros(it) },
            resteKcal = objetifKcal?.let { resteCalorique(it, consomme.kcal) },
        )
    }

    private fun buildCreneaux(journee: Journee): List<CreneauUiState> =
        Creneau.entries.map { creneau ->
            val entreesCreneau = journee.entreesDuCreneau(creneau)
            CreneauUiState(
                creneau = creneau,
                entrees = entreesCreneau.map { EntreeUiState(it, apport(it)) },
                total = journee.totalDuCreneau(creneau),
            )
        }

    private fun apercuPour(entree: Entree, saisie: String): Apport? =
        when (val resultat = validerQuantite(saisie, entree.unite)) {
            is ResultatQuantite.Valide -> apport(entree.copy(quantiteG = resultat.grammes))
            is ResultatQuantite.Invalide -> null
        }
}
