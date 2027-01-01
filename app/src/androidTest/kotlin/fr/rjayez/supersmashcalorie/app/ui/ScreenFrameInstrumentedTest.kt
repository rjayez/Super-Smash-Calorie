package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ScreenFrameInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun le_cadre_affiche_le_titre_de_l_écran_et_son_contenu() {
        composeRule.setContent {
            SmashTheme {
                SmashScreenFrame(titleRes = R.string.screen_day) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        Text("Contenu de l'écran")
                    }
                }
            }
        }
        composeRule.onNodeWithText("JOUR").assertIsDisplayed()
        composeRule.onNodeWithText("Contenu de l'écran").assertIsDisplayed()
    }

    @Test
    fun la_barre_de_navigation_affiche_les_quatre_onglets_et_le_plus_sans_troncature() {
        composeRule.setContent {
            SmashTheme {
                SmashNavigationBar(destination = AppDestination.DAY, onDestinationChange = {})
            }
        }
        listOf("JOUR", "REPAS", "RECETTES", "PROFIL").forEach { label ->
            composeRule.onNodeWithText(label).assertIsDisplayed()
        }
        composeRule.onNodeWithContentDescription("Ajouter").assertIsDisplayed()
    }

    @Test
    fun cliquer_sur_un_onglet_change_l_onglet_actif() {
        var destination by mutableStateOf(AppDestination.DAY)
        composeRule.setContent {
            SmashTheme {
                SmashNavigationBar(
                    destination = destination,
                    onDestinationChange = { destination = it },
                )
            }
        }
        composeRule.onNodeWithText("JOUR").assertIsSelected()
        composeRule.onNodeWithText("RECETTES").assertIsNotSelected().performClick()
        composeRule.runOnIdle { assertEquals(AppDestination.RECIPES, destination) }
        composeRule.onNodeWithText("RECETTES").assertIsSelected()
        composeRule.onNodeWithText("JOUR").assertIsNotSelected()
    }

    @Test
    fun les_libellés_des_onglets_restent_complets_avec_une_grande_police() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 2f),
            ) {
                SmashTheme {
                    SmashNavigationBar(destination = AppDestination.DAY, onDestinationChange = {})
                }
            }
        }
        listOf("JOUR", "REPAS", "RECETTES", "PROFIL").forEach { label ->
            val layout = mutableListOf<TextLayoutResult>()
            composeRule.onNodeWithText(label, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layout) }
            assertTrue("Aucun résultat de mise en page pour $label", layout.isNotEmpty())
            val result = layout.first()
            val largeurMax = result.layoutInput.constraints.maxWidth.toFloat()
            assertTrue(
                "Le libellé $label est sur plusieurs lignes",
                result.lineCount == 1,
            )
            assertTrue(
                "Le libellé $label déborde en largeur (${result.getLineRight(0)} > $largeurMax)",
                result.getLineRight(0) <= largeurMax + 0.5f,
            )
        }
    }

    @Test
    fun le_cadre_affiche_un_retour_d_action() {
        composeRule.setContent {
            SmashTheme {
                SmashScreenFrame(
                    titleRes = R.string.screen_day,
                    feedback = ActionFeedback.ENTREE_MODIFIEE,
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {}
                }
            }
        }
        composeRule.onNodeWithText("Entrée modifiée.").assertIsDisplayed()
    }

    @Test
    fun le_cadre_affiche_un_bandeau_avec_action_et_déclenche_l_action() {
        var actionDeclenchee = false
        composeRule.setContent {
            SmashTheme {
                SmashScreenFrame(
                    titleRes = null,
                    feedbackMessage = "Ajouté au Déjeuner",
                    feedbackActionRes = R.string.feedback_view_day,
                    onFeedbackAction = { actionDeclenchee = true },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {}
                }
            }
        }
        composeRule.onNodeWithText("Ajouté au Déjeuner").assertIsDisplayed()
        composeRule.onNodeWithText("Voir le Jour").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertTrue(actionDeclenchee) }
    }

    @Test
    fun un_nouveau_retour_relance_le_bandeau_avec_le_même_message() {
        var feedbackKey by mutableStateOf(1)
        composeRule.setContent {
            SmashTheme {
                SmashScreenFrame(
                    titleRes = null,
                    feedbackMessage = "Ajouté au Déjeuner",
                    feedbackActionRes = R.string.feedback_view_day,
                    feedbackKey = feedbackKey,
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {}
                }
            }
        }
        composeRule.onNodeWithText("Voir le Jour").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { feedbackKey = 2 }
        composeRule.onNodeWithText("Voir le Jour").assertIsDisplayed()
    }

    @Test
    fun les_cibles_tactiles_des_onglets_font_au_moins_48_dp() {
        composeRule.setContent {
            SmashTheme {
                SmashNavigationBar(destination = AppDestination.DAY, onDestinationChange = {})
            }
        }
        listOf("JOUR", "REPAS", "RECETTES", "PROFIL").forEach { label ->
            composeRule.onNode(hasText(label) and hasClickAction())
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
        composeRule.onNodeWithContentDescription("Ajouter")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
    }
}
