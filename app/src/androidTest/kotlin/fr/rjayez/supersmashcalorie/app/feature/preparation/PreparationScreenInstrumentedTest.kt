package fr.rjayez.supersmashcalorie.app.feature.preparation

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import org.junit.Rule
import org.junit.Test

class PreparationScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun l_écran_en_cours_affiche_la_barre_et_le_message() {
        composeRule.setContent {
            SmashTheme { PreparationScreen(state = PreparationState.InProgress) }
        }
        composeRule.onNodeWithText("Préparation").assertIsDisplayed()
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
        composeRule.onNodeWithText("Préparation de la base d'aliments…").assertIsDisplayed()
    }

    @Test
    fun l_écran_en_échec_affiche_le_message_d_erreur() {
        composeRule.setContent {
            SmashTheme { PreparationScreen(state = PreparationState.Failed) }
        }
        composeRule.onNodeWithText("La préparation a échoué. Relance l'application.").assertIsDisplayed()
    }
}
