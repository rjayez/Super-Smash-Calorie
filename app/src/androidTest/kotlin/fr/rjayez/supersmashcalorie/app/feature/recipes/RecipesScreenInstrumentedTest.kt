package fr.rjayez.supersmashcalorie.app.feature.recipes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ErreurRecette
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.UnitePortion
import fr.rjayez.supersmashcalorie.domain.poidsPart
import fr.rjayez.supersmashcalorie.domain.valeursPour100g
import fr.rjayez.supersmashcalorie.domain.valeursPourQuantite
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecipesScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val farineAliment = Aliment(
        id = "ciqual:4001",
        source = Source.CIQUAL,
        nom = "Farine de blé",
        nomNormalise = "farine de ble",
        marque = null,
        codeBarres = null,
        categorie = "céréales",
        kcal = 350.0,
        proteines = 10.0,
        glucides = 70.0,
        lipides = 2.0,
    )
    private val oeufAliment = Aliment(
        id = "ciqual:22000",
        source = Source.CIQUAL,
        nom = "Œuf",
        nomNormalise = "oeuf",
        marque = null,
        codeBarres = null,
        categorie = "œufs",
        kcal = 140.0,
        proteines = 12.0,
        glucides = 1.0,
        lipides = 10.0,
    )
    private val aliments = listOf(farineAliment, oeufAliment)
    private val recette = Recette(
        id = 12,
        nom = "Gâteau",
        ingredients = listOf(
            Ingredient(farineAliment.id, farineAliment.nom, 400.0),
            Ingredient(oeufAliment.id, oeufAliment.nom, 200.0),
        ),
        poidsCuitG = 800.0,
        nombreParts = 4,
    )
    private val affichee = RecetteAfficheeUiState(
        recette = recette,
        valeursPour100g = valeursPour100g(recette) { id -> aliments.firstOrNull { it.id == id } },
        poidsPartG = poidsPart(recette),
        valeursPart = valeursPourQuantite(
            valeursPour100g(recette) { id -> aliments.firstOrNull { it.id == id } },
            poidsPart(recette),
        ),
    )

    @Test
    fun la_liste_vide_affiche_un_état_vide_clair() {
        composeRule.setContent {
            Screen(state = RecipesUiState())
        }

        composeRule.onNodeWithText("Nouvelle recette").assertIsDisplayed()
        composeRule.onNodeWithText("Aucune recette").assertIsDisplayed()
        composeRule.onNodeWithText("Crée une recette pour l'ajouter à un créneau en grammes ou en parts.")
            .assertIsDisplayed()
    }

    @Test
    fun la_liste_affiche_les_recettes_en_cartes_et_transmet_les_actions() {
        var ouverte: RecetteAfficheeUiState? = null
        var ajoutee: RecetteAfficheeUiState? = null
        var modifiee: RecetteAfficheeUiState? = null
        var supprimee: RecetteAfficheeUiState? = null
        composeRule.setContent {
            Screen(
                state = RecipesUiState(recettes = listOf(affichee)),
                onRecetteClick = { ouverte = it },
                onAjouterClick = { ajoutee = it },
                onEditClick = { modifiee = it },
                onDeleteClick = { supprimee = it },
            )
        }

        composeRule.onNodeWithText("GÂTEAU").assertIsDisplayed()
        composeRule.onNodeWithText("Pour 100 g : 210 kcal · Protéines 8 g · Glucides 35,3 g · Lipides 3,5 g")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Une part : 200 g").assertIsDisplayed()
        composeRule.onNodeWithText("GÂTEAU").performClick()
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.onNodeWithContentDescription("Actions de la recette").performClick()
        composeRule.onNodeWithText("Modifier").performClick()
        composeRule.onNodeWithContentDescription("Actions de la recette").performClick()
        composeRule.onNodeWithText("Supprimer").performClick()
        composeRule.runOnIdle {
            assertEquals(affichee, ouverte)
            assertEquals(affichee, ajoutee)
            assertEquals(affichee, modifiee)
            assertEquals(affichee, supprimee)
        }
    }

    @Test
    fun la_fiche_affiche_les_valeurs_et_les_ingrédients_de_façon_lisible() {
        var fermee = false
        composeRule.setContent {
            Screen(
                state = RecipesUiState(fiche = affichee),
                onFicheClose = { fermee = true },
            )
        }

        composeRule.onNodeWithText("GÂTEAU").assertIsDisplayed()
        composeRule.onNodeWithText("Pour 100 g : 210 kcal · Protéines 8 g · Glucides 35,3 g · Lipides 3,5 g")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Une part : 200 g").assertIsDisplayed()
        composeRule.onNodeWithText("Une part : 420 kcal · Protéines 16 g · Glucides 70,5 g · Lipides 7 g")
            .assertIsDisplayed()
        composeRule.onNodeWithText("INGRÉDIENTS").assertIsDisplayed()
        composeRule.onNodeWithText("Farine de blé").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("400 g").assertIsDisplayed()
        composeRule.onNodeWithText("Œuf").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("200 g").assertIsDisplayed()
        composeRule.onNodeWithText("Fermer").performClick()
        composeRule.runOnIdle { assertEquals(true, fermee) }
    }

    @Test
    fun l_ajout_d_une_part_choisit_créneau_et_unité_puis_valide_ou_annule() {
        var confirme = false
        var annule = false
        var state by mutableStateOf(RecipesUiState(ajout = AjoutRecetteUiState(recette = recette)))
        composeRule.setContent {
            Screen(
                state = state,
                onAjoutCreneauChange = {
                    state = state.copy(ajout = state.ajout?.copy(creneau = it))
                },
                onAjoutUniteChange = {
                    state = state.copy(ajout = state.ajout?.copy(unite = it))
                },
                onAjoutConfirm = { confirme = true },
                onAjoutCancel = { annule = true },
            )
        }

        composeRule.onNodeWithText("GÂTEAU").assertIsDisplayed()
        composeRule.onNodeWithText("Quantité (parts)").assertIsDisplayed()
        composeRule.onNodeWithText("Ajouter").assertIsNotEnabled()
        composeRule.onNodeWithText("Déjeuner").performClick()
        composeRule.onNodeWithText("En grammes").performClick()
        composeRule.runOnIdle {
            assertEquals(Creneau.DEJEUNER, state.ajout?.creneau)
            assertEquals(UnitePortion.G, state.ajout?.unite)
        }
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.onNodeWithText("Annuler").performClick()
        composeRule.runOnIdle {
            assertEquals(true, confirme)
            assertEquals(true, annule)
        }
    }

    @Test
    fun l_éditeur_de_recette_s_affiche_en_plein_écran_et_transmet_les_saisies() {
        val editor = RecetteEditorUiState(
            nom = "Gâteau",
            ingredients = listOf(
                IngredientEditorUiState(farineAliment.id, farineAliment.nom, "400"),
            ),
            poidsCuitInput = "800",
            poidsCuitError = ErreurQuantite.NON_POSITIVE,
            nombrePartsInput = "4",
            nombrePartsError = ErreurRecette.NOMBRE_PARTS_INVALIDE,
            query = "farine",
            results = listOf(farineAliment),
            selectedAliment = oeufAliment,
            quantityInput = "100",
            quantityError = ErreurQuantite.VIDE,
            validationError = ErreurRecette.NOM_VIDE,
        )
        var state by mutableStateOf(RecipesUiState(editor = editor))
        var ingredientRetire: Int? = null
        var ajoutIngredient = false
        var confirme = false
        var annule = false
        composeRule.setContent {
            Screen(
                state = state,
                onEditorNomChange = {
                    state = state.copy(editor = state.editor?.copy(nom = it))
                },
                onEditorPoidsCuitChange = {
                    state = state.copy(editor = state.editor?.copy(poidsCuitInput = it))
                },
                onEditorNombrePartsChange = {
                    state = state.copy(editor = state.editor?.copy(nombrePartsInput = it))
                },
                onEditorAddIngredient = { ajoutIngredient = true },
                onEditorRemoveIngredient = { ingredientRetire = it },
                onEditorConfirm = { confirme = true },
                onEditorCancel = { annule = true },
            )
        }

        composeRule.onNodeWithText("NOUVELLE RECETTE").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction() and hasText("Gâteau")).remplacerTexteSansClavier("Tarte")
        composeRule.onNodeWithText("Poids cuit (g)").performScrollTo().remplacerTexteSansClavier("900")
        composeRule.onNodeWithText("Nombre de parts").performScrollTo().remplacerTexteSansClavier("6")
        composeRule.onNodeWithText("Retirer").performScrollTo().performClick()
        composeRule.onNodeWithText("Ajouter l'ingrédient").performScrollTo().performClick()
        composeRule.onNodeWithText("Enregistrer").performClick()
        composeRule.onNodeWithText("Annuler").performClick()
        composeRule.runOnIdle {
            assertEquals("Tarte", state.editor?.nom)
            assertEquals("900", state.editor?.poidsCuitInput)
            assertEquals("6", state.editor?.nombrePartsInput)
            assertEquals(0, ingredientRetire)
            assertEquals(true, ajoutIngredient)
            assertEquals(true, confirme)
            assertEquals(true, annule)
        }
        composeRule.onNodeWithText("Saisis une quantité en grammes.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Le nombre de parts doit être un entier supérieur à 0.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Saisis un nom.").performScrollTo().assertIsDisplayed()

        composeRule.runOnIdle { state = state.copy(editor = state.editor?.copy(id = 7)) }
        composeRule.onNodeWithText("MODIFIER LA RECETTE").assertIsDisplayed()
    }

    /**
     * Remplace le texte sans demander le focus, pour ne pas ouvrir le clavier :
     * le panneau du dialogue se décale alors sous le clavier dans le test Compose.
     */
    private fun SemanticsNodeInteraction.remplacerTexteSansClavier(texte: String) {
        performSemanticsAction(SemanticsActions.SetText) { it(AnnotatedString(texte)) }
    }

    @Composable
    private fun Screen(
        state: RecipesUiState,
        onAddClick: () -> Unit = {},
        onRecetteClick: (RecetteAfficheeUiState) -> Unit = {},
        onFicheClose: () -> Unit = {},
        onAjouterClick: (RecetteAfficheeUiState) -> Unit = {},
        onAjoutCreneauChange: (Creneau) -> Unit = {},
        onAjoutUniteChange: (UnitePortion) -> Unit = {},
        onAjoutQuantiteChange: (String) -> Unit = {},
        onAjoutConfirm: () -> Unit = {},
        onAjoutCancel: () -> Unit = {},
        onEditClick: (RecetteAfficheeUiState) -> Unit = {},
        onDeleteClick: (RecetteAfficheeUiState) -> Unit = {},
        onEditorNomChange: (String) -> Unit = {},
        onEditorPoidsCuitChange: (String) -> Unit = {},
        onEditorNombrePartsChange: (String) -> Unit = {},
        onEditorQueryChange: (String) -> Unit = {},
        onEditorAlimentClick: (Aliment) -> Unit = {},
        onEditorQuantityChange: (String) -> Unit = {},
        onEditorAddIngredient: () -> Unit = {},
        onEditorIngredientQuantiteChange: (Int, String) -> Unit = { _, _ -> },
        onEditorRemoveIngredient: (Int) -> Unit = {},
        onEditorConfirm: () -> Unit = {},
        onEditorCancel: () -> Unit = {},
    ) {
        SmashTheme {
            RecipesScreen(
                state = state,
                onAddClick = onAddClick,
                onRecetteClick = onRecetteClick,
                onFicheClose = onFicheClose,
                onAjouterClick = onAjouterClick,
                onAjoutCreneauChange = onAjoutCreneauChange,
                onAjoutUniteChange = onAjoutUniteChange,
                onAjoutQuantiteChange = onAjoutQuantiteChange,
                onAjoutConfirm = onAjoutConfirm,
                onAjoutCancel = onAjoutCancel,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                onEditorNomChange = onEditorNomChange,
                onEditorPoidsCuitChange = onEditorPoidsCuitChange,
                onEditorNombrePartsChange = onEditorNombrePartsChange,
                onEditorQueryChange = onEditorQueryChange,
                onEditorAlimentClick = onEditorAlimentClick,
                onEditorQuantityChange = onEditorQuantityChange,
                onEditorAddIngredient = onEditorAddIngredient,
                onEditorIngredientQuantiteChange = onEditorIngredientQuantiteChange,
                onEditorRemoveIngredient = onEditorRemoveIngredient,
                onEditorConfirm = onEditorConfirm,
                onEditorCancel = onEditorCancel,
            )
        }
    }
}
