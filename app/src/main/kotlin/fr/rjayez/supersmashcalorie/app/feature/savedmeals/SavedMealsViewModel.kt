package fr.rjayez.supersmashcalorie.app.feature.savedmeals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.app.ui.formatSaisie
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.ErreurAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.ResultatAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ResultatCombinaison
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.creerEntreesCombinaison
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.validerCombinaison
import fr.rjayez.supersmashcalorie.domain.validerQuantiteG
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Ligne en cours d'édition : aliment et quantité en grammes saisie au clavier. */
data class LigneCombinaisonEditorUiState(
    val alimentId: String,
    val alimentNom: String,
    val quantiteInput: String,
    val quantiteError: ErreurQuantite? = null,
)

data class CombinaisonEditorUiState(
    val id: Long? = null,
    val nom: String = "",
    val lignes: List<LigneCombinaisonEditorUiState> = emptyList(),
    val query: String = "",
    val results: List<Aliment> = emptyList(),
    val selectedAliment: Aliment? = null,
    val quantityInput: String = "",
    val quantityError: ErreurQuantite? = null,
    val validationError: ErreurCombinaison? = null,
)

data class AjoutCombinaisonUiState(
    val combinaison: Combinaison,
    val creneau: Creneau? = null,
    val erreur: ErreurAjoutCombinaison? = null,
    val enCours: Boolean = false,
)

data class SavedMealsUiState(
    val combinaisons: List<Combinaison> = emptyList(),
    val editor: CombinaisonEditorUiState? = null,
    val ajout: AjoutCombinaisonUiState? = null,
    val feedback: ActionFeedback? = null,
)

class SavedMealsViewModel(
    private val journalRepository: DepotJournal,
    private val alimentRepository: DepotAliments,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(SavedMealsUiState())
    val state: StateFlow<SavedMealsUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        reload()
    }

    fun onAddClick() {
        _state.value = _state.value.copy(editor = CombinaisonEditorUiState())
    }

    fun onEditClick(combinaison: Combinaison) {
        _state.value = _state.value.copy(
            editor = CombinaisonEditorUiState(
                id = combinaison.id,
                nom = combinaison.nom,
                lignes = combinaison.lignes.map { ligne ->
                    LigneCombinaisonEditorUiState(
                        alimentId = ligne.alimentId,
                        alimentNom = ligne.alimentNom,
                        quantiteInput = formatSaisie(ligne.quantiteG),
                    )
                },
            ),
        )
    }

    fun onAjouterClick(combinaison: Combinaison, creneau: Creneau? = null) {
        _state.value = _state.value.copy(
            ajout = AjoutCombinaisonUiState(combinaison = combinaison, creneau = creneau),
        )
    }

    fun onAjoutCreneauChange(creneau: Creneau) {
        val ajout = _state.value.ajout ?: return
        if (ajout.enCours) return
        _state.value = _state.value.copy(ajout = ajout.copy(creneau = creneau, erreur = null))
    }

    fun onAjoutConfirm() {
        val ajout = _state.value.ajout ?: return
        val creneau = ajout.creneau ?: return
        if (ajout.enCours) return
        // Marque l'ajout comme en cours avant de lancer la coroutine pour bloquer un double appui.
        val ajoutEnCours = ajout.copy(erreur = null, enCours = true)
        _state.value = _state.value.copy(ajout = ajoutEnCours)
        viewModelScope.launch(dispatcher) {
            val resultat = creerEntreesCombinaison(
                jour = journeeDe(clock()),
                creneau = creneau,
                combinaison = ajoutEnCours.combinaison,
                trouverAliment = alimentRepository::trouverParId,
            )
            ensureActive()
            when (resultat) {
                is ResultatAjoutCombinaison.Invalide -> {
                    if (_state.value.ajout == ajoutEnCours) {
                        _state.value = _state.value.copy(
                            ajout = ajoutEnCours.copy(erreur = resultat.erreur, enCours = false),
                        )
                    }
                }
                is ResultatAjoutCombinaison.Valide -> {
                    journalRepository.enregistrerEntrees(resultat.entrees)
                    ensureActive()
                    if (_state.value.ajout == ajoutEnCours) {
                        _state.value = _state.value.copy(
                            ajout = null,
                            feedback = ActionFeedback.COMBINAISON_AJOUTEE,
                        )
                    }
                }
            }
        }
    }

    fun onAjoutCancel() {
        _state.value = _state.value.copy(ajout = null)
    }

    fun onDeleteClick(combinaison: Combinaison) {
        viewModelScope.launch(dispatcher) {
            journalRepository.supprimerCombinaison(combinaison.id)
            val combinaisons = journalRepository.combinaisons()
            ensureActive()
            _state.value = _state.value.copy(
                combinaisons = combinaisons,
                feedback = ActionFeedback.COMBINAISON_SUPPRIMEE,
            )
        }
    }

    /** Efface le retour affiché une fois qu'il a été montré à l'utilisateur. */
    fun onFeedbackShown() {
        _state.value = _state.value.copy(feedback = null)
    }

    fun onEditorNomChange(nom: String) {
        updateEditor { it.copy(nom = nom, validationError = null) }
    }

    fun onEditorQueryChange(query: String) {
        updateEditor { it.copy(query = query) }
        searchJob?.cancel()
        if (_state.value.editor == null) return
        if (query.isBlank()) {
            updateEditor { it.copy(results = emptyList()) }
            return
        }
        searchJob = viewModelScope.launch(dispatcher) {
            val results = alimentRepository.rechercher(query)
            ensureActive()
            updateEditor { if (it.query == query) it.copy(results = results) else it }
        }
    }

    fun onEditorAlimentClick(aliment: Aliment) {
        updateEditor {
            it.copy(selectedAliment = aliment, quantityInput = "", quantityError = null)
        }
    }

    fun onEditorQuantityChange(saisie: String) {
        updateEditor { it.copy(quantityInput = saisie, quantityError = null) }
    }

    fun onEditorAddLigne() {
        val editor = _state.value.editor ?: return
        val aliment = editor.selectedAliment ?: return
        when (val result = validerQuantiteG(editor.quantityInput)) {
            is ResultatQuantite.Invalide -> updateEditor { it.copy(quantityError = result.erreur) }
            is ResultatQuantite.Valide -> updateEditor {
                it.copy(
                    lignes = it.lignes + LigneCombinaisonEditorUiState(
                        alimentId = aliment.id,
                        alimentNom = aliment.nom,
                        quantiteInput = formatSaisie(result.grammes),
                    ),
                    selectedAliment = null,
                    quantityInput = "",
                    quantityError = null,
                    validationError = null,
                )
            }
        }
    }

    fun onEditorLigneQuantiteChange(index: Int, saisie: String) {
        updateEditor { editor ->
            if (index !in editor.lignes.indices) return@updateEditor editor
            editor.copy(
                lignes = editor.lignes.mapIndexed { i, ligne ->
                    if (i == index) ligne.copy(quantiteInput = saisie, quantiteError = null) else ligne
                },
                validationError = null,
            )
        }
    }

    fun onEditorRemoveLigne(index: Int) {
        updateEditor { it.copy(lignes = it.lignes.filterIndexed { i, _ -> i != index }) }
    }

    fun onEditorConfirm() {
        val editor = _state.value.editor ?: return
        val quantites = editor.lignes.map { validerQuantiteG(it.quantiteInput) }
        if (quantites.any { it is ResultatQuantite.Invalide }) {
            updateEditor { current ->
                current.copy(
                    lignes = current.lignes.mapIndexed { index, ligne ->
                        when (val resultat = quantites[index]) {
                            is ResultatQuantite.Invalide -> ligne.copy(quantiteError = resultat.erreur)
                            is ResultatQuantite.Valide -> ligne
                        }
                    },
                )
            }
            return
        }
        val lignes = editor.lignes.mapIndexed { index, ligne ->
            val resultat = quantites[index] as ResultatQuantite.Valide
            LigneCombinaison(ligne.alimentId, ligne.alimentNom, resultat.grammes)
        }
        val combinaison = Combinaison(id = editor.id ?: 0, nom = editor.nom, lignes = lignes)
        when (val result = validerCombinaison(combinaison)) {
            is ResultatCombinaison.Invalide -> updateEditor { it.copy(validationError = result.erreur) }
            is ResultatCombinaison.Valide -> {
                _state.value = _state.value.copy(
                    editor = null,
                    feedback = ActionFeedback.COMBINAISON_ENREGISTREE,
                )
                viewModelScope.launch(dispatcher) {
                    if (editor.id == null) {
                        journalRepository.enregistrerCombinaison(result.combinaison)
                    } else {
                        journalRepository.modifierCombinaison(result.combinaison)
                    }
                    val combinaisons = journalRepository.combinaisons()
                    ensureActive()
                    _state.value = _state.value.copy(combinaisons = combinaisons)
                }
            }
        }
    }

    fun onEditorCancel() {
        _state.value = _state.value.copy(editor = null)
    }

    private fun reload() {
        viewModelScope.launch(dispatcher) {
            val combinaisons = journalRepository.combinaisons()
            ensureActive()
            _state.value = _state.value.copy(combinaisons = combinaisons)
        }
    }

    private fun updateEditor(transform: (CombinaisonEditorUiState) -> CombinaisonEditorUiState) {
        val editor = _state.value.editor ?: return
        _state.value = _state.value.copy(editor = transform(editor))
    }

}
