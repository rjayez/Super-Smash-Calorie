package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.ECART_INITIAL
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.ResultatProfil
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.objectifCalorique
import fr.rjayez.supersmashcalorie.domain.validerSaisieProfil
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
    val ecartInput: String = formatInput(ECART_INITIAL),
    val sexeError: ErreurProfil? = null,
    val ageError: ErreurProfil? = null,
    val tailleError: ErreurProfil? = null,
    val poidsError: ErreurProfil? = null,
    val ecartError: ErreurProfil? = null,
    val objectifKcal: Int? = null,
)

class ProfileWeightViewModel(
    private val profilRepository: DepotProfil,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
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
            ensureActive()
            if (profil != null) {
                _state.value = ProfileUiState(
                    sexe = profil.sexe,
                    ageInput = profil.age.toString(),
                    tailleInput = formatInput(profil.tailleCm),
                    poidsInput = formatInput(profil.poidsKg),
                    activite = profil.activite,
                    ecartInput = formatInput(profil.ecart),
                    objectifKcal = objectifCalorique(profil),
                )
            }
        }
    }
}

private fun formatInput(valeur: Double): String =
    if (valeur % 1.0 == 0.0) valeur.toLong().toString() else valeur.toString()
