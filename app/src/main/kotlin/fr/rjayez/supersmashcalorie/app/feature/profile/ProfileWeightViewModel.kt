package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.data.preferences.AdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.data.preferences.InMemoryAdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.app.ui.formatSaisie
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.ECART_INITIAL
import fr.rjayez.supersmashcalorie.domain.ErreurPesee
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.PropositionAjustement
import fr.rjayez.supersmashcalorie.domain.ResultatPesee
import fr.rjayez.supersmashcalorie.domain.ResultatProfil
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.accepterProposition
import fr.rjayez.supersmashcalorie.domain.objectifCalorique
import fr.rjayez.supersmashcalorie.domain.propositionAjustement
import fr.rjayez.supersmashcalorie.domain.tendancePoids
import fr.rjayez.supersmashcalorie.domain.validerSaisiePesee
import fr.rjayez.supersmashcalorie.domain.validerSaisieProfil
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val sexe: Sexe? = null,
    val ageInput: String = "",
    val tailleInput: String = "",
    val poidsInput: String = "",
    val activite: NiveauActivite = NiveauActivite.SEDENTAIRE,
    val ecartInput: String = formatSaisie(ECART_INITIAL),
    val sexeError: ErreurProfil? = null,
    val ageError: ErreurProfil? = null,
    val tailleError: ErreurProfil? = null,
    val poidsError: ErreurProfil? = null,
    val ecartError: ErreurProfil? = null,
    val objectifKcal: Int? = null,
    val pesees: List<Pesee> = emptyList(),
    val tendance: Double? = null,
    val proposition: PropositionAjustement? = null,
    val propositionPopupVisible: Boolean = false,
    val datePeseeInput: String = "",
    val poidsPeseeInput: String = "",
    val datePeseeError: ErreurPesee? = null,
    val poidsPeseeError: ErreurPesee? = null,
    val feedback: ActionFeedback? = null,
)

class ProfileWeightViewModel(
    private val profilRepository: DepotProfil,
    private val poidsRepository: DepotPoids,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val adjustmentStore: AdjustmentProposalStore = InMemoryAdjustmentProposalStore(),
    private val clock: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState(datePeseeInput = clock().toString()))
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun onSexeChange(sexe: Sexe) {
        _state.value = _state.value.copy(sexe = sexe, sexeError = null)
    }

    fun onAgeChange(saisie: String) {
        _state.value = _state.value.copy(ageInput = saisie, ageError = null)
    }

    fun onTailleChange(saisie: String) {
        _state.value = _state.value.copy(tailleInput = saisie, tailleError = null)
    }

    fun onPoidsChange(saisie: String) {
        _state.value = _state.value.copy(poidsInput = saisie, poidsError = null)
    }

    fun onEcartChange(saisie: String) {
        _state.value = _state.value.copy(ecartInput = saisie, ecartError = null)
    }

    fun onActiviteChange(activite: NiveauActivite) {
        _state.value = _state.value.copy(activite = activite)
    }

    fun onDatePeseeChange(saisie: String) {
        _state.value = _state.value.copy(datePeseeInput = saisie, datePeseeError = null)
    }

    fun onPoidsPeseeChange(saisie: String) {
        _state.value = _state.value.copy(poidsPeseeInput = saisie, poidsPeseeError = null)
    }

    fun onAjouterPesee() {
        val current = _state.value
        when (val resultat = validerSaisiePesee(current.datePeseeInput, current.poidsPeseeInput)) {
            is ResultatPesee.Invalide -> {
                _state.value = current.copy(
                    datePeseeError = resultat.erreur.takeIf { it == ErreurPesee.DATE_INVALIDE },
                    poidsPeseeError = resultat.erreur.takeIf { it == ErreurPesee.POIDS_INVALIDE },
                )
            }
            is ResultatPesee.Valide -> {
                _state.value = current.copy(datePeseeError = null, poidsPeseeError = null)
                viewModelScope.launch(dispatcher) {
                    poidsRepository.enregistrerPesee(resultat.pesee)
                    ensureActive()
                    val pesees = poidsRepository.pesees()
                    val profil = profilRepository.profil()
                    ensureActive()
                    adjustmentStore.clearDecision()
                    ensureActive()
                    val date = clock()
                    _state.value = _state.value.copy(
                        pesees = pesees,
                        tendance = tendancePoids(pesees, date),
                        proposition = profil?.let { propositionAjustement(it, pesees, date) },
                        propositionPopupVisible = false,
                        poidsPeseeInput = "",
                        feedback = ActionFeedback.PESEE_AJOUTEE,
                    )
                }
            }
        }
    }

    /** Efface le retour affiché une fois qu'il a été montré à l'utilisateur. */
    fun onFeedbackShown() {
        _state.value = _state.value.copy(feedback = null)
    }

    /** Accepte la proposition : enregistre le Profil avec le nouvel Écart et recalcule l'objectif. */
    fun onAccepterProposition() {
        val proposition = _state.value.proposition ?: return
        viewModelScope.launch(dispatcher) {
            val profil = profilRepository.profil() ?: return@launch
            val accepte = accepterProposition(profil, proposition)
            profilRepository.enregistrerProfil(accepte)
            adjustmentStore.markDecided()
            ensureActive()
            _state.value = _state.value.copy(
                proposition = null,
                propositionPopupVisible = false,
                ecartInput = formatSaisie(accepte.ecart),
                objectifKcal = objectifCalorique(accepte),
            )
        }
    }

    /** Refuse la proposition : rien ne change dans le Profil ni dans l'objectif. */
    fun onRefuserProposition() {
        if (_state.value.proposition == null) return
        _state.value = _state.value.copy(proposition = null, propositionPopupVisible = false)
        viewModelScope.launch(dispatcher) {
            adjustmentStore.markDecided()
        }
    }

    /** Reporte la popup : la proposition reste en attente pour la carte et la pastille du Profil. */
    fun onPlusTardProposition() {
        if (_state.value.proposition == null) return
        _state.value = _state.value.copy(propositionPopupVisible = false)
    }

    fun onSave() {
        val current = _state.value
        val resultat = validerSaisieProfil(
            sexe = current.sexe,
            ageSaisie = current.ageInput,
            tailleSaisie = current.tailleInput,
            poidsSaisie = current.poidsInput,
            activite = current.activite,
            ecartSaisie = current.ecartInput,
        )
        when (resultat) {
            is ResultatProfil.Invalide -> {
                _state.value = current.copy(
                    sexeError = resultat.erreur.takeIf { it == ErreurProfil.SEXE_MANQUANT },
                    ageError = resultat.erreur.takeIf { it == ErreurProfil.AGE_INVALIDE },
                    tailleError = resultat.erreur.takeIf { it == ErreurProfil.TAILLE_INVALIDE },
                    poidsError = resultat.erreur.takeIf { it == ErreurProfil.POIDS_INVALIDE },
                    ecartError = resultat.erreur.takeIf { it == ErreurProfil.ECART_INVALIDE },
                )
            }
            is ResultatProfil.Valide -> {
                _state.value = current.copy(
                    sexeError = null,
                    ageError = null,
                    tailleError = null,
                    poidsError = null,
                    ecartError = null,
                    objectifKcal = objectifCalorique(resultat.profil),
                    feedback = ActionFeedback.PROFIL_ENREGISTRE,
                )
                // shortcut: l'écran Jour relit le profil à l'ouverture de l'onglet ; un changement
                // d'onglet immédiat avant la fin de l'écriture Room peut afficher l'ancien objectif.
                viewModelScope.launch(dispatcher) {
                    profilRepository.enregistrerProfil(resultat.profil)
                    ensureActive()
                    _state.value = _state.value.copy(objectifKcal = objectifCalorique(resultat.profil))
                }
            }
        }
    }

    private fun reload() {
        viewModelScope.launch(dispatcher) {
            val profil = profilRepository.profil()
            val pesees = poidsRepository.pesees()
            ensureActive()
            val date = clock()
            val decide = adjustmentStore.isDecided()
            ensureActive()
            val proposition = if (decide) null else profil?.let { propositionAjustement(it, pesees, date) }
            val courant = _state.value
            _state.value = if (profil != null) {
                courant.copy(
                    sexe = profil.sexe,
                    ageInput = profil.age.toString(),
                    tailleInput = formatSaisie(profil.tailleCm),
                    poidsInput = formatSaisie(profil.poidsKg),
                    activite = profil.activite,
                    ecartInput = formatSaisie(profil.ecart),
                    sexeError = null,
                    ageError = null,
                    tailleError = null,
                    poidsError = null,
                    ecartError = null,
                    objectifKcal = objectifCalorique(profil),
                    pesees = pesees,
                    tendance = tendancePoids(pesees, date),
                    proposition = proposition,
                    propositionPopupVisible = proposition != null,
                )
            } else {
                courant.copy(
                    objectifKcal = null,
                    pesees = pesees,
                    tendance = tendancePoids(pesees, date),
                    proposition = null,
                    propositionPopupVisible = false,
                )
            }
        }
    }
}
