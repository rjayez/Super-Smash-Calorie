package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.app.ui.SmashApp
import fr.rjayez.supersmashcalorie.app.ui.theme.SectionAccent
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.PropositionAjustement
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import fr.rjayez.supersmashcalorie.domain.SensAjustement
import fr.rjayez.supersmashcalorie.domain.Sexe
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PropositionAjustementUiInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val baisse = PropositionAjustement(
        sens = SensAjustement.BAISSER_OBJECTIF,
        tendance = 0.0,
        nouvelEcart = 350.0,
        objectifActuel = 2120,
        nouvelObjectif = 2020,
    )
    private val hausse = baisse.copy(
        sens = SensAjustement.AUGMENTER_OBJECTIF,
        tendance = -0.75,
        nouvelEcart = 150.0,
        nouvelObjectif = 2220,
    )

    @Test
    fun la_carte_de_proposition_affiche_la_cause_le_nouvel_écart_et_l_objectif() {
        var accepte = 0
        var refuse = 0
        composeRule.setContent {
            SmashTheme(accent = SectionAccent.VIOLET) {
                PropositionAjustementCard(
                    proposition = baisse,
                    onAccepter = { accepte += 1 },
                    onRefuser = { refuse += 1 },
                )
            }
        }

        composeRule.onNodeWithText("Ta perte est plus lente que prévu").assertIsDisplayed()
        composeRule.onNodeWithText("100 kcal de moins par jour").assertIsDisplayed()
        composeRule.onNodeWithText("2120 kcal → 2020 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Accepter").performClick()
        composeRule.onNodeWithText("Refuser").performClick()

        assertEquals(1, accepte)
        assertEquals(1, refuse)
    }

    @Test
    fun la_popup_de_proposition_affiche_les_trois_actions() {
        var accepte = 0
        var refuse = 0
        var plusTard = 0
        composeRule.setContent {
            SmashTheme(accent = SectionAccent.VIOLET) {
                PropositionAjustementPopup(
                    proposition = hausse,
                    onAccepter = { accepte += 1 },
                    onRefuser = { refuse += 1 },
                    onPlusTard = { plusTard += 1 },
                )
            }
        }

        composeRule.onNodeWithText("Ajustement de l'objectif").assertIsDisplayed()
        composeRule.onNodeWithText("Ta perte est plus rapide que prévu").assertIsDisplayed()
        composeRule.onNodeWithText("100 kcal de plus par jour").assertIsDisplayed()
        composeRule.onNodeWithText("2120 kcal → 2220 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Accepter").performClick()
        composeRule.onNodeWithText("Refuser").performClick()
        composeRule.onNodeWithText("Plus tard").performClick()

        assertEquals(1, accepte)
        assertEquals(1, refuse)
        assertEquals(1, plusTard)
    }

    @Test
    fun l_écran_Profil_affiche_la_carte_de_proposition_en_attente() {
        var accepte = 0
        var refuse = 0
        composeRule.setContent {
            SmashTheme(accent = SectionAccent.VIOLET) {
                ProfileWeightScreen(
                    state = ProfileUiState(
                        proposition = baisse,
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
                    onAccepterProposition = { accepte += 1 },
                    onRefuserProposition = { refuse += 1 },
                )
            }
        }

        composeRule.onNodeWithText("2120 kcal → 2020 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Accepter").performClick()
        composeRule.onNodeWithText("Refuser").performClick()

        assertEquals(1, accepte)
        assertEquals(1, refuse)
    }

    @Test
    fun la_proposition_s_affiche_au_lancement_et_reste_dans_le_Profil_après_plus_tard() {
        val aujourdhui = LocalDate.of(2026, 12, 30)
        val homme = Profil(
            sexe = Sexe.HOMME,
            age = 35,
            tailleCm = 175.0,
            poidsKg = 80.0,
            activite = NiveauActivite.LEGERE,
        )
        val pesees = listOf(
            Pesee(id = 1, date = aujourdhui.minusDays(14), poidsKg = 80.0),
            Pesee(id = 2, date = aujourdhui.minusDays(7), poidsKg = 80.0),
            Pesee(id = 3, date = aujourdhui, poidsKg = 80.0),
        )
        val profilRepository = FakeProfilRepository(homme)
        val poidsRepository = FakePoidsRepository(pesees)
        val journalRepository = FakeJournalRepository()
        val alimentRepository = FakeAlimentRepository()
        val clock = { LocalDateTime.of(2026, 12, 30, 12, 0) }
        val addViewModel = AddViewModel(
            alimentRepository = alimentRepository,
            journalRepository = journalRepository,
            dispatcher = Dispatchers.Unconfined,
            clock = clock,
            scanner = ScannerCodeBarres { null },
        )
        val dayViewModel = DayViewModel(
            journalRepository,
            profilRepository,
            alimentRepository,
            Dispatchers.Unconfined,
            clock,
        )
        val savedMealsViewModel = SavedMealsViewModel(
            journalRepository,
            alimentRepository,
            Dispatchers.Unconfined,
            clock,
        )
        val recipesViewModel = RecipesViewModel(
            journalRepository,
            alimentRepository,
            Dispatchers.Unconfined,
            clock,
        )
        val profileWeightViewModel = ProfileWeightViewModel(
            profilRepository = profilRepository,
            poidsRepository = poidsRepository,
            dispatcher = Dispatchers.Unconfined,
            clock = { aujourdhui },
        )
        composeRule.setContent {
            SmashApp(
                addViewModel = addViewModel,
                dayViewModel = dayViewModel,
                savedMealsViewModel = savedMealsViewModel,
                recipesViewModel = recipesViewModel,
                profileWeightViewModel = profileWeightViewModel,
            )
        }

        composeRule.onNodeWithText("Ta perte est plus lente que prévu").assertIsDisplayed()
        composeRule.onNodeWithText("Plus tard").performClick()
        composeRule.onNodeWithText("PROFIL").performClick()
        composeRule.onNodeWithText("2120 kcal → 2020 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Accepter").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("2020 kcal par jour").assertIsDisplayed()
        assertEquals(350.0, profilRepository.enregistres.single().ecart, 0.0)
    }

    private class FakeAlimentRepository : DepotAliments {
        override fun trouverParId(id: String): Aliment? = null

        override fun trouverParCodeBarres(code: String): Aliment? = null

        override fun rechercher(requete: String): List<Aliment> = emptyList()

        override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

        override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
    }

    private class FakeJournalRepository : DepotJournal {
        override fun entreesDuJour(jour: LocalDate): List<Entree> = emptyList()

        override fun toutesLesEntrees(): List<Entree> = emptyList()

        override fun enregistrerEntree(entree: Entree): Long = 0L

        override fun enregistrerEntrees(entrees: List<Entree>) = Unit

        override fun modifierEntree(entree: Entree) = Unit

        override fun supprimerEntree(id: Long) = Unit

        override fun combinaisons(): List<Combinaison> = emptyList()

        override fun enregistrerCombinaison(combinaison: Combinaison): Long = 0L

        override fun modifierCombinaison(combinaison: Combinaison) = Unit

        override fun supprimerCombinaison(id: Long) = Unit

        override fun recettes(): List<Recette> = emptyList()

        override fun enregistrerRecette(recette: Recette): Long = 0L

        override fun modifierRecette(recette: Recette) = Unit

        override fun supprimerRecette(id: Long) = Unit
    }

    private class FakeProfilRepository(private var courant: Profil? = null) : DepotProfil {
        val enregistres = mutableListOf<Profil>()

        override fun profil(): Profil? = courant

        override fun enregistrerProfil(profil: Profil) {
            enregistres += profil
            courant = profil
        }
    }

    private class FakePoidsRepository(initial: List<Pesee> = emptyList()) : DepotPoids {
        private var stockees = initial.toList()

        override fun pesees(): List<Pesee> = stockees

        override fun enregistrerPesee(pesee: Pesee): Long {
            val id = (stockees.maxOfOrNull { it.id } ?: 0L) + 1L
            stockees = stockees + pesee.copy(id = id)
            return id
        }
    }
}
