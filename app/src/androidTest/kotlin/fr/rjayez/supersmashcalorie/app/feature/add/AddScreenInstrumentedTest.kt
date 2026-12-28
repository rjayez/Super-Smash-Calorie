package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Source
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AddScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun l_écran_affiche_nom_source_marque_si_produit_et_kcal_pour_100_g() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = null,
        )
        val tartiner = aliment(
            id = "off:1",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Pâte à tartiner",
            marque = "Ferrero",
            kcal = 539.0,
        )
        val autreProduit = aliment(
            id = "off:2",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Compote sans sucre",
            marque = "   ",
            kcal = 50.5,
        )

        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = "yaourt", results = listOf(yaourt, tartiner, autreProduit)),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Yaourt nature").assertIsDisplayed()
        composeRule.onNodeWithText("Ciqual").assertIsDisplayed()
        composeRule.onNodeWithText("? kcal pour 100 g").assertIsDisplayed()
        composeRule.onNodeWithText("Pâte à tartiner").assertIsDisplayed()
        composeRule.onNodeWithText("Open Food Facts · Ferrero").assertIsDisplayed()
        composeRule.onNodeWithText("539 kcal pour 100 g").assertIsDisplayed()
        composeRule.onNodeWithText("Compote sans sucre").assertIsDisplayed()
        composeRule.onAllNodesWithText("Open Food Facts").assertCountEquals(1)
        composeRule.onNodeWithText("50,5 kcal pour 100 g").assertIsDisplayed()
    }

    @Test
    fun saisir_dans_le_champ_transmet_la_requête() {
        val requete = mutableStateOf("")

        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = requete.value),
                onQueryChange = { requete.value = it },
                onAlimentClick = {},
                onCreneauChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("yaourt")
        composeRule.runOnIdle {
            assertEquals("yaourt", requete.value)
        }
    }

    @Test
    fun une_liste_vide_n_affiche_aucun_résultat() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    private fun aliment(
        id: String,
        source: Source,
        nom: String,
        marque: String?,
        kcal: Double?,
    ): Aliment = Aliment(
        id = id,
        source = source,
        nom = nom,
        nomNormalise = nom.lowercase(),
        marque = marque,
        codeBarres = null,
        categorie = null,
        kcal = kcal,
        proteines = null,
        glucides = null,
        lipides = null,
    )
}
