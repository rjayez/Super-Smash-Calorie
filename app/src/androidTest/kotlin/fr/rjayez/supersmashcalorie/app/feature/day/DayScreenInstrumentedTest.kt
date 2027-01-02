package fr.rjayez.supersmashcalorie.app.feature.day

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import fr.rjayez.supersmashcalorie.domain.Apport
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
        composeRule.onAllNodesWithText("200 kcal").assertCountEquals(2)
        composeRule.onAllNodesWithText("0 kcal").assertCountEquals(3)
        composeRule.onNodeWithText("Banane").assertIsDisplayed()
        composeRule.onAllNodesWithText("200 g · Protéines 20 g · Glucides ? g · Lipides 10 g")
            .assertCountEquals(1)
        composeRule.onNodeWithText("Protéines 20 g · Glucides ? g · Lipides 10 g").assertIsDisplayed()
        composeRule.onAllNodesWithText("Aucune entrée").assertCountEquals(3)
        composeRule.onAllNodesWithText("Protéines 0 g · Glucides 0 g · Lipides 0 g")
            .assertCountEquals(0)
        composeRule.onNodeWithText("Anses. 2025. Ciqual French food composition table")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun toucher_une_entrée_transmet_l_entrée_pour_ouvrir_sa_fiche() {
        var entreeModifiee: Entree? = null
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = listOf(banane)),
                onEditClick = { entreeModifiee = it },
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Banane").performClick()

        composeRule.runOnIdle { assertEquals(banane, entreeModifiee) }
    }

    @Test
    fun le_bouton_plus_d_un_créneau_ouvre_l_ajout_sur_ce_créneau() {
        var creneauChoisi: Creneau? = null
        composeRule.setContent {
            DayScreen(
                state = state(entreesPetitDejeuner = listOf(banane)),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
                onAddClick = { creneauChoisi = it },
            )
        }

        composeRule.onNodeWithContentDescription("Ajouter au créneau Déjeuner").performClick()

        composeRule.runOnIdle { assertEquals(Creneau.DEJEUNER, creneauChoisi) }
    }

    @Test
    fun toucher_l_en_tête_d_un_créneau_le_replie_et_le_déplie() {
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

        composeRule.onNodeWithText("DÉJEUNER").performClick()
        composeRule.onAllNodesWithText("Aucune entrée").assertCountEquals(2)

        composeRule.onNodeWithText("DÉJEUNER").performClick()
        composeRule.onAllNodesWithText("Aucune entrée").assertCountEquals(3)
    }

    @Test
    fun la_fiche_de_modification_saisit_change_le_créneau_et_valide() {
        var saisie: String? = null
        var creneauChoisi: Creneau? = null
        var confirme = false
        var supprime = false
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editEntree = EditEntreeUiState(
                        entree = banane,
                        quantityInput = "200",
                        creneau = Creneau.PETIT_DEJEUNER,
                        apercu = apport(banane),
                    ),
                ),
                onEditClick = {},
                onEditQuantityChange = { saisie = it },
                onEditConfirm = { confirme = true },
                onEditCancel = {},
                onDeleteClick = { supprime = true },
                onEditCreneauChange = { creneauChoisi = it },
            )
        }

        composeRule.onNodeWithText("BANANE").assertIsDisplayed()
        composeRule.onNodeWithText("Aperçu : 200 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Créneau").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("2505")
        // Le clavier décale la fiche pendant son animation : un toucher par coordonnées
        // peut être perdu, donc on déclenche les actions par leur sémantique OnClick.
        composeRule.onNode(hasText("Dîner") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(hasText("Supprimer") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(hasText("Enregistrer") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.runOnIdle {
            assertEquals("2505", saisie)
            assertEquals(Creneau.DINER, creneauChoisi)
            assertEquals(true, supprime)
            assertEquals(true, confirme)
        }
    }

    @Test
    fun la_fiche_de_modification_affiche_l_erreur_de_quantité() {
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editEntree = EditEntreeUiState(
                        entree = banane,
                        quantityInput = "0",
                        quantityError = ErreurQuantite.NON_POSITIVE,
                    ),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("BANANE").assertIsDisplayed()
        composeRule.onNodeWithText("La quantité doit être supérieure à 0.").assertIsDisplayed()
        composeRule.onNodeWithText("Aperçu : ? kcal").assertIsDisplayed()
    }

    @Test
    fun la_fiche_de_modification_propose_la_portion_par_défaut_et_la_recopie_dans_la_quantité() {
        var saisie: String? = null
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editEntree = EditEntreeUiState(
                        entree = banane,
                        quantityInput = "200",
                        creneau = Creneau.PETIT_DEJEUNER,
                        apercu = apport(banane),
                        portion = PortionRaccourciUiState("1 fruit", 120.0, personnelle = false),
                    ),
                ),
                onEditClick = {},
                onEditQuantityChange = { saisie = it },
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Portion proposée : 1 fruit (120 g)").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals("120", saisie) }
    }

    @Test
    fun la_fiche_de_modification_propose_la_portion_personnelle_en_centilitres() {
        val soda = banane.copy(
            id = 2,
            alimentNom = "Soda",
            quantiteG = 330.0,
            kcalPour100g = 42.0,
            unite = Unite.CL,
        )
        var saisie: String? = null
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(soda),
                    editEntree = EditEntreeUiState(
                        entree = soda,
                        quantityInput = "33",
                        creneau = soda.creneau,
                        apercu = apport(soda),
                        portion = PortionRaccourciUiState("ma canette", 330.0, personnelle = true),
                    ),
                ),
                onEditClick = {},
                onEditQuantityChange = { saisie = it },
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Portion personnelle : ma canette (33 cl)")
            .assertIsDisplayed()
            .performClick()
        composeRule.runOnIdle { assertEquals("33", saisie) }
    }

    @Test
    fun la_fiche_de_modification_sans_portion_n_affiche_pas_de_raccourci() {
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editEntree = EditEntreeUiState(
                        entree = banane,
                        quantityInput = "200",
                        creneau = Creneau.PETIT_DEJEUNER,
                        apercu = apport(banane),
                    ),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onAllNodesWithText("Portion", substring = true).assertCountEquals(0)
    }

    @Test
    fun la_confirmation_de_suppression_annule_ou_confirme() {
        var confirme = false
        var annule = false
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editEntree = EditEntreeUiState(
                        entree = banane,
                        quantityInput = "200",
                        creneau = Creneau.PETIT_DEJEUNER,
                        apercu = apport(banane),
                    ),
                    suppressionEntree = banane,
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
                onDeleteConfirm = { confirme = true },
                onDeleteCancel = { annule = true },
            )
        }

        composeRule.onNodeWithText("Supprimer cette entrée ?").assertIsDisplayed()
        composeRule.onNodeWithText("Supprimer").performClick()
        composeRule.onNodeWithText("Annuler").performClick()
        composeRule.runOnIdle {
            assertEquals(true, confirme)
            assertEquals(true, annule)
        }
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
                    editEntree = EditEntreeUiState(
                        entree = soda,
                        quantityInput = "33",
                        creneau = soda.creneau,
                        apercu = apport(soda),
                    ),
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Soda").assertIsDisplayed()
        composeRule.onNodeWithText("SODA").assertIsDisplayed()
        composeRule.onAllNodesWithText("138,6 kcal").assertCountEquals(2)
        composeRule.onNodeWithText("33 cl · Protéines 0 g · Glucides 35 g · Lipides 0 g").assertIsDisplayed()
        composeRule.onNodeWithText("Quantité (cl)").assertIsDisplayed()
    }

    @Test
    fun la_fiche_de_modification_affiche_l_erreur_de_quantité_vide_en_centilitres() {
        val soda = banane.copy(unite = Unite.CL, quantiteG = 330.0)
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(soda),
                    editEntree = EditEntreeUiState(
                        entree = soda,
                        quantityInput = "",
                        quantityError = ErreurQuantite.VIDE,
                    ),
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

        composeRule.onNodeWithText("Consommé : 0 kcal · Objectif : 2120 kcal").assertIsDisplayed()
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

        composeRule.onNodeWithText("Consommé : 0 kcal · Objectif : à définir dans Profil").assertIsDisplayed()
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

    @Test
    fun la_fiche_de_modification_sans_suppression_masque_le_bouton_supprimer_quand_la_confirmation_est_ouverte() {
        composeRule.setContent {
            DayScreen(
                state = state(
                    entreesPetitDejeuner = listOf(banane),
                    editEntree = EditEntreeUiState(
                        entree = banane,
                        quantityInput = "200",
                        creneau = Creneau.PETIT_DEJEUNER,
                        apercu = Apport(200.0, 20.0, null, 10.0),
                    ),
                    suppressionEntree = banane,
                ),
                onEditClick = {},
                onEditQuantityChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onDeleteClick = {},
            )
        }

        composeRule.onNodeWithText("Enregistrer").assertIsDisplayed()
        composeRule.onAllNodesWithText("Supprimer").assertCountEquals(1)
    }

    private fun state(
        entreesPetitDejeuner: List<Entree>,
        editEntree: EditEntreeUiState? = null,
        suppressionEntree: Entree? = null,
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
            editEntree = editEntree,
            suppressionEntree = suppressionEntree,
        )
    }
}
