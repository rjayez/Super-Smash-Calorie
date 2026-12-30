package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.app.ui.formatSaisie
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Creneau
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
import fr.rjayez.supersmashcalorie.domain.quantiteDansUnite
import fr.rjayez.supersmashcalorie.domain.totalApport
import fr.rjayez.supersmashcalorie.domain.validerQuantite
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

data class EditQuantityUiState(
    val entree: Entree,
    val quantityInput: String,
    val quantityError: ErreurQuantite? = null,
)

data class DayUiState(
    val jour: LocalDate,
    val creneaux: List<CreneauUiState> = emptyList(),
    val consomme: Apport = Apport(kcal = 0.0, proteines = 0.0, glucides = 0.0, lipides = 0.0),
    val objectifKcal: Int? = null,
    val objectifsMacros: ObjectifsMacros? = null,
    val resteKcal: Double? = null,
    val editQuantity: EditQuantityUiState? = null,
    val feedback: ActionFeedback? = null,
)

class DayViewModel(
    private val journalRepository: DepotJournal,
    private val profilRepository: DepotProfil,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(DayUiState(jour = journeeDe(clock())))
    val state: StateFlow<DayUiState> = _state.asStateFlow()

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

    fun onEditClick(entree: Entree) {
        _state.value = _state.value.copy(
            editQuantity = EditQuantityUiState(
                entree = entree,
                quantityInput = formatSaisie(quantiteDansUnite(entree)),
            ),
        )
    }

    fun onEditQuantityChange(saisie: String) {
        val editQuantity = _state.value.editQuantity ?: return
        _state.value = _state.value.copy(
            editQuantity = editQuantity.copy(quantityInput = saisie, quantityError = null),
        )
    }

    fun onEditCancel() {
        _state.value = _state.value.copy(editQuantity = null)
    }

    fun onEditConfirm() {
        val editQuantity = _state.value.editQuantity ?: return
        when (val result = validerQuantite(editQuantity.quantityInput, editQuantity.entree.unite)) {
            is ResultatQuantite.Invalide -> {
                _state.value = _state.value.copy(editQuantity = editQuantity.copy(quantityError = result.erreur))
            }
            is ResultatQuantite.Valide -> {
                val modifiee = editQuantity.entree.copy(quantiteG = result.grammes)
                _state.value = _state.value.copy(
                    editQuantity = null,
                    feedback = ActionFeedback.ENTREE_MODIFIEE,
                )
                viewModelScope.launch(dispatcher) {
                    journalRepository.modifierEntree(modifiee)
                    reload()
                }
            }
        }
    }

    fun onDeleteClick(entree: Entree) {
        viewModelScope.launch(dispatcher) {
            journalRepository.supprimerEntree(entree.id)
            _state.value = _state.value.copy(feedback = ActionFeedback.ENTREE_SUPPRIMEE)
            reload()
        }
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
        val kcalConsomme = consomme.kcal
        val objectifKcal = profil?.let { objectifCalorique(it) }
        _state.value = _state.value.copy(
            creneaux = buildCreneaux(journee),
            consomme = consomme,
            objectifKcal = objectifKcal,
            objectifsMacros = profil?.let { objectifsMacros(it) },
            resteKcal = if (objectifKcal != null && kcalConsomme != null) {
                objectifKcal - kcalConsomme
            } else {
                null
            },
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

}
