package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ObjectifsMacros
import fr.rjayez.supersmashcalorie.domain.Unite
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

        composeRule.onNodeWithText("PETIT-DÉJEUNER").assertIsDisplayed()
        composeRule.onNodeWithText("DÉJEUNER").assertIsDisplayed()
        composeRule.onNodeWithText("DÎNER").assertIsDisplayed()
        composeRule.onNodeWithText("COLLATION").assertIsDisplayed()
        composeRule.onNodeWithText("200 kcal").assertIsDisplayed()
        composeRule.onAllNodesWithText("0 kcal").assertCountEquals(3)
        composeRule.onNodeWithText("Banane").assertIsDisplayed()
        composeRule.onNodeWithText("200 g · 200 kcal").assertIsDisplayed()
        composeRule.onAllNodesWithText("Protéines 20 g · Glucides ? g · Lipides 10 g").assertCountEquals(2)
        composeRule.onAllNodesWithText("Protéines 0 g · Glucides 0 g · Lipides 0 g").assertCountEquals(3)
        composeRule.onAllNodesWithText("Aucune entrée").assertCountEquals(3)
        composeRule.onNodeWithText("Anses. 2025. Ciqual French food composition table")
            .performScrollTo()
            .assertIsDisplayed()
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

        composeRule.onNodeWithContentDescription("Actions de l'entrée").performClick()
        composeRule.onNodeWithText("Modifier").performClick()
        composeRule.onNodeWithContentDescription("Actions de l'entrée").performClick()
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

        composeRule.onNodeWithText("MODIFIER LA QUANTITÉ").assertIsDisplayed()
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

        composeRule.onNodeWithText("MODIFIER LA QUANTITÉ").assertIsDisplayed()
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.").assertIsDisplayed()
    }

    @Test
    fun une_entrée_en_centilitres_s_affiche_et_se_modifie_en_centilitres() {
        val soda = banane.copy(
            id = 2,
            alimentNom = "Soda",
            quantiteG = 330.0,
            kcalPour100g = 42.0,
            proteinesPour100g = 0.0,
            glucidesPour100g = 10.6,
            lipidesPour100g = 0.0,
            unite = Unite.CL,
        )
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(soda),
                    editQuantity = EditQuantityUiState(soda, "33"),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onAllNodesWithText("Soda").assertCountEquals(2)
        composeRule.onNodeWithText("33 cl · 138,6 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("MODIFIER LA QUANTITÉ").assertIsDisplayed()
        composeRule.onNodeWithText("Quantité (cl)").assertIsDisplayed()
    }

    @Test
    fun le_dialogue_affiche_l_erreur_de_quantité_vide_en_centilitres() {
        val soda = banane.copy(unite = Unite.CL, quantiteG = 330.0)
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(soda),
                    editQuantity = EditQuantityUiState(soda, "", ErreurQuantite.VIDE),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Saisis une quantité en centilitres.").assertIsDisplayed()
    }

    @Test
    fun l_écran_affiche_l_objectif_du_jour_le_consommé_et_le_reste() {
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = emptyList(), objectifKcal = 2120, resteKcal = 2120.0),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Objectif : 2120 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Consommé : 0 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Reste").assertIsDisplayed()
        composeRule.onNodeWithText("2120").assertIsDisplayed()
        composeRule.onNodeWithText("kcal").assertIsDisplayed()
    }

    @Test
    fun un_reste_négatif_reste_lisible() {
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = listOf(banane), objectifKcal = 150, resteKcal = -50.0),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("DÉPASSEMENT").assertIsDisplayed()
        composeRule.onNodeWithText("−50").assertIsDisplayed()
    }

    @Test
    fun sans_objectif_le_reste_est_inconnu() {
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = emptyList()),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Objectif : à définir dans Profil").assertIsDisplayed()
        composeRule.onNodeWithText("Reste").assertIsDisplayed()
        composeRule.onNodeWithText("?").assertIsDisplayed()
    }

    @Test
    fun l_écran_affiche_les_barres_de_macros_avec_consommé_objectif_et_pourcentage() {
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    objectifKcal = 2120,
                    objectifsMacros = ObjectifsMacros(96, 88, 235),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Protéines : 20 / 96 g · 21 %").assertIsDisplayed()
        composeRule.onNodeWithText("Lipides : 10 / 88 g · 11 %").assertIsDisplayed()
        composeRule.onNodeWithText("Glucides : ? / 235 g · ? %").assertIsDisplayed()
    }

    private fun state(
        entreesPetitDejeuner: List<Entree>,
        editQuantity: EditQuantityUiState? = null,
        objectifKcal: Int? = null,
        objectifsMacros: ObjectifsMacros? = null,
        resteKcal: Double? = null,
    ): DayUiState {
        val creneaux = Creneau.entries.map { creneau ->
            val entrees = if (creneau == Creneau.PETIT_DEJEUNER) entreesPetitDejeuner else emptyList()
            CreneauUiState(
                creneau = creneau,
                entrees = entrees.map { EntreeUiState(it, apport(it)) },
                total = totalApport(entrees),
            )
        }
        return DayUiState(
            jour = jour,
            creneaux = creneaux,
            consomme = totalApport(entreesPetitDejeuner),
            objectifKcal = objectifKcal,
            objectifsMacros = objectifsMacros,
            resteKcal = resteKcal,
            editQuantity = editQuantity,
        )
    }
}
