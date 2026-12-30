package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.Profil
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileWeightScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun l_écran_affiche_le_formulaire_la_tendance_la_courbe_et_l_historique() {
        val pesees = listOf(
            Pesee(id = 1, date = LocalDate.of(2026, 12, 16), poidsKg = 80.0),
            Pesee(id = 2, date = LocalDate.of(2026, 12, 23), poidsKg = 79.75),
            Pesee(id = 3, date = LocalDate.of(2026, 12, 30), poidsKg = 79.5),
        )

        composeRule.setContent {
            SmashTheme {
                ProfileWeightScreen(
                    state = ProfileUiState(
                        pesees = pesees,
                        tendance = -0.25,
                        datePeseeInput = "2026-12-30",
                    ),
                    onSexeChange = {},
                    onAgeChange = {},
                    onTailleChange = {},
                    onPoidsChange = {},
                    onEcartChange = {},
                    onActiviteChange = {},
                    onSave = {},
                    onDatePeseeChange = {},
                    onPoidsPeseeChange = {},
                    onAjouterPesee = {},
                )
            }
        }

        composeRule.onNodeWithText("Poids").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pesée hebdomadaire recommandée.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Date (AAAA-MM-JJ)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ajouter la pesée").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tendance : -0,25 kg par semaine").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Courbe de poids").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2026-12-30 : 79,5 kg").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun sans_Pesée_l_écran_n_affiche_ni_tendance_ni_courbe() {
        composeRule.setContent {
            SmashTheme {
                ProfileWeightScreen(
                    state = ProfileUiState(datePeseeInput = "2026-12-30"),
                    onSexeChange = {},
                    onAgeChange = {},
                    onTailleChange = {},
                    onPoidsChange = {},
                    onEcartChange = {},
                    onActiviteChange = {},
                    onSave = {},
                    onDatePeseeChange = {},
                    onPoidsPeseeChange = {},
                    onAjouterPesee = {},
                )
            }
        }

        composeRule.onNodeWithText("Aucune pesée").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Tendance", substring = true).fetchSemanticsNodes().let {
            assertEquals(0, it.size)
        }
        composeRule.onAllNodesWithContentDescription("Courbe de poids").fetchSemanticsNodes().let {
            assertEquals(0, it.size)
        }
    }

    @Test
    fun saisir_une_Pesée_et_valider_appelle_le_ViewModel_et_l_enregistre() {
        val aujourdhui = LocalDate.of(2026, 12, 30)
        val poidsRepository = FakeDepotPoids()
        val viewModel = ProfileWeightViewModel(
            profilRepository = FakeDepotProfil(),
            poidsRepository = poidsRepository,
            dispatcher = Dispatchers.Unconfined,
            clock = { aujourdhui },
        )

        composeRule.setContent {
            SmashTheme {
                val state by viewModel.state.collectAsState()
                ProfileWeightScreen(
                    state = state,
                    onSexeChange = viewModel::onSexeChange,
                    onAgeChange = viewModel::onAgeChange,
                    onTailleChange = viewModel::onTailleChange,
                    onPoidsChange = viewModel::onPoidsChange,
                    onEcartChange = viewModel::onEcartChange,
                    onActiviteChange = viewModel::onActiviteChange,
                    onSave = viewModel::onSave,
                    onDatePeseeChange = viewModel::onDatePeseeChange,
                    onPoidsPeseeChange = viewModel::onPoidsPeseeChange,
                    onAjouterPesee = viewModel::onAjouterPesee,
                )
            }
        }

        composeRule.onNodeWithText("Poids de la pesée (kg)").performScrollTo().performTextInput("79,5")
        composeRule.onNodeWithText("Ajouter la pesée").performScrollTo().performClick()
        composeRule.waitForIdle()

        val enregistree = poidsRepository.enregistrees.single()
        assertEquals(aujourdhui, enregistree.date)
        assertEquals(79.5, enregistree.poidsKg, 0.0)
        assertTrue(viewModel.state.value.pesees.any { it.poidsKg == 79.5 })
    }

    private class FakeDepotProfil : DepotProfil {
        override fun profil(): Profil? = null

        override fun enregistrerProfil(profil: Profil) = Unit
    }

    private class FakeDepotPoids : DepotPoids {
        val enregistrees = mutableListOf<Pesee>()

        override fun pesees(): List<Pesee> = enregistrees

        override fun enregistrerPesee(pesee: Pesee): Long {
            val id = enregistrees.size + 1L
            enregistrees += pesee.copy(id = id)
            return id
        }
    }
}
