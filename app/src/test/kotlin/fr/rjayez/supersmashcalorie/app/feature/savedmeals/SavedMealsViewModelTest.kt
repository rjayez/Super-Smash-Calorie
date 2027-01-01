package fr.rjayez.supersmashcalorie.app.feature.savedmeals

import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.apport
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedMealsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val pain = Aliment(
        id = "ciqual:7003",
        source = Source.CIQUAL,
        nom = "Pain baguette",
        nomNormalise = "pain baguette",
        marque = null,
        codeBarres = null,
        categorie = "céréales",
        kcal = 280.0,
        proteines = 8.5,
        glucides = 56.0,
        lipides = 1.5,
    )
    private val beurre = Aliment(
        id = "ciqual:17001",
        source = Source.CIQUAL,
        nom = "Beurre doux",
        nomNormalise = "beurre doux",
        marque = null,
        codeBarres = null,
        categorie = "matières grasses",
        kcal = 750.0,
        proteines = 0.7,
        glucides = 0.6,
        lipides = 83.0,
    )
    private val cafe = Aliment(
        id = "ciqual:18001",
        source = Source.CIQUAL,
        nom = "Café noir",
        nomNormalise = "cafe noir",
        marque = null,
        codeBarres = null,
        categorie = "boissons",
        kcal = 2.0,
        proteines = 0.1,
        glucides = null,
        lipides = 0.0,
    )

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `le chargement initial liste les combinaisons du dépôt`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.combinaisons += Combinaison(
            id = 1,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)

        advanceUntilIdle()

        assertEquals(journal.combinaisons, viewModel.state.value.combinaisons)
    }

    @Test
    fun `créer une combinaison de trois aliments la retrouve dans la liste`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val aliments = FakeAlimentRepository(
            mapOf("pain" to listOf(pain), "beurre" to listOf(beurre), "café" to listOf(cafe)),
        )
        val viewModel = SavedMealsViewModel(journal, aliments, dispatcher)
        advanceUntilIdle()

        viewModel.onAddClick()
        viewModel.onEditorNomChange("Petit-déjeuner")
        ajouterLigne(viewModel, "pain", pain, "60")
        ajouterLigne(viewModel, "beurre", beurre, "10")
        ajouterLigne(viewModel, "café", cafe, "200")
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editor)
        val combinaison = viewModel.state.value.combinaisons.single()
        assertEquals(1L, combinaison.id)
        assertEquals("Petit-déjeuner", combinaison.nom)
        assertEquals(
            listOf(
                LigneCombinaison(pain.id, pain.nom, 60.0),
                LigneCombinaison(beurre.id, beurre.nom, 10.0),
                LigneCombinaison(cafe.id, cafe.nom, 200.0),
            ),
            combinaison.lignes,
        )
    }

    @Test
    fun `modifier une combinaison met à jour son nom et ses lignes`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 7,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(
            journal,
            FakeAlimentRepository(mapOf("beurre" to listOf(beurre))),
            dispatcher,
        )
        advanceUntilIdle()

        viewModel.onEditClick(existante)
        assertEquals("Petit-déjeuner", viewModel.state.value.editor!!.nom)
        assertEquals(
            listOf(LigneCombinaisonEditorUiState(pain.id, pain.nom, "60")),
            viewModel.state.value.editor!!.lignes,
        )
        viewModel.onEditorNomChange("Petit-déjeuner salé")
        viewModel.onEditorLigneQuantiteChange(0, "40")
        ajouterLigne(viewModel, "beurre", beurre, "15")
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertEquals(listOf(7L), journal.modifiees.map { it.id })
        val modifiee = viewModel.state.value.combinaisons.single()
        assertEquals("Petit-déjeuner salé", modifiee.nom)
        assertEquals(
            listOf(
                LigneCombinaison(pain.id, pain.nom, 40.0),
                LigneCombinaison(beurre.id, beurre.nom, 15.0),
            ),
            modifiee.lignes,
        )
    }

    @Test
    fun `une quantité décimale d'une ligne existante s'affiche sans décimale inutile`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 7,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 12.5)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()

        viewModel.onEditClick(existante)

        assertEquals("12,5", viewModel.state.value.editor!!.lignes.single().quantiteInput)
    }

    @Test
    fun `une quantité invalide sur une ligne existante affiche l'erreur sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 7,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onEditClick(existante)

        viewModel.onEditorLigneQuantiteChange(0, "0")
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertEquals(ErreurQuantite.NON_POSITIVE, viewModel.state.value.editor!!.lignes.single().quantiteError)
        assertTrue(journal.modifiees.isEmpty())
        assertEquals(60.0, journal.combinaisons.single().lignes.single().quantiteG, 0.0)
    }

    @Test
    fun `une ligne invalide laisse les autres lignes sans erreur sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 7,
            nom = "Petit-déjeuner",
            lignes = listOf(
                LigneCombinaison(pain.id, pain.nom, 60.0),
                LigneCombinaison(beurre.id, beurre.nom, 10.0),
            ),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onEditClick(existante)

        viewModel.onEditorLigneQuantiteChange(1, "abc")
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        val lignes = viewModel.state.value.editor!!.lignes
        assertNull(lignes[0].quantiteError)
        assertEquals(ErreurQuantite.NON_NUMERIQUE, lignes[1].quantiteError)
        assertTrue(journal.modifiees.isEmpty())
    }

    @Test
    fun `changer la quantité d'une ligne existante efface son erreur`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 7,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onEditClick(existante)
        viewModel.onEditorLigneQuantiteChange(0, "abc")
        viewModel.onEditorConfirm()
        assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.editor!!.lignes.single().quantiteError)

        viewModel.onEditorLigneQuantiteChange(0, "80")

        val ligne = viewModel.state.value.editor!!.lignes.single()
        assertEquals("80", ligne.quantiteInput)
        assertNull(ligne.quantiteError)
    }

    @Test
    fun `changer la quantité d'une ligne à un index inconnu ne change rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 7,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onEditClick(existante)

        viewModel.onEditorLigneQuantiteChange(3, "80")

        assertEquals(
            listOf(LigneCombinaisonEditorUiState(pain.id, pain.nom, "60")),
            viewModel.state.value.editor!!.lignes,
        )
    }

    @Test
    fun `supprimer une combinaison la retire de la liste`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 4,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()

        viewModel.onDeleteClick(existante)
        advanceUntilIdle()

        assertEquals(listOf(4L), journal.supprimees)
        assertTrue(viewModel.state.value.combinaisons.isEmpty())
    }

    @Test
    fun `valider sans nom affiche l'erreur NOM_VIDE sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorNomChange("   ")
        ajouterLigne(viewModel, "pain", pain, "60")

        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertEquals(ErreurCombinaison.NOM_VIDE, viewModel.state.value.editor!!.validationError)
        assertTrue(journal.enregistrees.isEmpty())
        assertNotNull(viewModel.state.value.editor)
    }

    @Test
    fun `valider sans ligne affiche l'erreur SANS_LIGNE sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorNomChange("Petit-déjeuner")

        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertEquals(ErreurCombinaison.SANS_LIGNE, viewModel.state.value.editor!!.validationError)
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `changer le nom efface l'erreur de validation`() = runTest(dispatcher) {
        val viewModel = SavedMealsViewModel(
            FakeJournalRepository(),
            FakeAlimentRepository(emptyMap()),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorConfirm()
        assertEquals(ErreurCombinaison.NOM_VIDE, viewModel.state.value.editor!!.validationError)

        viewModel.onEditorNomChange("Petit-déjeuner")

        assertNull(viewModel.state.value.editor!!.validationError)
    }

    @Test
    fun `annuler le dialogue ferme l'éditeur sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorNomChange("Petit-déjeuner")

        viewModel.onEditorCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editor)
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `la recherche dans l'éditeur remplit les résultats puis les vide si la requête est vide`() = runTest(dispatcher) {
        val aliments = FakeAlimentRepository(mapOf("pain" to listOf(pain)))
        val viewModel = SavedMealsViewModel(FakeJournalRepository(), aliments, dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()

        viewModel.onEditorQueryChange("pain")
        advanceUntilIdle()
        assertEquals(listOf(pain), viewModel.state.value.editor!!.results)

        viewModel.onEditorQueryChange("   ")
        advanceUntilIdle()
        assertEquals("   ", viewModel.state.value.editor!!.query)
        assertTrue(viewModel.state.value.editor!!.results.isEmpty())
        assertEquals(listOf("pain"), aliments.queries)
    }

    @Test
    fun `une recherche annulée n'écrit pas ses résultats`() = runTest(dispatcher) {
        lateinit var viewModel: SavedMealsViewModel
        val aliments = object : DepotAliments {
            override fun trouverParId(id: String): Aliment? = null

            override fun trouverParCodeBarres(code: String): Aliment? = null

            override fun rechercher(requete: String): List<Aliment> {
                if (requete == "pain") viewModel.onEditorQueryChange("beurre")
                return if (requete == "pain") listOf(pain) else listOf(beurre)
            }

            override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

            override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
        }
        viewModel = SavedMealsViewModel(FakeJournalRepository(), aliments, dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()

        viewModel.onEditorQueryChange("pain")
        advanceUntilIdle()

        assertEquals(listOf(beurre), viewModel.state.value.editor!!.results)
    }

    @Test
    fun `ajouter une ligne avec une quantité invalide affiche l'erreur typée sans ajouter la ligne`() = runTest(dispatcher) {
        val viewModel = SavedMealsViewModel(
            FakeJournalRepository(),
            FakeAlimentRepository(emptyMap()),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorAlimentClick(pain)

        viewModel.onEditorQuantityChange("abc")
        viewModel.onEditorAddLigne()
        assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.editor!!.quantityError)

        viewModel.onEditorQuantityChange("0")
        viewModel.onEditorAddLigne()
        assertEquals(ErreurQuantite.NON_POSITIVE, viewModel.state.value.editor!!.quantityError)

        viewModel.onEditorQuantityChange("")
        viewModel.onEditorAddLigne()
        assertEquals(ErreurQuantite.VIDE, viewModel.state.value.editor!!.quantityError)

        assertTrue(viewModel.state.value.editor!!.lignes.isEmpty())
        assertEquals(pain, viewModel.state.value.editor!!.selectedAliment)
    }

    @Test
    fun `changer la quantité efface l'erreur affichée`() = runTest(dispatcher) {
        val viewModel = SavedMealsViewModel(
            FakeJournalRepository(),
            FakeAlimentRepository(emptyMap()),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorAlimentClick(pain)
        viewModel.onEditorAddLigne()
        assertEquals(ErreurQuantite.VIDE, viewModel.state.value.editor!!.quantityError)

        viewModel.onEditorQuantityChange("60")

        assertEquals("60", viewModel.state.value.editor!!.quantityInput)
        assertNull(viewModel.state.value.editor!!.quantityError)
    }

    @Test
    fun `ajouter une ligne sans aliment sélectionné ne fait rien`() = runTest(dispatcher) {
        val viewModel = SavedMealsViewModel(
            FakeJournalRepository(),
            FakeAlimentRepository(emptyMap()),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorQuantityChange("60")

        viewModel.onEditorAddLigne()

        assertTrue(viewModel.state.value.editor!!.lignes.isEmpty())
        assertNull(viewModel.state.value.editor!!.quantityError)
    }

    @Test
    fun `les actions sur l'éditeur ou la validation sans dialogue ouvert ne font rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()

        viewModel.onEditorNomChange("Petit-déjeuner")
        viewModel.onEditorQueryChange("pain")
        viewModel.onEditorAlimentClick(pain)
        viewModel.onEditorQuantityChange("60")
        viewModel.onEditorAddLigne()
        viewModel.onEditorLigneQuantiteChange(0, "80")
        viewModel.onEditorRemoveLigne(0)
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editor)
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `ajouter une combinaison de trois aliments au déjeuner crée trois entrées dans ce créneau`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(
                LigneCombinaison(pain.id, pain.nom, 60.0),
                LigneCombinaison(beurre.id, beurre.nom, 10.0),
                LigneCombinaison(cafe.id, cafe.nom, 200.0),
            ),
        )
        journal.combinaisons += combinaison
        val aliments = FakeAlimentRepository(
            mapOf("pain" to listOf(pain)),
            mapOf(pain.id to pain, beurre.id to beurre, cafe.id to cafe),
        )
        val clock = { LocalDateTime.of(2026, 12, 28, 12, 0) }
        val viewModel = SavedMealsViewModel(journal, aliments, dispatcher, clock)
        advanceUntilIdle()

        viewModel.onAjouterClick(combinaison)
        assertEquals(combinaison, viewModel.state.value.ajout!!.combinaison)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)
        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.ajout)
        assertEquals(3, journal.entrees.size)
        assertEquals(listOf(pain.id, beurre.id, cafe.id), journal.entrees.map { it.alimentId })
        assertTrue(journal.entrees.all { it.jour == LocalDate.of(2026, 12, 28) && it.creneau == Creneau.DEJEUNER })
        assertEquals(listOf(60.0, 10.0, 200.0), journal.entrees.map { it.quantiteG })
        assertEquals(168.0, apport(journal.entrees[0]).kcal!!, 1e-9)
        assertEquals(75.0, apport(journal.entrees[1]).kcal!!, 1e-9)
        assertEquals(4.0, apport(journal.entrees[2]).kcal!!, 1e-9)
        assertEquals(247.0, journal.entrees.sumOf { apport(it).kcal!! }, 1e-9)
        assertNull(journal.entrees[2].glucidesPour100g)
    }

    @Test
    fun `supprimer une combinaison ne retire pas les entrées déjà ajoutées au jour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(
                LigneCombinaison(pain.id, pain.nom, 60.0),
                LigneCombinaison(beurre.id, beurre.nom, 10.0),
            ),
        )
        journal.combinaisons += combinaison
        val viewModel = SavedMealsViewModel(
            journal,
            FakeAlimentRepository(emptyMap(), mapOf(pain.id to pain, beurre.id to beurre)),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAjouterClick(combinaison)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)
        viewModel.onAjoutConfirm()
        advanceUntilIdle()
        assertEquals(2, journal.entrees.size)

        viewModel.onDeleteClick(combinaison)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.combinaisons.isEmpty())
        assertEquals(2, journal.entrees.size)
        assertEquals(listOf(pain.id, beurre.id), journal.entrees.map { it.alimentId })
    }

    @Test
    fun `le jour de l'ajout rapide est lu au moment de la validation`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        var now = LocalDateTime.of(2026, 12, 28, 23, 59)
        val viewModel = SavedMealsViewModel(
            journal,
            FakeAlimentRepository(emptyMap(), mapOf(pain.id to pain)),
            dispatcher,
        ) { now }
        advanceUntilIdle()
        viewModel.onAjouterClick(combinaison)
        viewModel.onAjoutCreneauChange(Creneau.COLLATION)
        now = LocalDateTime.of(2026, 12, 29, 0, 1)

        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        assertEquals(LocalDate.of(2026, 12, 29), journal.entrees.single().jour)
        assertEquals(Creneau.COLLATION, journal.entrees.single().creneau)
    }

    @Test
    fun `ajouter une combinaison dont un aliment est introuvable affiche l'erreur sans rien ajouter`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0), LigneCombinaison("absent", "Absent", 10.0)),
        )
        val viewModel = SavedMealsViewModel(
            journal,
            FakeAlimentRepository(emptyMap(), mapOf(pain.id to pain)),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAjouterClick(combinaison)
        viewModel.onAjoutCreneauChange(Creneau.DINER)

        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        val ajout = viewModel.state.value.ajout!!
        assertEquals(ErreurAjoutCombinaison.ALIMENT_INTROUVABLE, ajout.erreur)
        assertTrue(journal.entrees.isEmpty())

        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)

        assertNull(viewModel.state.value.ajout!!.erreur)
    }

    @Test
    fun `deux validations successives n'ajoutent qu'une fois les entrées`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(
                LigneCombinaison(pain.id, pain.nom, 60.0),
                LigneCombinaison(beurre.id, beurre.nom, 10.0),
            ),
        )
        val viewModel = SavedMealsViewModel(
            journal,
            FakeAlimentRepository(emptyMap(), mapOf(pain.id to pain, beurre.id to beurre)),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAjouterClick(combinaison)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)

        viewModel.onAjoutConfirm()
        assertTrue(viewModel.state.value.ajout!!.enCours)
        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.ajout)
        assertEquals(2, journal.entrees.size)
    }

    @Test
    fun `valider l'ajout sans créneau ne fait rien et annuler ferme le dialogue`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        val viewModel = SavedMealsViewModel(
            journal,
            FakeAlimentRepository(emptyMap(), mapOf(pain.id to pain)),
            dispatcher,
        )
        advanceUntilIdle()
        viewModel.onAjouterClick(combinaison)

        viewModel.onAjoutConfirm()
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.ajout)
        assertTrue(journal.entrees.isEmpty())

        viewModel.onAjoutCancel()
        advanceUntilIdle()
        assertNull(viewModel.state.value.ajout)
        assertTrue(journal.entrees.isEmpty())
    }

    @Test
    fun `les actions d'ajout sans dialogue ouvert ne font rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()

        viewModel.onAjoutCreneauChange(Creneau.DINER)
        viewModel.onAjoutConfirm()
        viewModel.onAjoutCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.ajout)
        assertTrue(journal.entrees.isEmpty())
    }

    @Test
    fun `enregistrer une combinaison donne un retour et onFeedbackShown l'efface`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val aliments = FakeAlimentRepository(mapOf("pain" to listOf(pain)))
        val viewModel = SavedMealsViewModel(journal, aliments, dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()
        viewModel.onEditorNomChange("Petit-déjeuner")
        ajouterLigne(viewModel, "pain", pain, "60")

        viewModel.onEditorConfirm()
        assertEquals(ActionFeedback.COMBINAISON_ENREGISTREE, viewModel.state.value.feedback)
        advanceUntilIdle()
        assertEquals(ActionFeedback.COMBINAISON_ENREGISTREE, viewModel.state.value.feedback)

        viewModel.onFeedbackShown()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `valider une combinaison invalide ne donne pas de retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()
        viewModel.onAddClick()

        viewModel.onEditorConfirm()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `ajouter une combinaison à un créneau donne un retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val combinaison = Combinaison(
            id = 3,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += combinaison
        val aliments = FakeAlimentRepository(emptyMap(), mapOf(pain.id to pain))
        val viewModel = SavedMealsViewModel(journal, aliments, dispatcher)
        advanceUntilIdle()
        viewModel.onAjouterClick(combinaison)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)

        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        assertEquals(ActionFeedback.COMBINAISON_AJOUTEE, viewModel.state.value.feedback)
    }

    @Test
    fun `supprimer une combinaison donne un retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = Combinaison(
            id = 4,
            nom = "Petit-déjeuner",
            lignes = listOf(LigneCombinaison(pain.id, pain.nom, 60.0)),
        )
        journal.combinaisons += existante
        val viewModel = SavedMealsViewModel(journal, FakeAlimentRepository(emptyMap()), dispatcher)
        advanceUntilIdle()

        viewModel.onDeleteClick(existante)
        advanceUntilIdle()

        assertEquals(ActionFeedback.COMBINAISON_SUPPRIMEE, viewModel.state.value.feedback)
    }

    private suspend fun TestScope.ajouterLigne(
        viewModel: SavedMealsViewModel,
        requete: String,
        aliment: Aliment,
        quantite: String,
    ) {
        viewModel.onEditorQueryChange(requete)
        advanceUntilIdle()
        viewModel.onEditorAlimentClick(aliment)
        viewModel.onEditorQuantityChange(quantite)
        viewModel.onEditorAddLigne()
    }

    private class FakeAlimentRepository(
        private val resultsByQuery: Map<String, List<Aliment>>,
        private val alimentsParId: Map<String, Aliment> = emptyMap(),
    ) : DepotAliments {
        val queries = mutableListOf<String>()

        override fun trouverParId(id: String): Aliment? = alimentsParId[id]

        override fun trouverParCodeBarres(code: String): Aliment? = null

        override fun rechercher(requete: String): List<Aliment> {
            queries += requete
            return resultsByQuery[requete].orEmpty()
        }

        override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

        override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
    }

    private class FakeJournalRepository : DepotJournal {
        val combinaisons = mutableListOf<Combinaison>()
        val entrees = mutableListOf<Entree>()
        val enregistrees = mutableListOf<Combinaison>()
        val modifiees = mutableListOf<Combinaison>()
        val supprimees = mutableListOf<Long>()
        private var nextId = 1L
        private var nextEntreeId = 1L

        override fun entreesDuJour(jour: LocalDate): List<Entree> = entrees.filter { it.jour == jour }

        override fun toutesLesEntrees(): List<Entree> = entrees.toList()

        override fun enregistrerEntree(entree: Entree): Long {
            val id = nextEntreeId++
            entrees += entree.copy(id = id)
            return id
        }

        override fun enregistrerEntrees(entrees: List<Entree>) {
            entrees.forEach { enregistrerEntree(it) }
        }

        override fun modifierEntree(entree: Entree) = Unit

        override fun supprimerEntree(id: Long) = Unit

        override fun combinaisons(): List<Combinaison> = combinaisons.toList()

        override fun enregistrerCombinaison(combinaison: Combinaison): Long {
            val id = nextId++
            enregistrees += combinaison.copy(id = id)
            combinaisons += combinaison.copy(id = id)
            return id
        }

        override fun modifierCombinaison(combinaison: Combinaison) {
            modifiees += combinaison
            val index = combinaisons.indexOfFirst { it.id == combinaison.id }
            if (index >= 0) combinaisons[index] = combinaison
        }

        override fun supprimerCombinaison(id: Long) {
            supprimees += id
            combinaisons.removeAll { it.id == id }
        }

        override fun recettes(): List<Recette> = emptyList()

        override fun enregistrerRecette(recette: Recette): Long = 0L

        override fun modifierRecette(recette: Recette) = Unit

        override fun supprimerRecette(id: Long) = Unit
    }
}
