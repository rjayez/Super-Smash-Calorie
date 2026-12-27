package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.apport
import fr.rjayez.supersmashcalorie.domain.totalApport
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DayScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val jour = LocalDate.of(2026, 12, 27)
    private val banane = Entree(
        id = 1,
        jour = jour,
        creneau = Creneau.PETIT_DEJEUNER,
        alimentId = "ciqual:13005",
        alimentNom = "Banane",
        quantiteG = 200.0,
        kcalPour100g = 100.0,
        proteinesPour100g = 10.0,
        glucidesPour100g = null,
        lipidesPour100g = 5.0,
    )

    @Test
    fun l_écran_affiche_les_créneaux_les_totaux_les_entrées_et_les_valeurs_inconnues() {
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = listOf(banane)),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Petit-déjeuner").assertIsDisplayed()
        composeRule.onNodeWithText("Déjeuner").assertIsDisplayed()
        composeRule.onNodeWithText("Dîner").assertIsDisplayed()
        composeRule.onNodeWithText("Collation").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Total : 200 kcal · Protéines 20 g · Glucides ? g · Lipides 10 g",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Banane").assertIsDisplayed()
        composeRule.onNodeWithText("200 g · 200 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Protéines 20 g · Glucides ? g · Lipides 10 g").assertIsDisplayed()
        composeRule.onAllNodesWithText(
            "Total : 0 kcal · Protéines 0 g · Glucides 0 g · Lipides 0 g",
        ).assertCountEquals(3)
        composeRule.onAllNodesWithText("Aucune entrée").assertCountEquals(3)
    }

    @Test
    fun cliquer_sur_modifier_et_supprimer_transmet_l_entrée() {
        var entreeModifiee: Entree? = null
        var entreeSupprimee: Entree? = null
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = listOf(banane)),
                onEditClick = { entreeModifiee = it },
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = { entreeSupprimee = it },
            )
        }

        composeRule.onNodeWithText("Modifier").performClick()
        composeRule.onNodeWithText("Supprimer").performClick()
        composeRule.runOnIdle {
            assertEquals(banane, entreeModifiee)
            assertEquals(banane, entreeSupprimee)
        }
    }

    @Test
    fun le_dialogue_de_modification_saisit_valide_et_annule_la_quantité() {
        var saisie: String? = null
        var confirme = false
        var annule = false
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editQuantity = EditQuantityUiState(banane, "250"),
                ),
                onEditClick = {},
                onEditQuantityChange = { saisie = it },
                onEditConfirm = { confirme = true },
                onEditCancel = { annule = true },
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Modifier la quantité").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("2505")
        composeRule.onNodeWithText("Valider").performClick()
        composeRule.onNodeWithText("Annuler").performClick()
        composeRule.runOnIdle {
            assertEquals("2505", saisie)
            assertEquals(true, confirme)
            assertEquals(true, annule)
        }
    }

    @Test
    fun le_dialogue_affiche_l_erreur_de_quantité() {
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editQuantity = EditQuantityUiState(banane, "0", ErreurQuantite.NON_POSITIVE),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Modifier la quantité").assertIsDisplayed()
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.").assertIsDisplayed()
    }

    private fun state(
        entreesPetitDejeuner: List<Entree>,
        editQuantity: EditQuantityUiState? = null,
    ): DayUiState {
        val creneaux = Creneau.entries.map { creneau ->
            val entrees = if (creneau == Creneau.PETIT_DEJEUNER) entreesPetitDejeuner else emptyList()
            CreneauUiState(
                creneau = creneau,
                entrees = entrees.map { EntreeUiState(it, apport(it)) },
                total = totalApport(entrees),
            )
        }
        return DayUiState(jour = jour, creneaux = creneaux, editQuantity = editQuantity)
    }
}
