package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import fr.rjayez.supersmashcalorie.domain.Source
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SmashAppInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun grantCameraPermission() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.executeShellCommand(
            "pm grant ${instrumentation.targetContext.packageName} android.permission.CAMERA",
        ).close()
    }

    @Test
    fun le_jour_donne_acces_a_la_recherche_au_scan_aux_repas_et_aux_recettes() {
        val journal = FakeJournalRepository()
        val aliments = FakeAlimentRepository()
        val profil = FakeProfilRepository()
        val poids = FakePoidsRepository()
        val clock = { LocalDateTime.of(2026, 12, 29, 12, 0) }
        val addViewModel = AddViewModel(
            alimentRepository = aliments,
            journalRepository = journal,
            dispatcher = Dispatchers.Unconfined,
            clock = clock,
            scanner = ScannerCodeBarres { null },
        )
        val dayViewModel = DayViewModel(journal, profil, aliments, Dispatchers.Unconfined, clock)
        val savedMealsViewModel = SavedMealsViewModel(journal, aliments, Dispatchers.Unconfined, clock)
        val recipesViewModel = RecipesViewModel(journal, aliments, Dispatchers.Unconfined, clock)
        val profileWeightViewModel = ProfileWeightViewModel(
            profilRepository = profil,
            poidsRepository = poids,
            dispatcher = Dispatchers.Unconfined,
            clock = { LocalDate.of(2026, 12, 29) },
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
        composeRule.onNodeWithText("Reste").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Ajouter").performClick()
        composeRule.onNodeWithText("Rechercher un aliment").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Retour").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Reste").assertIsDisplayed()

        composeRule.onNode(onglet("Repas")).performClick()
        composeRule.onNodeWithText("Aucune combinaison").assertIsDisplayed()
        composeRule.onNode(onglet("Recettes")).performClick()
        composeRule.onNodeWithText("Aucune recette").assertIsDisplayed()
        composeRule.onNode(onglet("Jour")).performClick()
        composeRule.onNodeWithText("Reste").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Scanner un code-barres").performClick()
        composeRule.onNodeWithText(
            "IMPOSSIBLE DE LIRE UN CODE-BARRES. RÉESSAIE OU SAISIS LE CODE.",
        ).assertIsDisplayed()
    }

    // En portrait l'onglet porte son libellé visible, en paysage il n'a que sa description TalkBack.
    private fun onglet(label: String) =
        hasText(label, ignoreCase = true) or hasContentDescription(label)

    private class FakeAlimentRepository(
        private val aliments: List<Aliment> = emptyList(),
    ) : DepotAliments {
        override fun trouverParId(id: String): Aliment? = aliments.firstOrNull { it.id == id }

        override fun trouverParCodeBarres(code: String): Aliment? =
            aliments.firstOrNull { it.codeBarres == code }

        override fun rechercher(requete: String): List<Aliment> =
            aliments.filter { it.nomNormalise.contains(requete.lowercase()) }

        override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

        override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
    }

    private class FakeJournalRepository : DepotJournal {
        val enregistrees = mutableListOf<Entree>()
        private var nextId = 1L

        override fun entreesDuJour(jour: LocalDate): List<Entree> =
            enregistrees.filter { it.jour == jour }

        override fun toutesLesEntrees(): List<Entree> = enregistrees.toList()

        override fun enregistrerEntree(entree: Entree): Long {
            val id = nextId++
            enregistrees += entree.copy(id = id)
            return id
        }

        override fun enregistrerEntrees(entrees: List<Entree>) {
            entrees.forEach { enregistrerEntree(it) }
        }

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

    @Test
    fun ajouter_un_aliment_depuis_la_carte_du_jour_l_enregistre_dans_son_créneau() {
        val yaourt = Aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            nomNormalise = "yaourt nature",
            marque = null,
            codeBarres = null,
            categorie = null,
            kcal = 50.0,
            proteines = 4.0,
            glucides = 5.0,
            lipides = 2.0,
        )
        val journal = FakeJournalRepository()
        val aliments = FakeAlimentRepository(listOf(yaourt))
        val profil = FakeProfilRepository()
        val poids = FakePoidsRepository()
        val clock = { LocalDateTime.of(2026, 12, 29, 12, 0) }
        val addViewModel = AddViewModel(
            alimentRepository = aliments,
            journalRepository = journal,
            dispatcher = Dispatchers.Unconfined,
            clock = clock,
            scanner = ScannerCodeBarres { null },
        )
        val dayViewModel = DayViewModel(journal, profil, aliments, Dispatchers.Unconfined, clock)
        val savedMealsViewModel = SavedMealsViewModel(journal, aliments, Dispatchers.Unconfined, clock)
        val recipesViewModel = RecipesViewModel(journal, aliments, Dispatchers.Unconfined, clock)
        val profileWeightViewModel = ProfileWeightViewModel(
            profilRepository = profil,
            poidsRepository = poids,
            dispatcher = Dispatchers.Unconfined,
            clock = { LocalDate.of(2026, 12, 29) },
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

        composeRule.onNodeWithContentDescription("Ajouter au créneau Déjeuner")
            .performScrollTo()
            .performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("yaourt")
        composeRule.onNodeWithText("Yaourt nature").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Quantité (g)")
            .performScrollTo()
            .performTextInput("150")
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            val entree = journal.enregistrees.single()
            assertEquals(Creneau.DEJEUNER, entree.creneau)
            assertEquals(LocalDate.of(2026, 12, 29), entree.jour)
            assertEquals("Yaourt nature", entree.alimentNom)
            assertEquals(150.0, entree.quantiteG, 0.0)
        }

        composeRule.onNodeWithText("Voir le Jour").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Yaourt nature").performScrollTo().assertIsDisplayed()
    }

    private class FakeProfilRepository : DepotProfil {
        override fun profil(): Profil? = null

        override fun enregistrerProfil(profil: Profil) = Unit
    }

    private class FakePoidsRepository : DepotPoids {
        override fun pesees(): List<Pesee> = emptyList()

        override fun enregistrerPesee(pesee: Pesee): Long = 0L
    }
}
