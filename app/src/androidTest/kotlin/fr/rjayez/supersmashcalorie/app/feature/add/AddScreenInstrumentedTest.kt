package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.PortionParDefaut
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AddScreenInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun l_écran_affiche_nom_source_marque_si_produit_et_kcal_pour_100_g() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = null,
        )
        val tartiner = aliment(
            id = "off:1",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Pâte à tartiner",
            marque = "Ferrero",
            kcal = 539.0,
        )
        val autreProduit = aliment(
            id = "off:2",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Compote sans sucre",
            marque = "   ",
            kcal = 50.5,
        )

        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = "yaourt", results = listOf(yaourt, tartiner, autreProduit)),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Yaourt nature").assertIsDisplayed()
        composeRule.onNodeWithText("Ciqual").assertIsDisplayed()
        composeRule.onNodeWithText("? kcal pour 100 g").assertIsDisplayed()
        composeRule.onNodeWithText("Pâte à tartiner").assertIsDisplayed()
        composeRule.onNodeWithText("Open Food Facts · Ferrero").assertIsDisplayed()
        composeRule.onNodeWithText("539 kcal pour 100 g").assertIsDisplayed()
        composeRule.onNodeWithText("Compote sans sucre").assertIsDisplayed()
        composeRule.onAllNodesWithText("Open Food Facts").assertCountEquals(1)
        composeRule.onNodeWithText("50,5 kcal pour 100 g").assertIsDisplayed()
    }

    @Test
    fun saisir_dans_le_champ_transmet_la_requête() {
        val requete = mutableStateOf("")

        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = requete.value),
                onQueryChange = { requete.value = it },
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("yaourt")
        composeRule.runOnIdle {
            assertEquals("yaourt", requete.value)
        }
    }

    @Test
    fun le_champ_de_recherche_est_actif_à_l_ouverture() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNode(hasSetTextAction()).assertIsFocused()
    }

    @Test
    fun une_recherche_sans_résultat_affiche_aucun_aliment_trouvé() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = "introuvable"),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Aucun aliment trouvé").assertIsDisplayed()
        composeRule.onAllNodesWithText("Cherche un aliment ou scanne un code-barres").assertCountEquals(0)
    }

    @Test
    fun une_recherche_en_cours_n_affiche_pas_aucun_aliment_trouvé() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = "introuvable", searchInProgress = true),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Recherche en cours…").assertIsDisplayed()
        composeRule.onAllNodesWithText("Aucun aliment trouvé").assertCountEquals(0)
    }

    @Test
    fun une_recherche_en_cours_garde_les_résultats_précédents() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = 50.0,
        )

        composeRule.setContent {
            AddScreen(
                state = AddUiState(query = "yaour", results = listOf(yaourt), searchInProgress = true),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Yaourt nature").assertIsDisplayed()
        composeRule.onAllNodesWithText("Recherche en cours…").assertCountEquals(0)
        composeRule.onAllNodesWithText("Aucun aliment trouvé").assertCountEquals(0)
    }

    @Test
    fun une_liste_vide_n_affiche_aucun_résultat() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    @Test
    fun champ_vide_avec_historique_affiche_les_sections_récents_et_fréquents() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = 50.0,
        )
        val tartiner = aliment(
            id = "off:1",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Pâte à tartiner",
            marque = "Ferrero",
            kcal = 539.0,
        )
        var ouvert: Aliment? = null

        composeRule.setContent {
            AddScreen(
                state = AddUiState(recents = listOf(yaourt), frequents = listOf(tartiner)),
                onQueryChange = {},
                onAlimentClick = { ouvert = it },
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Récents").assertIsDisplayed()
        composeRule.onNodeWithText("Fréquents").assertIsDisplayed()
        composeRule.onNodeWithText("Yaourt nature").assertIsDisplayed()
        composeRule.onNodeWithText("Pâte à tartiner").assertIsDisplayed()
        composeRule.onNodeWithText("Yaourt nature").performClick()
        composeRule.runOnIdle { assertEquals(yaourt, ouvert) }
    }

    @Test
    fun champ_vide_sans_historique_affiche_l_aide() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Cherche un aliment ou scanne un code-barres").assertIsDisplayed()
        composeRule.onAllNodesWithText("Récents").assertCountEquals(0)
        composeRule.onAllNodesWithText("Fréquents").assertCountEquals(0)
    }

    @Test
    fun saisir_du_texte_remplace_les_sections_par_les_résultats() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = 50.0,
        )
        val banane = aliment(
            id = "ciqual:2",
            source = Source.CIQUAL,
            nom = "Banane",
            marque = null,
            kcal = 89.0,
        )

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    query = "yaourt",
                    results = listOf(yaourt),
                    recents = listOf(banane),
                    frequents = listOf(banane),
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Yaourt nature").assertIsDisplayed()
        composeRule.onAllNodesWithText("Récents").assertCountEquals(0)
        composeRule.onAllNodesWithText("Fréquents").assertCountEquals(0)
        composeRule.onAllNodesWithText("Banane").assertCountEquals(0)
    }

    @Test
    fun la_fiche_d_un_aliment_liquide_propose_les_centilitres_par_défaut() {
        val eau = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Eau",
            marque = null,
            kcal = 0.0,
        ).copy(liquide = true)
        var confirme = false

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    selectedAliment = eau,
                    selectedCreneau = Creneau.COLLATION,
                    selectedUnite = Unite.CL,
                    quantityInput = "33",
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = { confirme = true },
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Unité").assertIsDisplayed()
        composeRule.onNodeWithText("cl").assertIsDisplayed()
        composeRule.onNodeWithText("g").assertIsDisplayed()
        composeRule.onNodeWithText("Quantité (cl)").assertIsDisplayed()
        composeRule.onNode(hasText("Collation") and hasClickAction())
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.runOnIdle { assertEquals(true, confirme) }
    }

    @Test
    fun ajouter_une_boisson_en_centilitres_enregistre_une_entrée_en_cl() {
        val soda = aliment(
            id = "off:5449000000996",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Soda au cola",
            marque = "Marque",
            kcal = 42.0,
        ).copy(liquide = true)
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(
            alimentRepository = FakeAlimentRepository(listOf(soda)),
            journalRepository = journal,
            dispatcher = Dispatchers.Unconfined,
        )

        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            AddScreen(
                state = state,
                onQueryChange = viewModel::onQueryChange,
                onAlimentClick = viewModel::onAlimentClick,
                onCreneauChange = viewModel::onCreneauChange,
                onUniteChange = viewModel::onUniteChange,
                onQuantityChange = viewModel::onQuantityChange,
                onConfirmAdd = viewModel::onConfirmAdd,
                onCancelAdd = viewModel::onCancelAdd,
            )
        }
        composeRule.runOnUiThread { viewModel.onAlimentClick(soda) }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Quantité (cl)").assertIsDisplayed()
        composeRule.onNodeWithText("g").performClick()
        composeRule.onNodeWithText("cl").performClick()
        composeRule.onNodeWithText("Collation").performScrollTo().performClick()
        composeRule.onNodeWithText("Quantité (cl)").performScrollTo().performTextInput("33")
        composeRule.onNodeWithText("Ajouter").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            val entree = journal.enregistrees.single()
            assertEquals(Unite.CL, entree.unite)
            assertEquals(330.0, entree.quantiteG, 0.0)
            assertEquals(Creneau.COLLATION, entree.creneau)
            assertNull(viewModel.state.value.selectedAliment)
        }
    }

    @Test
    fun la_fiche_d_un_aliment_solide_ne_propose_pas_d_unité() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = 50.0,
        )

        composeRule.setContent {
            AddScreen(
                state = AddUiState(selectedAliment = yaourt),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Quantité (g)").assertIsDisplayed()
        composeRule.onAllNodesWithText("Unité").assertCountEquals(0)
        composeRule.onAllNodesWithText("Portion proposée", substring = true).assertCountEquals(0)
    }

    @Test
    fun la_fiche_d_un_aliment_propose_la_portion_personnelle_et_transmet_son_enregistrement() {
        val pates = aliment(
            id = "ciqual:9811",
            source = Source.CIQUAL,
            nom = "Pâtes cuites",
            marque = null,
            kcal = 167.0,
        ).copy(categorie = "pâtes, riz et céréales")
        var enregistre = false

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    selectedAliment = pates,
                    portionParDefaut = PortionParDefaut("1 bol", 250.0),
                    portionPersonnelle = PortionPersonnelle(pates.id, "mon bol de pâtes", 280.0),
                    quantityInput = "280",
                    portionSaved = true,
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
                onSavePortionPersonnelle = { enregistre = true },
            )
        }

        composeRule.onNodeWithText("Portion personnelle : mon bol de pâtes (280 g)")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onAllNodesWithText("Portion proposée", substring = true).assertCountEquals(0)
        composeRule.onNodeWithText("Nom de la portion").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Portion personnelle enregistrée.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Enregistrer la portion").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(true, enregistre) }
    }

    @Test
    fun la_fiche_d_un_aliment_liquide_affiche_la_portion_personnelle_en_centilitres() {
        val soda = aliment(
            id = "off:5449000000996",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Soda au cola",
            marque = "Marque",
            kcal = 42.0,
        ).copy(liquide = true)

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    selectedAliment = soda,
                    selectedUnite = Unite.CL,
                    portionPersonnelle = PortionPersonnelle(soda.id, "ma canette", 330.0),
                    quantityInput = "33",
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Quantité (cl)").assertIsDisplayed()
        composeRule.onNodeWithText("Portion personnelle : ma canette (33 cl)")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun la_fiche_d_un_aliment_liquide_affiche_la_portion_par_défaut_en_centilitres() {
        val soda = aliment(
            id = "off:5449000000996",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Soda au cola",
            marque = "Marque",
            kcal = 42.0,
        ).copy(liquide = true)

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    selectedAliment = soda,
                    selectedUnite = Unite.CL,
                    portionParDefaut = PortionParDefaut("1 verre", 200.0),
                    quantityInput = "20",
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Quantité (cl)").assertIsDisplayed()
        composeRule.onNodeWithText("Portion proposée : 1 verre (20 cl)")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun la_fiche_d_un_aliment_affiche_sa_portion_par_défaut() {
        val pates = aliment(
            id = "ciqual:9811",
            source = Source.CIQUAL,
            nom = "Pâtes cuites",
            marque = null,
            kcal = 167.0,
        ).copy(categorie = "pâtes, riz et céréales")

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    selectedAliment = pates,
                    portionParDefaut = PortionParDefaut("1 bol", 250.0),
                    quantityInput = "250",
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Portion proposée : 1 bol (250 g)")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("250").assertIsDisplayed()
    }

    @Test
    fun une_erreur_de_quantité_s_affiche_sous_le_champ() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = 50.0,
        )

        composeRule.setContent {
            AddScreen(
                state = AddUiState(
                    selectedAliment = yaourt,
                    quantityInput = "abc",
                    quantityError = ErreurQuantite.NON_NUMERIQUE,
                ),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("Quantité (g)").assertIsDisplayed()
        composeRule.onNodeWithText("La quantité doit être un nombre.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun l_aperçu_est_recalculé_à_chaque_frappe() {
        val yaourt = aliment(
            id = "ciqual:1",
            source = Source.CIQUAL,
            nom = "Yaourt nature",
            marque = null,
            kcal = 50.0,
        ).copy(proteines = 4.0, glucides = 5.0, lipides = 2.0)
        val viewModel = AddViewModel(
            alimentRepository = FakeAlimentRepository(listOf(yaourt)),
            journalRepository = FakeJournalRepository(),
            dispatcher = Dispatchers.Unconfined,
        )

        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            AddScreen(
                state = state,
                onQueryChange = viewModel::onQueryChange,
                onAlimentClick = viewModel::onAlimentClick,
                onCreneauChange = viewModel::onCreneauChange,
                onUniteChange = viewModel::onUniteChange,
                onQuantityChange = viewModel::onQuantityChange,
                onConfirmAdd = viewModel::onConfirmAdd,
                onCancelAdd = viewModel::onCancelAdd,
            )
        }
        composeRule.runOnUiThread { viewModel.onAlimentClick(yaourt) }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Aperçu : ? kcal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Protéines ? g · Glucides ? g · Lipides ? g")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithText("Quantité (g)").performTextInput("150")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Aperçu : 75 kcal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Protéines 6 g · Glucides 7,5 g · Lipides 3 g")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithText("Quantité (g)").performTextReplacement("200")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Aperçu : 100 kcal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Protéines 8 g · Glucides 10 g · Lipides 4 g")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithText("Quantité (g)").performTextReplacement("abc")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Aperçu : ? kcal").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun champ_vide_sans_historique_affiche_l_état_vide_centré_avec_le_raccourci_scan() {
        composeRule.setContent {
            AddScreen(
                state = AddUiState(),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
            )
        }

        composeRule.onNodeWithText("AJOUTE UN ALIMENT").assertIsDisplayed()
        composeRule.onNodeWithText("Cherche un aliment ou scanne un code-barres").assertIsDisplayed()
        composeRule.onNode(hasText("Scanner un code-barres") and hasClickAction())
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onAllNodesWithText("Récents").assertCountEquals(0)
        composeRule.onAllNodesWithText("Fréquents").assertCountEquals(0)
    }

    @Test
    fun les_onglets_aliments_repas_et_recettes_affichent_le_contenu_de_l_onglet_actif() {
        val onglet = mutableStateOf(AddOnglet.ALIMENTS)

        composeRule.setContent {
            AddScreen(
                state = AddUiState(onglet = onglet.value),
                onQueryChange = {},
                onAlimentClick = {},
                onCreneauChange = {},
                onUniteChange = {},
                onQuantityChange = {},
                onConfirmAdd = {},
                onCancelAdd = {},
                onOngletChange = { onglet.value = it },
                repasContent = { Text("Contenu repas") },
                recettesContent = { Text("Contenu recettes") },
            )
        }

        composeRule.onNodeWithText("ALIMENTS").assertIsDisplayed()
        composeRule.onNodeWithText("REPAS").performClick()
        composeRule.runOnIdle { assertEquals(AddOnglet.REPAS, onglet.value) }
        composeRule.onNodeWithText("Contenu repas").assertIsDisplayed()
        composeRule.onNodeWithText("RECETTES").performClick()
        composeRule.runOnIdle { assertEquals(AddOnglet.RECETTES, onglet.value) }
        composeRule.onNodeWithText("Contenu recettes").assertIsDisplayed()
    }

    private class FakeAlimentRepository(
        private val aliments: List<Aliment>,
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

        override fun modifierEntree(entree: Entree) {
            val index = enregistrees.indexOfFirst { it.id == entree.id }
            if (index >= 0) enregistrees[index] = entree
        }

        override fun supprimerEntree(id: Long) {
            enregistrees.removeAll { it.id == id }
        }

        override fun combinaisons(): List<Combinaison> = emptyList()

        override fun enregistrerCombinaison(combinaison: Combinaison): Long = 1L

        override fun modifierCombinaison(combinaison: Combinaison) = Unit

        override fun supprimerCombinaison(id: Long) = Unit

        override fun recettes(): List<Recette> = emptyList()

        override fun enregistrerRecette(recette: Recette): Long = 1L

        override fun modifierRecette(recette: Recette) = Unit

        override fun supprimerRecette(id: Long) = Unit
    }

    private fun aliment(
        id: String,
        source: Source,
        nom: String,
        marque: String?,
        kcal: Double?,
    ): Aliment = Aliment(
        id = id,
        source = source,
        nom = nom,
        nomNormalise = nom.lowercase(),
        marque = marque,
        codeBarres = null,
        categorie = null,
        kcal = kcal,
        proteines = null,
        glucides = null,
        lipides = null,
    )
}
