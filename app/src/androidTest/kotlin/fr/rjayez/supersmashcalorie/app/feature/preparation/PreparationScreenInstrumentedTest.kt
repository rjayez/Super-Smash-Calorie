package fr.rjayez.supersmashcalorie.app.feature.preparation

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PreparationScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun l_écran_en_cours_affiche_la_barre_et_le_message() {
        composeRule.setContent {
            SmashTheme { PreparationScreen(state = PreparationState.InProgress, onRetry = {}) }
        }
        composeRule.onNodeWithText("SUPER-SMASH-CALORIE").assertIsDisplayed()
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
        composeRule.onNodeWithText("Préparation de la base d'aliments…").assertIsDisplayed()
    }

    @Test
    fun l_écran_en_échec_affiche_le_message_d_erreur_et_le_bouton_réessayer() {
        var clics = 0
        composeRule.setContent {
            SmashTheme { PreparationScreen(state = PreparationState.Failed, onRetry = { clics++ }) }
        }
        composeRule.onNodeWithText("La préparation a échoué. Appuie sur Réessayer.").assertIsDisplayed()
        composeRule.onNodeWithText("Réessayer").assertIsDisplayed().performClick()
        assertEquals(1, clics)
    }
}
