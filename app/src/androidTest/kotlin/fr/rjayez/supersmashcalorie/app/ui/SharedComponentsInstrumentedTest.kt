package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SharedComponentsInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun le_thème_affiche_une_carte_en_mode_clair_et_en_mode_sombre() {
        var sombre by mutableStateOf(false)
        composeRule.setContent {
            SmashTheme(darkTheme = sombre) {
                SmashCard {
                    Text(if (sombre) "Mode sombre" else "Mode clair")
                }
            }
        }
        composeRule.onNodeWithText("Mode clair").assertIsDisplayed()

        composeRule.runOnIdle { sombre = true }
        composeRule.onNodeWithText("Mode sombre").assertIsDisplayed()
    }

    @Test
    fun l_état_vide_affiche_son_titre() {
        composeRule.setContent {
            SmashTheme { EmptyScreen(titleRes = R.string.screen_profile_weight) }
        }
        composeRule.onNodeWithText("Profil et poids").assertIsDisplayed()
    }

    @Test
    fun un_message_d_erreur_affiche_le_texte() {
        composeRule.setContent {
            SmashTheme { ErrorMessage(messageRes = R.string.quantity_error_not_positive) }
        }
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.").assertIsDisplayed()
    }

    @Test
    fun un_champ_de_quantité_en_erreur_porte_le_message_d_erreur() {
        composeRule.setContent {
            SmashTheme {
                QuantityField(
                    value = "0",
                    onValueChange = {},
                    error = ErreurQuantite.NON_POSITIVE,
                )
            }
        }
        composeRule.onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.Error,
                "La quantité doit être supérieure à 0.",
            ),
        )
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun la_ligne_d_entrée_affiche_les_valeurs_et_déclenche_les_actions() {
        val entree = Entree(
            id = 1,
            jour = LocalDate.of(2026, 12, 29),
            creneau = Creneau.PETIT_DEJEUNER,
            alimentId = "ciqual:13005",
            alimentNom = "Banane",
            quantiteG = 200.0,
            kcalPour100g = 100.0,
            proteinesPour100g = 10.0,
            glucidesPour100g = null,
            lipidesPour100g = 5.0,
        )
        var modifiee = false
        var supprimee = false
        composeRule.setContent {
            SmashTheme {
                EntreeRow(
                    entree = entree,
                    apport = Apport(200.0, 20.0, null, 10.0),
                    onEditClick = { modifiee = true },
                    onDeleteClick = { supprimee = true },
                )
            }
        }
        composeRule.onNodeWithText("Banane").assertIsDisplayed()
        composeRule.onNodeWithText("200 g · 200 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Protéines 20 g · Glucides ? g · Lipides 10 g").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Actions de l'entrée").performClick()
        composeRule.onNodeWithText("Modifier").performClick()
        composeRule.onNodeWithContentDescription("Actions de l'entrée").performClick()
        composeRule.onNodeWithText("Supprimer").performClick()
        composeRule.runOnIdle {
            assertEquals(true, modifiee)
            assertEquals(true, supprimee)
        }
    }

    @Test
    fun la_ligne_d_entrée_en_centilitres_affiche_la_quantité_en_cl() {
        val soda = Entree(
            id = 2,
            jour = LocalDate.of(2026, 12, 29),
            creneau = Creneau.COLLATION,
            alimentId = "off:5449000000996",
            alimentNom = "Soda",
            quantiteG = 330.0,
            kcalPour100g = 42.0,
            proteinesPour100g = 0.0,
            glucidesPour100g = 10.6,
            lipidesPour100g = 0.0,
            unite = Unite.CL,
        )
        composeRule.setContent {
            SmashTheme {
                EntreeRow(
                    entree = soda,
                    apport = Apport(138.6, 0.0, 34.98, 0.0),
                    onEditClick = {},
                    onDeleteClick = {},
                )
            }
        }
        composeRule.onNodeWithText("33 cl · 138,6 kcal").assertIsDisplayed()
    }

    @Test
    fun les_cibles_tactiles_des_actions_et_des_lignes_font_au_moins_48_dp() {
        val entree = Entree(
            id = 1,
            jour = LocalDate.of(2026, 12, 29),
            creneau = Creneau.PETIT_DEJEUNER,
            alimentId = "ciqual:13005",
            alimentNom = "Banane",
            quantiteG = 200.0,
            kcalPour100g = 100.0,
            proteinesPour100g = 10.0,
            glucidesPour100g = null,
            lipidesPour100g = 5.0,
        )
        val yaourt = Aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            nomNormalise = "yaourt nature",
            marque = null,
            codeBarres = null,
            categorie = null,
            kcal = 50.0,
            proteines = null,
            glucides = null,
            lipides = null,
        )
        composeRule.setContent {
            SmashTheme {
                Column {
                    AlimentResultRow(aliment = yaourt, onClick = {})
                    EntreeRow(
                        entree = entree,
                        apport = Apport(200.0, 20.0, null, 10.0),
                        onEditClick = {},
                        onDeleteClick = {},
                    )
                }
            }
        }
        composeRule.onNode(hasText("Yaourt nature") and hasClickAction())
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithContentDescription("Actions de l'entrée")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNode(hasText("Modifier") and hasClickAction())
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNode(hasText("Supprimer") and hasClickAction())
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun les_boutons_ont_une_cible_tactile_d_au_moins_48_dp() {
        composeRule.setContent {
            SmashTheme {
                Column {
                    SmashButton(onClick = {}) { Text("Ajouter") }
                    SmashTextButton(onClick = {}) { Text("Annuler") }
                }
            }
        }
        composeRule.onNode(hasText("Ajouter") and hasClickAction())
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNode(hasText("Annuler") and hasClickAction())
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun la_barre_de_progression_est_bornée_entre_0_et_1() {
        composeRule.setContent {
            SmashTheme { SmashProgressBar(progress = 1.5f) }
        }
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo(1f, 0f..1f))
    }

    @Test
    fun la_barre_de_progression_indéterminée_existe() {
        composeRule.setContent {
            SmashTheme { SmashProgressBar(progress = null) }
        }
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
    }

    @Test
    fun le_dialog_plein_écran_affiche_son_titre_son_contenu_et_ses_actions() {
        var valide = false
        composeRule.setContent {
            SmashTheme {
                SmashFullScreenDialog(
                    title = "Nouvelle combinaison",
                    onDismiss = {},
                    actions = {
                        SmashTextButton(onClick = { valide = true }) { Text("Valider") }
                    },
                ) {
                    Text("Nom")
                }
            }
        }
        composeRule.onNodeWithText("Nouvelle combinaison").assertIsDisplayed()
        composeRule.onNodeWithText("Nom").assertIsDisplayed()
        composeRule.onNodeWithText("Valider").performClick()
        composeRule.runOnIdle { assertEquals(true, valide) }
    }
}
