package fr.rjayez.supersmashcalorie.app.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.app.ui.formatSaisie
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ErreurRecette
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ResultatQuantite
import fr.rjayez.supersmashcalorie.domain.ResultatRecette
import fr.rjayez.supersmashcalorie.domain.UnitePortion
import fr.rjayez.supersmashcalorie.domain.creerEntreeRecette
import fr.rjayez.supersmashcalorie.domain.journeeDe
import fr.rjayez.supersmashcalorie.domain.poidsPart
import fr.rjayez.supersmashcalorie.domain.validerQuantite
import fr.rjayez.supersmashcalorie.domain.validerQuantiteG
import fr.rjayez.supersmashcalorie.domain.validerRecette
import fr.rjayez.supersmashcalorie.domain.valeursPour100g
import fr.rjayez.supersmashcalorie.domain.valeursPourQuantite
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Recette affichée dans la liste ou la fiche, avec ses valeurs calculées. */
data class RecetteAfficheeUiState(
    val recette: Recette,
    val valeursPour100g: Apport,
    val poidsPartG: Double,
    val valeursPart: Apport,
)

/** Ingrédient en cours d'édition : aliment et quantité en grammes saisie au clavier. */
data class IngredientEditorUiState(
    val alimentId: String,
    val alimentNom: String,
    val quantiteInput: String,
    val quantiteError: ErreurQuantite? = null,
)

data class RecetteEditorUiState(
    val id: Long? = null,
    val nom: String = "",
    val ingredients: List<IngredientEditorUiState> = emptyList(),
    val poidsCuitInput: String = "",
    val poidsCuitError: ErreurQuantite? = null,
    val nombrePartsInput: String = "",
    val nombrePartsError: ErreurRecette? = null,
    val query: String = "",
    val results: List<Aliment> = emptyList(),
    val selectedAliment: Aliment? = null,
    val quantityInput: String = "",
    val quantityError: ErreurQuantite? = null,
    val validationError: ErreurRecette? = null,
)

data class AjoutRecetteUiState(
    val recette: Recette,
    val creneau: Creneau? = null,
    val unite: UnitePortion = UnitePortion.PARTS,
    val quantiteInput: String = "1",
    val quantiteError: ErreurQuantite? = null,
    val enCours: Boolean = false,
)

data class RecipesUiState(
    val recettes: List<RecetteAfficheeUiState> = emptyList(),
    val editor: RecetteEditorUiState? = null,
    val fiche: RecetteAfficheeUiState? = null,
    val ajout: AjoutRecetteUiState? = null,
    val feedback: ActionFeedback? = null,
)

class RecipesViewModel(
    private val journalRepository: DepotJournal,
    private val alimentRepository: DepotAliments,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(RecipesUiState())
    val state: StateFlow<RecipesUiState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        reload()
    }

    fun onAddClick() {
        _state.value = _state.value.copy(editor = RecetteEditorUiState())
    }

    fun onEditClick(recette: Recette) {
        _state.value = _state.value.copy(
            editor = RecetteEditorUiState(
                id = recette.id,
                nom = recette.nom,
                ingredients = recette.ingredients.map { ingredient ->
                    IngredientEditorUiState(
                        alimentId = ingredient.alimentId,
                        alimentNom = ingredient.alimentNom,
                        quantiteInput = formatSaisie(ingredient.quantiteG),
                    )
                },
                poidsCuitInput = formatSaisie(recette.poidsCuitG),
                nombrePartsInput = recette.nombreParts.toString(),
            ),
        )
    }

    fun onDeleteClick(recette: Recette) {
        viewModelScope.launch(dispatcher) {
            journalRepository.supprimerRecette(recette.id)
            val recettes = journalRepository.recettes().map { afficher(it) }
            ensureActive()
            val state = _state.value
            _state.value = state.copy(
                recettes = recettes,
                fiche = state.fiche?.takeIf { it.recette.id != recette.id },
                feedback = ActionFeedback.RECETTE_SUPPRIMEE,
            )
        }
    }

    /** Efface le retour affiché une fois qu'il a été montré à l'utilisateur. */
    fun onFeedbackShown() {
        _state.value = _state.value.copy(feedback = null)
    }

    fun onRecetteClick(item: RecetteAfficheeUiState) {
        _state.value = _state.value.copy(fiche = item)
    }

    fun onFicheClose() {
        _state.value = _state.value.copy(fiche = null)
    }

    fun onAjouterClick(recette: Recette, creneau: Creneau? = null) {
        _state.value = _state.value.copy(
            ajout = AjoutRecetteUiState(recette = recette, creneau = creneau),
        )
    }

    fun onAjoutCreneauChange(creneau: Creneau) {
        val ajout = _state.value.ajout ?: return
        if (ajout.enCours) return
        _state.value = _state.value.copy(ajout = ajout.copy(creneau = creneau))
    }

    fun onAjoutUniteChange(unite: UnitePortion) {
        val ajout = _state.value.ajout ?: return
        if (ajout.enCours || ajout.unite == unite) return
        // Convertit la quantité saisie dans la nouvelle unité : 1 part = poids d'une part.
        val quantiteInput = when (val resultat = validerQuantite(ajout.quantiteInput)) {
            is ResultatQuantite.Invalide -> ajout.quantiteInput
            is ResultatQuantite.Valide -> {
                val poids = poidsPart(ajout.recette)
                val convertie = if (unite == UnitePortion.G) {
                    resultat.grammes * poids
                } else {
                    resultat.grammes / poids
                }
                formatSaisie(convertie)
            }
        }
        _state.value = _state.value.copy(
            ajout = ajout.copy(unite = unite, quantiteInput = quantiteInput, quantiteError = null),
        )
    }

    fun onAjoutQuantiteChange(saisie: String) {
        val ajout = _state.value.ajout ?: return
        if (ajout.enCours) return
        _state.value = _state.value.copy(ajout = ajout.copy(quantiteInput = saisie, quantiteError = null))
    }

    fun onAjoutConfirm() {
        val ajout = _state.value.ajout ?: return
        val creneau = ajout.creneau ?: return
        if (ajout.enCours) return
        // La saisie est un nombre positif, en grammes ou en parts selon l'unité choisie.
        val quantite = when (val resultat = validerQuantite(ajout.quantiteInput)) {
            is ResultatQuantite.Invalide -> {
                _state.value = _state.value.copy(ajout = ajout.copy(quantiteError = resultat.erreur))
                return
            }
            is ResultatQuantite.Valide -> resultat.grammes
        }
        // Marque l'ajout comme en cours avant de lancer la coroutine pour bloquer un double appui.
        val ajoutEnCours = ajout.copy(quantiteError = null, enCours = true)
        _state.value = _state.value.copy(ajout = ajoutEnCours)
        viewModelScope.launch(dispatcher) {
            val entree = creerEntreeRecette(
                jour = journeeDe(clock()),
                creneau = creneau,
                recette = ajoutEnCours.recette,
                quantite = quantite,
                unite = ajoutEnCours.unite,
                trouverAliment = alimentRepository::trouverParId,
            )
            ensureActive()
            journalRepository.enregistrerEntree(entree)
            ensureActive()
            if (_state.value.ajout == ajoutEnCours) {
                _state.value = _state.value.copy(
                    ajout = null,
                    feedback = ActionFeedback.RECETTE_AJOUTEE,
                )
            }
        }
    }

    fun onAjoutCancel() {
        _state.value = _state.value.copy(ajout = null)
    }

    fun onEditorNomChange(nom: String) {
        updateEditor { it.copy(nom = nom, validationError = null) }
    }

    fun onEditorPoidsCuitChange(saisie: String) {
        updateEditor { it.copy(poidsCuitInput = saisie, poidsCuitError = null, validationError = null) }
    }

    fun onEditorNombrePartsChange(saisie: String) {
        updateEditor {
            it.copy(nombrePartsInput = saisie, nombrePartsError = null, validationError = null)
        }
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

    fun onEditorAddIngredient() {
        val editor = _state.value.editor ?: return
        val aliment = editor.selectedAliment ?: return
        when (val result = validerQuantiteG(editor.quantityInput)) {
            is ResultatQuantite.Invalide -> updateEditor { it.copy(quantityError = result.erreur) }
            is ResultatQuantite.Valide -> updateEditor {
                it.copy(
                    ingredients = it.ingredients + IngredientEditorUiState(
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

    fun onEditorIngredientQuantiteChange(index: Int, saisie: String) {
        updateEditor { editor ->
            if (index !in editor.ingredients.indices) return@updateEditor editor
            editor.copy(
                ingredients = editor.ingredients.mapIndexed { i, ingredient ->
                    if (i == index) {
                        ingredient.copy(quantiteInput = saisie, quantiteError = null)
                    } else {
                        ingredient
                    }
                },
                validationError = null,
            )
        }
    }

    fun onEditorRemoveIngredient(index: Int) {
        updateEditor { it.copy(ingredients = it.ingredients.filterIndexed { i, _ -> i != index }) }
    }

    fun onEditorConfirm() {
        val editor = _state.value.editor ?: return
        val quantites = editor.ingredients.map { validerQuantiteG(it.quantiteInput) }
        if (quantites.any { it is ResultatQuantite.Invalide }) {
            updateEditor { current ->
                current.copy(
                    ingredients = current.ingredients.mapIndexed { index, ingredient ->
                        when (val resultat = quantites[index]) {
                            is ResultatQuantite.Invalide -> ingredient.copy(quantiteError = resultat.erreur)
                            is ResultatQuantite.Valide -> ingredient
                        }
                    },
                )
            }
            return
        }
        val poids = when (val resultat = validerQuantiteG(editor.poidsCuitInput)) {
            is ResultatQuantite.Invalide -> {
                updateEditor { it.copy(poidsCuitError = resultat.erreur, validationError = null) }
                return
            }
            is ResultatQuantite.Valide -> resultat.grammes
        }
        val parts = editor.nombrePartsInput.trim().toIntOrNull()
        if (parts == null || parts <= 0) {
            updateEditor { it.copy(nombrePartsError = ErreurRecette.NOMBRE_PARTS_INVALIDE, validationError = null) }
            return
        }
        val ingredients = editor.ingredients.mapIndexed { index, ingredient ->
            val quantite = quantites[index] as ResultatQuantite.Valide
            Ingredient(ingredient.alimentId, ingredient.alimentNom, quantite.grammes)
        }
        val recette = Recette(
            id = editor.id ?: 0,
            nom = editor.nom,
            ingredients = ingredients,
            poidsCuitG = poids,
            nombreParts = parts,
        )
        when (val result = validerRecette(recette)) {
            is ResultatRecette.Invalide -> updateEditor { it.copy(validationError = result.erreur) }
            is ResultatRecette.Valide -> {
                _state.value = _state.value.copy(
                    editor = null,
                    feedback = ActionFeedback.RECETTE_ENREGISTREE,
                )
                viewModelScope.launch(dispatcher) {
                    if (editor.id == null) {
                        journalRepository.enregistrerRecette(result.recette)
                    } else {
                        journalRepository.modifierRecette(result.recette)
                    }
                    val recettes = journalRepository.recettes().map { afficher(it) }
                    ensureActive()
                    _state.value = _state.value.copy(recettes = recettes)
                }
            }
        }
    }

    fun onEditorCancel() {
        _state.value = _state.value.copy(editor = null)
    }

    private fun reload() {
        viewModelScope.launch(dispatcher) {
            val recettes = journalRepository.recettes().map { afficher(it) }
            ensureActive()
            _state.value = _state.value.copy(recettes = recettes)
        }
    }

    private fun afficher(recette: Recette): RecetteAfficheeUiState {
        val pour100g = valeursPour100g(recette, alimentRepository::trouverParId)
        val poidsPart = poidsPart(recette)
        return RecetteAfficheeUiState(
            recette = recette,
            valeursPour100g = pour100g,
            poidsPartG = poidsPart,
            valeursPart = valeursPourQuantite(pour100g, poidsPart),
        )
    }

    private fun updateEditor(transform: (RecetteEditorUiState) -> RecetteEditorUiState) {
        val editor = _state.value.editor ?: return
        _state.value = _state.value.copy(editor = transform(editor))
    }
}
