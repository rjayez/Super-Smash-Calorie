package fr.rjayez.supersmashcalorie.app.feature.savedmeals

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.Source
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SavedMealsScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val pain = LigneCombinaison("ciqual:1", "Pain", 100.0)
    private val beurre = LigneCombinaison("ciqual:2", "Beurre", 10.0)
    private val combinaison = Combinaison(id = 1, nom = "Petit-déjeuner", lignes = listOf(pain, beurre))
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
    private val beurreAliment = Aliment(
        id = "ciqual:2",
        source = Source.CIQUAL,
        nom = "Beurre demi-sel",
        nomNormalise = "beurre demi sel",
        marque = null,
        codeBarres = null,
        categorie = "matières grasses",
        kcal = 750.0,
        proteines = 0.7,
        glucides = 0.6,
        lipides = 82.0,
    )

    @Test
    fun la_liste_vide_affiche_un_état_vide_clair() {
        composeRule.setContent {
            Screen(state = SavedMealsUiState())
        }

        composeRule.onNodeWithText("Ajouter une combinaison").assertIsDisplayed()
        composeRule.onNodeWithText("Aucune combinaison").assertIsDisplayed()
        composeRule.onNodeWithText("Crée une combinaison pour l'ajouter à un créneau en un geste.")
            .assertIsDisplayed()
    }

    @Test
    fun la_liste_affiche_les_combinaisons_en_cartes_avec_leurs_lignes_et_leurs_actions() {
        var ajoutee: Combinaison? = null
        var modifiee: Combinaison? = null
        var supprimee: Combinaison? = null
        composeRule.setContent {
            Screen(
                state = SavedMealsUiState(combinaisons = listOf(combinaison)),
                onAjouterClick = { ajoutee = it },
                onEditClick = { modifiee = it },
                onDeleteClick = { supprimee = it },
            )
        }

        composeRule.onNodeWithText("Petit-déjeuner").assertIsDisplayed()
        composeRule.onNodeWithText("Pain · 100 g").assertIsDisplayed()
        composeRule.onNodeWithText("Beurre · 10 g").assertIsDisplayed()
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.onNodeWithContentDescription("Actions de la combinaison").performClick()
        composeRule.onNodeWithText("Modifier").performClick()
        composeRule.onNodeWithContentDescription("Actions de la combinaison").performClick()
        composeRule.onNodeWithText("Supprimer").performClick()
        composeRule.runOnIdle {
            assertEquals(combinaison, ajoutee)
            assertEquals(combinaison, modifiee)
            assertEquals(combinaison, supprimee)
        }
    }

    @Test
    fun l_ajout_rapide_choisit_un_créneau_puis_valide_ou_annule() {
        var creneau: Creneau? = null
        var confirme = false
        var annule = false
        var state by mutableStateOf(
            SavedMealsUiState(
                ajout = AjoutCombinaisonUiState(
                    combinaison = combinaison,
                    erreur = ErreurAjoutCombinaison.ALIMENT_INTROUVABLE,
                ),
            ),
        )
        composeRule.setContent {
            Screen(
                state = state,
                onAjoutCreneauChange = {
                    creneau = it
                    state = state.copy(ajout = state.ajout?.copy(creneau = it))
                },
                onAjoutConfirm = { confirme = true },
                onAjoutCancel = { annule = true },
            )
        }

        composeRule.onAllNodesWithText("Petit-déjeuner").assertCountEquals(2)
        composeRule.onNodeWithText("Un aliment de cette combinaison est introuvable dans la base.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Ajouter").assertIsNotEnabled()
        composeRule.onNodeWithText("Déjeuner").performClick()
        composeRule.runOnIdle { assertEquals(Creneau.DEJEUNER, creneau) }
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.onNodeWithText("Annuler").performClick()
        composeRule.runOnIdle {
            assertEquals(true, confirme)
            assertEquals(true, annule)
        }
    }

    @Test
    fun l_éditeur_de_combinaison_s_affiche_en_plein_écran_et_transmet_les_saisies() {
        val editor = CombinaisonEditorUiState(
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaisonEditorUiState(pain.alimentId, pain.alimentNom, "100")),
            query = "farine",
            results = listOf(farineAliment),
            selectedAliment = beurreAliment,
            quantityInput = "10",
            quantityError = ErreurQuantite.NON_POSITIVE,
            validationError = ErreurCombinaison.NOM_VIDE,
        )
        var state by mutableStateOf(SavedMealsUiState(editor = editor))
        var nom: String? = null
        var requete: String? = null
        var aliment: Aliment? = null
        var ajoutLigne = false
        var ligneRetiree: Int? = null
        var confirme = false
        var annule = false
        composeRule.setContent {
            Screen(
                state = state,
                onEditorNomChange = {
                    nom = it
                    state = state.copy(editor = state.editor?.copy(nom = it))
                },
                onEditorQueryChange = {
                    requete = it
                    state = state.copy(editor = state.editor?.copy(query = it))
                },
                onEditorAlimentClick = { aliment = it },
                onEditorAddLigne = { ajoutLigne = true },
                onEditorRemoveLigne = { ligneRetiree = it },
                onEditorConfirm = { confirme = true },
                onEditorCancel = { annule = true },
            )
        }

        composeRule.onNodeWithText("Nouvelle combinaison").assertIsDisplayed()
        composeRule.onNodeWithText("Retirer").assertIsDisplayed()
        composeRule.onNodeWithText("Farine de blé").performClick()
        composeRule.onNodeWithText("Ajouter la ligne").performScrollTo().performClick()
        composeRule.onNodeWithText("Retirer").performScrollTo().performClick()
        composeRule.onNode(hasSetTextAction() and hasText("Petit-déjeuner"))
            .performScrollTo()
            .performTextReplacement("Déjeuner")
        composeRule.onNodeWithText("Rechercher un aliment").performScrollTo().performTextReplacement("beurre")
        composeRule.onNodeWithText("Valider").performClick()
        composeRule.onNodeWithText("Annuler").performClick()
        composeRule.runOnIdle {
            assertEquals("Déjeuner", nom)
            assertEquals("beurre", requete)
            assertEquals(farineAliment, aliment)
            assertEquals(true, ajoutLigne)
            assertEquals(0, ligneRetiree)
            assertEquals(true, confirme)
            assertEquals(true, annule)
        }
        composeRule.onNodeWithText("Saisis un nom.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.").performScrollTo().assertIsDisplayed()

        composeRule.runOnIdle { state = state.copy(editor = editor.copy(id = 7)) }
        composeRule.onNodeWithText("Modifier la combinaison").assertIsDisplayed()
    }

    @Composable
    private fun Screen(
        state: SavedMealsUiState,
        onAddClick: () -> Unit = {},
        onAjouterClick: (Combinaison) -> Unit = {},
        onAjoutCreneauChange: (Creneau) -> Unit = {},
        onAjoutConfirm: () -> Unit = {},
        onAjoutCancel: () -> Unit = {},
        onEditClick: (Combinaison) -> Unit = {},
        onDeleteClick: (Combinaison) -> Unit = {},
        onEditorNomChange: (String) -> Unit = {},
        onEditorQueryChange: (String) -> Unit = {},
        onEditorAlimentClick: (Aliment) -> Unit = {},
        onEditorQuantityChange: (String) -> Unit = {},
        onEditorAddLigne: () -> Unit = {},
        onEditorLigneQuantiteChange: (Int, String) -> Unit = { _, _ -> },
        onEditorRemoveLigne: (Int) -> Unit = {},
        onEditorConfirm: () -> Unit = {},
        onEditorCancel: () -> Unit = {},
    ) {
        SmashTheme {
            SavedMealsScreen(
                state = state,
                onAddClick = onAddClick,
                onAjouterClick = onAjouterClick,
                onAjoutCreneauChange = onAjoutCreneauChange,
                onAjoutConfirm = onAjoutConfirm,
                onAjoutCancel = onAjoutCancel,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                onEditorNomChange = onEditorNomChange,
                onEditorQueryChange = onEditorQueryChange,
                onEditorAlimentClick = onEditorAlimentClick,
                onEditorQuantityChange = onEditorQuantityChange,
                onEditorAddLigne = onEditorAddLigne,
                onEditorLigneQuantiteChange = onEditorLigneQuantiteChange,
                onEditorRemoveLigne = onEditorRemoveLigne,
                onEditorConfirm = onEditorConfirm,
                onEditorCancel = onEditorCancel,
            )
        }
    }
}
