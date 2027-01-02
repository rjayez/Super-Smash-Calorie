package fr.rjayez.supersmashcalorie.app.feature.add

import fr.rjayez.supersmashcalorie.app.ui.AddFeedback
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Apport
import fr.rjayez.supersmashcalorie.domain.CodeInconnu
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotCodesInconnus
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurPortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.PortionParDefaut
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.apport
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val yaourt = Aliment(
        id = "ciqual:19593",
        source = Source.CIQUAL,
        nom = "Yaourt ou lait fermenté, nature",
        nomNormalise = "yaourt ou lait fermente, nature",
        marque = null,
        codeBarres = null,
        categorie = "produits laitiers",
        kcal = 50.1,
        proteines = 4.0,
        glucides = 5.0,
        lipides = 2.0,
    )
    private val banane = Aliment(
        id = "ciqual:13005",
        source = Source.CIQUAL,
        nom = "Banane, chair sans peau, crue",
        nomNormalise = "banane, chair sans peau, crue",
        marque = null,
        codeBarres = null,
        categorie = "fruits",
        kcal = 87.6,
        proteines = 1.06,
        glucides = 19.7,
        lipides = null,
    )
    private val pates = Aliment(
        id = "ciqual:9811",
        source = Source.CIQUAL,
        nom = "Pâtes sèches, standard, cuites, sans sel ajouté",
        nomNormalise = "pates seches, standard, cuites, sans sel ajoute",
        marque = null,
        codeBarres = null,
        categorie = "pâtes, riz et céréales",
        kcal = 167.0,
        proteines = 6.1,
        glucides = 31.4,
        lipides = 1.1,
    )
    private val soda = Aliment(
        id = "off:5449000000996",
        source = Source.OPEN_FOOD_FACTS,
        nom = "Soda au cola",
        nomNormalise = "soda au cola",
        marque = "Marque",
        codeBarres = "5449000000996",
        categorie = "Boissons, Boissons gazeuses, Sodas",
        kcal = 42.0,
        proteines = 0.0,
        glucides = 10.6,
        lipides = 0.0,
        liquide = true,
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
    fun `une recherche remplit les résultats après la saisie`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(mapOf("yaourt nature" to listOf(yaourt)))
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)

        viewModel.onQueryChange("yaourt nature")

        assertEquals("yaourt nature", viewModel.state.value.query)
        assertTrue(viewModel.state.value.searchInProgress)
        assertTrue(viewModel.state.value.results.isEmpty())

        advanceUntilIdle()

        assertEquals(listOf(yaourt), viewModel.state.value.results)
        assertFalse(viewModel.state.value.searchInProgress)
        assertEquals(listOf("yaourt nature"), repository.queries)
    }

    @Test
    fun `une recherche sans résultat se termine sans rester en cours`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)

        viewModel.onQueryChange("introuvable")

        assertTrue(viewModel.state.value.searchInProgress)

        advanceUntilIdle()

        assertFalse(viewModel.state.value.searchInProgress)
        assertTrue(viewModel.state.value.results.isEmpty())
    }

    @Test
    fun `une requête vide termine la recherche en cours`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(mapOf("yaourt" to listOf(yaourt)))
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)

        viewModel.onQueryChange("yaourt")
        assertTrue(viewModel.state.value.searchInProgress)

        viewModel.onQueryChange("")

        assertFalse(viewModel.state.value.searchInProgress)
    }

    @Test
    fun `une requête vide vide les résultats sans chercher`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(mapOf("yaourt" to listOf(yaourt)))
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        viewModel.onQueryChange("   ")

        assertEquals("   ", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())
        assertEquals(listOf("yaourt"), repository.queries)
    }

    @Test
    fun `changer d'onglet efface la recherche et rouvrir l'ajout revient sur Aliments`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(mapOf("yaourt" to listOf(yaourt)))
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        viewModel.onOngletChange(AddOnglet.REPAS)

        assertEquals(AddOnglet.REPAS, viewModel.state.value.onglet)
        assertEquals("", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())
        assertFalse(viewModel.state.value.searchInProgress)

        viewModel.onOngletChange(AddOnglet.RECETTES)
        viewModel.onOpen()

        assertEquals(AddOnglet.ALIMENTS, viewModel.state.value.onglet)

        viewModel.onOngletChange(AddOnglet.REPAS)
        assertEquals(AddOnglet.REPAS, viewModel.state.value.onglet)
    }

    @Test
    fun `le créneau courant suit l'heure avant tout choix puis garde le dernier choisi`() =
        runTest(dispatcher) {
            val viewModel = AddViewModel(
                FakeAlimentRepository(emptyMap()),
                FakeJournalRepository(),
                dispatcher,
                clock = { LocalDateTime.of(2026, 12, 27, 16, 0) },
            )

            assertEquals(Creneau.COLLATION, viewModel.creneauCourant())

            viewModel.onCreneauChange(Creneau.DEJEUNER)

            assertEquals(Creneau.DEJEUNER, viewModel.creneauCourant())
        }

    @Test
    fun `une nouvelle recherche remplace les résultats précédents`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(
            mapOf("yaourt" to listOf(yaourt), "banane" to listOf(banane)),
        )
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        viewModel.onQueryChange("banane")
        assertTrue(viewModel.state.value.searchInProgress)
        assertEquals(listOf(yaourt), viewModel.state.value.results)
        advanceUntilIdle()

        assertEquals(listOf(banane), viewModel.state.value.results)
    }

    @Test
    fun `une recherche annulée n'écrit pas ses résultats`() = runTest(dispatcher) {
        lateinit var viewModel: AddViewModel
        val repository = object : DepotAliments {
            override fun trouverParId(id: String): Aliment? = null

            override fun trouverParCodeBarres(code: String): Aliment? = null

            override fun rechercher(requete: String): List<Aliment> {
                if (requete == "yaourt") viewModel.onQueryChange("banane")
                return if (requete == "yaourt") listOf(yaourt) else listOf(banane)
            }

            override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

            override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
        }
        viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)

        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        assertEquals(listOf(banane), viewModel.state.value.results)
    }

    @Test
    fun `ajouter 150 g de banane à 23 h 59 l'enregistre dans le jour en cours`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val clock = { LocalDateTime.of(2026, 12, 27, 23, 59) }
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher, clock)

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        assertEquals(banane, viewModel.state.value.selectedAliment)
        viewModel.onCreneauChange(Creneau.COLLATION)
        assertEquals(Creneau.COLLATION, viewModel.state.value.selectedCreneau)
        viewModel.onQuantityChange("150")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        val entree = journal.enregistrees.single()
        assertEquals(LocalDate.of(2026, 12, 27), entree.jour)
        assertEquals(Creneau.COLLATION, entree.creneau)
        assertEquals("ciqual:13005", entree.alimentId)
        assertEquals("Banane, chair sans peau, crue", entree.alimentNom)
        assertEquals(150.0, entree.quantiteG, 0.0)
        assertEquals(87.6, entree.kcalPour100g!!, 0.0)
        assertEquals(131.4, apport(entree).kcal!!, 1e-9)
        assertEquals(1.59, apport(entree).proteines!!, 1e-9)
        assertNull(viewModel.state.value.selectedAliment)
        assertNull(viewModel.state.value.selectedCreneau)
        assertEquals("", viewModel.state.value.quantityInput)
        assertNull(viewModel.state.value.quantityError)
    }

    @Test
    fun `ajouter un aliment à 00 h 01 l'enregistre dans le jour suivant`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val clock = { LocalDateTime.of(2026, 12, 28, 0, 1) }
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher, clock)

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DINER)
        viewModel.onQuantityChange("100")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        val entree = journal.enregistrees.single()
        assertEquals(LocalDate.of(2026, 12, 28), entree.jour)
        assertEquals(87.6, apport(entree).kcal!!, 1e-9)
    }

    @Test
    fun `le jour est lu au moment de la validation`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        var now = LocalDateTime.of(2026, 12, 27, 23, 59)
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher, clock = { now })

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onQuantityChange("100")
        now = LocalDateTime.of(2026, 12, 28, 0, 1)
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(LocalDate.of(2026, 12, 28), journal.enregistrees.single().jour)
    }

    @Test
    fun `une quantité invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)

        viewModel.onQuantityChange("abc")
        viewModel.onConfirmAdd()
        assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.quantityError)

        viewModel.onQuantityChange("0")
        viewModel.onConfirmAdd()
        assertEquals(ErreurQuantite.NON_POSITIVE, viewModel.state.value.quantityError)

        viewModel.onQuantityChange("")
        viewModel.onConfirmAdd()
        assertEquals(ErreurQuantite.VIDE, viewModel.state.value.quantityError)

        advanceUntilIdle()

        assertTrue(journal.enregistrees.isEmpty())
        assertEquals(banane, viewModel.state.value.selectedAliment)
    }

    @Test
    fun `changer la quantité efface l'erreur affichée`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(banane.copy(categorie = null))
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onConfirmAdd()
        assertEquals(ErreurQuantite.VIDE, viewModel.state.value.quantityError)

        viewModel.onQuantityChange("150")

        assertEquals("150", viewModel.state.value.quantityInput)
        assertNull(viewModel.state.value.quantityError)
    }

    @Test
    fun `valider sans aliment ou sans créneau n'enregistre rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onConfirmAdd()

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onQuantityChange("150")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertTrue(journal.enregistrees.isEmpty())
        assertEquals(banane, viewModel.state.value.selectedAliment)
        assertNull(viewModel.state.value.quantityError)
    }

    @Test
    fun `annuler l'ajout vide la sélection et l'erreur`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onQuantityChange("abc")
        viewModel.onConfirmAdd()
        assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.quantityError)

        viewModel.onCancelAdd()

        assertNull(viewModel.state.value.selectedAliment)
        assertNull(viewModel.state.value.selectedCreneau)
        assertEquals("", viewModel.state.value.quantityInput)
        assertNull(viewModel.state.value.quantityError)
    }

    @Test
    fun `ajouter une boisson en centilitres la convertit en grammes`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        assertEquals(Unite.CL, viewModel.state.value.selectedUnite)
        viewModel.onCreneauChange(Creneau.COLLATION)
        viewModel.onQuantityChange("33")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        val entree = journal.enregistrees.single()
        assertEquals(Unite.CL, entree.unite)
        assertEquals(330.0, entree.quantiteG, 0.0)
        assertEquals(42.0, entree.kcalPour100g!!, 0.0)
        assertEquals(138.6, apport(entree).kcal!!, 1e-9)
        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
    }

    @Test
    fun `choisir les grammes pour une boisson garde l'unité grammes`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        viewModel.onUniteChange(Unite.G)
        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onQuantityChange("330")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        val entree = journal.enregistrees.single()
        assertEquals(Unite.G, entree.unite)
        assertEquals(330.0, entree.quantiteG, 0.0)
    }

    @Test
    fun `un aliment solide reste en grammes et refuse les centilitres`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        assertEquals(Unite.G, viewModel.state.value.selectedUnite)

        viewModel.onUniteChange(Unite.CL)

        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
    }

    @Test
    fun `changer d'unité efface l'erreur de quantité`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(soda.copy(categorie = null))
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onConfirmAdd()
        assertEquals(ErreurQuantite.VIDE, viewModel.state.value.quantityError)

        viewModel.onUniteChange(Unite.G)

        assertNull(viewModel.state.value.quantityError)
        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
    }

    @Test
    fun `une quantité invalide en centilitres affiche l'erreur sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)
        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)

        viewModel.onQuantityChange("0")
        viewModel.onConfirmAdd()

        assertEquals(ErreurQuantite.NON_POSITIVE, viewModel.state.value.quantityError)
        advanceUntilIdle()
        assertTrue(journal.enregistrees.isEmpty())
        assertEquals(Unite.CL, viewModel.state.value.selectedUnite)
    }

    @Test
    fun `changer d'unité sans aliment sélectionné ne fait rien`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)

        viewModel.onUniteChange(Unite.CL)

        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
    }

    @Test
    fun `annuler l'ajout d'une boisson remet l'unité par défaut`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        assertEquals(Unite.CL, viewModel.state.value.selectedUnite)

        viewModel.onCancelAdd()

        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
        assertNull(viewModel.state.value.selectedAliment)
    }

    @Test
    fun `ajouter un aliment de catégorie connue préremplit sa portion par défaut`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onAlimentClick(pates)
        advanceUntilIdle()

        assertEquals(PortionParDefaut("1 bol", 250.0), viewModel.state.value.portionParDefaut)
        assertEquals("250", viewModel.state.value.quantityInput)
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        val entree = journal.enregistrees.single()
        assertEquals(250.0, entree.quantiteG, 0.0)
        assertEquals(167.0, entree.kcalPour100g!!, 0.0)
        assertNull(viewModel.state.value.portionParDefaut)
    }

    @Test
    fun `corriger la portion proposée enregistre la quantité corrigée sans changer la table`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onAlimentClick(pates)
        advanceUntilIdle()
        viewModel.onQuantityChange("300")
        assertEquals("300", viewModel.state.value.quantityInput)
        assertEquals(PortionParDefaut("1 bol", 250.0), viewModel.state.value.portionParDefaut)
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(300.0, journal.enregistrees.single().quantiteG, 0.0)
        viewModel.onAlimentClick(pates)
        advanceUntilIdle()
        assertEquals("250", viewModel.state.value.quantityInput)
    }

    @Test
    fun `un aliment sans portion par défaut garde la saisie en grammes vide`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onAlimentClick(banane.copy(categorie = "catégorie inconnue"))
        advanceUntilIdle()
        assertNull(viewModel.state.value.portionParDefaut)
        assertEquals("", viewModel.state.value.quantityInput)
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onQuantityChange("150")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(150.0, journal.enregistrees.single().quantiteG, 0.0)
    }

    @Test
    fun `une boisson avec portion par défaut la préremplit en centilitres`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)

        viewModel.onAlimentClick(soda)
        advanceUntilIdle()

        assertEquals(Unite.CL, viewModel.state.value.selectedUnite)
        assertEquals(PortionParDefaut("1 verre", 200.0), viewModel.state.value.portionParDefaut)
        assertEquals("20", viewModel.state.value.quantityInput)
        viewModel.onCreneauChange(Creneau.COLLATION)
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        val entree = journal.enregistrees.single()
        assertEquals(Unite.CL, entree.unite)
        assertEquals(200.0, entree.quantiteG, 0.0)
    }

    @Test
    fun `changer d'unité reconvertit une portion proposée non modifiée`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        assertEquals("20", viewModel.state.value.quantityInput)

        viewModel.onUniteChange(Unite.G)
        assertEquals(Unite.G, viewModel.state.value.selectedUnite)
        assertEquals("200", viewModel.state.value.quantityInput)

        viewModel.onUniteChange(Unite.CL)
        assertEquals("20", viewModel.state.value.quantityInput)
    }

    @Test
    fun `changer d'unité garde une quantité corrigée par l'utilisateur`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        viewModel.onQuantityChange("33")

        viewModel.onUniteChange(Unite.G)

        assertEquals("33", viewModel.state.value.quantityInput)
    }

    @Test
    fun `annuler l'ajout efface la portion par défaut`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(pates)
        advanceUntilIdle()
        assertEquals(PortionParDefaut("1 bol", 250.0), viewModel.state.value.portionParDefaut)

        viewModel.onCancelAdd()

        assertNull(viewModel.state.value.portionParDefaut)
        assertEquals("", viewModel.state.value.quantityInput)
    }

    @Test
    fun `enregistrer une portion personnelle la retrouve et préremplit la quantité à l'ajout suivant`() =
        runTest(dispatcher) {
            val repository = FakeAlimentRepository(emptyMap())
            val journal = FakeJournalRepository()
            val viewModel = AddViewModel(repository, journal, dispatcher)
            viewModel.onAlimentClick(pates)
            advanceUntilIdle()

            viewModel.onQuantityChange("280")
            viewModel.onPortionNomChange("mon bol de pâtes")
            viewModel.onSavePortionPersonnelle()
            advanceUntilIdle()

            assertEquals(
                PortionPersonnelle(pates.id, "mon bol de pâtes", 280.0),
                repository.portionPersonnelle(pates.id),
            )
            assertTrue(viewModel.state.value.portionSaved)
            assertEquals("", viewModel.state.value.portionNomInput)
            assertNull(viewModel.state.value.portionNomError)

            viewModel.onCancelAdd()
            viewModel.onAlimentClick(pates)
            advanceUntilIdle()

            assertEquals(
                PortionPersonnelle(pates.id, "mon bol de pâtes", 280.0),
                viewModel.state.value.portionPersonnelle,
            )
            assertEquals("280", viewModel.state.value.quantityInput)
            viewModel.onCreneauChange(Creneau.DEJEUNER)
            viewModel.onConfirmAdd()
            advanceUntilIdle()

            assertEquals(280.0, journal.enregistrees.single().quantiteG, 0.0)
        }

    @Test
    fun `la portion personnelle reste modifiable avant validation sans changer la portion enregistrée`() =
        runTest(dispatcher) {
            val repository = FakeAlimentRepository(emptyMap())
            repository.portions[pates.id] = PortionPersonnelle(pates.id, "mon bol", 280.0)
            val journal = FakeJournalRepository()
            val viewModel = AddViewModel(repository, journal, dispatcher)
            viewModel.onAlimentClick(pates)
            advanceUntilIdle()
            assertEquals("280", viewModel.state.value.quantityInput)

            viewModel.onQuantityChange("300")
            viewModel.onCreneauChange(Creneau.DEJEUNER)
            viewModel.onConfirmAdd()
            advanceUntilIdle()

            assertEquals(300.0, journal.enregistrees.single().quantiteG, 0.0)
            assertEquals(280.0, repository.portionPersonnelle(pates.id)?.grammes)
        }

    @Test
    fun `un nom vide affiche l'erreur typée sans enregistrer la portion personnelle`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(emptyMap())
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(pates)
        advanceUntilIdle()

        viewModel.onQuantityChange("280")
        viewModel.onPortionNomChange("   ")
        viewModel.onSavePortionPersonnelle()
        advanceUntilIdle()

        assertEquals(ErreurPortionPersonnelle.NOM_VIDE, viewModel.state.value.portionNomError)
        assertFalse(viewModel.state.value.portionSaved)
        assertNull(viewModel.state.value.portionPersonnelle)
        assertTrue(repository.portionsEnregistrees.isEmpty())

        viewModel.onPortionNomChange("mon bol")
        assertNull(viewModel.state.value.portionNomError)
    }

    @Test
    fun `une quantité invalide affiche l'erreur typée sans enregistrer la portion personnelle`() =
        runTest(dispatcher) {
            val repository = FakeAlimentRepository(emptyMap())
            val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
            viewModel.onAlimentClick(pates)
            advanceUntilIdle()

            viewModel.onQuantityChange("abc")
            viewModel.onPortionNomChange("mon bol")
            viewModel.onSavePortionPersonnelle()
            advanceUntilIdle()

            assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.quantityError)
            assertNull(viewModel.state.value.portionNomError)
            assertFalse(viewModel.state.value.portionSaved)
            assertTrue(repository.portionsEnregistrees.isEmpty())
        }

    @Test
    fun `enregistrer une portion personnelle sans aliment sélectionné ne fait rien`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(emptyMap())
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)

        viewModel.onPortionNomChange("mon bol")
        viewModel.onSavePortionPersonnelle()
        advanceUntilIdle()

        assertTrue(repository.portionsEnregistrees.isEmpty())
        assertFalse(viewModel.state.value.portionSaved)
    }

    @Test
    fun `une portion personnelle de boisson est stockée en grammes et proposée en centilitres`() =
        runTest(dispatcher) {
            val repository = FakeAlimentRepository(emptyMap())
            val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
            viewModel.onAlimentClick(soda)
            advanceUntilIdle()

            viewModel.onQuantityChange("33")
            viewModel.onPortionNomChange("mon grand verre")
            viewModel.onSavePortionPersonnelle()
            advanceUntilIdle()
            assertEquals(
                PortionPersonnelle(soda.id, "mon grand verre", 330.0),
                repository.portionPersonnelle(soda.id),
            )

            viewModel.onCancelAdd()
            viewModel.onAlimentClick(soda)
            advanceUntilIdle()
            assertEquals("33", viewModel.state.value.quantityInput)
            assertEquals(Unite.CL, viewModel.state.value.selectedUnite)

            viewModel.onUniteChange(Unite.G)
            assertEquals("330", viewModel.state.value.quantityInput)
            viewModel.onUniteChange(Unite.CL)
            assertEquals("33", viewModel.state.value.quantityInput)
        }

    @Test
    fun `réenregistrer une portion personnelle pour le même aliment remplace la précédente`() =
        runTest(dispatcher) {
            val repository = FakeAlimentRepository(emptyMap())
            repository.portions[pates.id] = PortionPersonnelle(pates.id, "mon bol", 280.0)
            val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher)
            viewModel.onAlimentClick(pates)
            advanceUntilIdle()

            viewModel.onQuantityChange("300")
            viewModel.onPortionNomChange("grand bol")
            viewModel.onSavePortionPersonnelle()
            advanceUntilIdle()

            assertEquals(1, repository.portions.size)
            assertEquals(
                PortionPersonnelle(pates.id, "grand bol", 300.0),
                repository.portionPersonnelle(pates.id),
            )
            assertEquals(
                PortionPersonnelle(pates.id, "grand bol", 300.0),
                viewModel.state.value.portionPersonnelle,
            )
        }

    @Test
    fun `un scan d'un produit avec portion personnelle la propose à la place de la portion par défaut`() =
        runTest(dispatcher) {
            val repository = FakeAlimentRepository(
                resultsByQuery = emptyMap(),
                alimentsParCode = mapOf("5449000000996" to soda),
            )
            repository.portions[soda.id] = PortionPersonnelle(soda.id, "ma canette", 330.0)
            val viewModel = AddViewModel(
                repository,
                FakeJournalRepository(),
                dispatcher,
                scanner = FakeScanner("5449000000996"),
            )

            viewModel.onScanClick()
            advanceUntilIdle()

            assertEquals(PortionPersonnelle(soda.id, "ma canette", 330.0), viewModel.state.value.portionPersonnelle)
            assertEquals("33", viewModel.state.value.quantityInput)
        }

    @Test
    fun `un scan d'un produit présent ouvre l'ajout prérempli`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(
            resultsByQuery = emptyMap(),
            alimentsParCode = mapOf("5449000000996" to soda),
        )
        val scanner = FakeScanner("5449000000996")
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher, scanner = scanner)

        viewModel.onScanClick()
        assertEquals(ScanUiState.Scanning, viewModel.state.value.scan)

        advanceUntilIdle()

        assertEquals(1, scanner.appels)
        assertEquals(listOf("5449000000996"), repository.codes)
        assertNull(viewModel.state.value.scan)
        assertEquals(soda, viewModel.state.value.selectedAliment)
        assertEquals(Unite.CL, viewModel.state.value.selectedUnite)
        assertEquals("20", viewModel.state.value.quantityInput)
    }

    @Test
    fun `un scan d'un code inconnu affiche un produit absent sans rien ajouter`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(emptyMap())
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(
            repository,
            journal,
            dispatcher,
            scanner = FakeScanner("96385074"),
        )

        viewModel.onScanClick()
        advanceUntilIdle()

        assertEquals(ScanUiState.NotFound("96385074"), viewModel.state.value.scan)
        assertNull(viewModel.state.value.selectedAliment)
        assertEquals(listOf("96385074"), repository.codes)
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `un scan d'un code inconnu l'enregistre avec la date de dernière rencontre`() =
        runTest(dispatcher) {
            val codesInconnus = FakeDepotCodesInconnus()
            val viewModel = AddViewModel(
                FakeAlimentRepository(emptyMap()),
                FakeJournalRepository(),
                dispatcher,
                clock = { LocalDateTime.of(2027, 1, 2, 18, 30) },
                scanner = FakeScanner("96385074"),
                codesInconnus = codesInconnus,
            )

            viewModel.onScanClick()
            advanceUntilIdle()

            assertEquals(ScanUiState.NotFound("96385074"), viewModel.state.value.scan)
            assertEquals(
                listOf(CodeInconnu("96385074", LocalDateTime.of(2027, 1, 2, 18, 30))),
                codesInconnus.codes(),
            )
        }

    @Test
    fun `une saisie manuelle d'un code inconnu l'enregistre aussi`() = runTest(dispatcher) {
        val codesInconnus = FakeDepotCodesInconnus()
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { LocalDateTime.of(2027, 1, 2, 9, 0) },
            scanner = FakeScanner(null),
            codesInconnus = codesInconnus,
        )
        viewModel.onScanClick()
        advanceUntilIdle()
        viewModel.onManualCodeClick()

        viewModel.onManualCodeChange("96385074")
        viewModel.onManualCodeConfirm()
        advanceUntilIdle()

        assertEquals(ScanUiState.NotFound("96385074"), viewModel.state.value.scan)
        assertEquals(
            listOf(CodeInconnu("96385074", LocalDateTime.of(2027, 1, 2, 9, 0))),
            codesInconnus.codes(),
        )
    }

    @Test
    fun `un même code inconnu rencontré deux fois n'est enregistré qu'une fois`() = runTest(dispatcher) {
        val codesInconnus = FakeDepotCodesInconnus()
        var maintenant = LocalDateTime.of(2027, 1, 2, 9, 0)
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { maintenant },
            scanner = FakeScanner("96385074", "96385074"),
            codesInconnus = codesInconnus,
        )

        viewModel.onScanClick()
        advanceUntilIdle()
        viewModel.onScanRetry()
        maintenant = LocalDateTime.of(2027, 1, 3, 12, 0)
        advanceUntilIdle()

        assertEquals(
            listOf(CodeInconnu("96385074", LocalDateTime.of(2027, 1, 3, 12, 0))),
            codesInconnus.codes(),
        )
    }

    @Test
    fun `un code trouvé dans la base n'est pas enregistré comme inconnu`() = runTest(dispatcher) {
        val codesInconnus = FakeDepotCodesInconnus()
        val repository = FakeAlimentRepository(
            resultsByQuery = emptyMap(),
            alimentsParCode = mapOf("5449000000996" to soda),
        )
        val viewModel = AddViewModel(
            repository,
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner("5449000000996"),
            codesInconnus = codesInconnus,
        )

        viewModel.onScanClick()
        advanceUntilIdle()

        assertEquals(soda, viewModel.state.value.selectedAliment)
        assertTrue(codesInconnus.codes().isEmpty())
    }

    @Test
    fun `réessayer relance le scan après un produit absent`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(
            resultsByQuery = emptyMap(),
            alimentsParCode = mapOf("5449000000996" to soda),
        )
        val scanner = FakeScanner("96385074", "5449000000996")
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher, scanner = scanner)
        viewModel.onScanClick()
        advanceUntilIdle()
        assertEquals(ScanUiState.NotFound("96385074"), viewModel.state.value.scan)

        viewModel.onScanRetry()
        assertEquals(ScanUiState.Scanning, viewModel.state.value.scan)
        advanceUntilIdle()

        assertEquals(2, scanner.appels)
        assertEquals(soda, viewModel.state.value.selectedAliment)
        assertNull(viewModel.state.value.scan)
    }

    @Test
    fun `un échec de lecture caméra affiche l'état d'échec`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner(null),
        )

        viewModel.onScanClick()
        advanceUntilIdle()

        assertEquals(ScanUiState.Failed, viewModel.state.value.scan)
        assertNull(viewModel.state.value.selectedAliment)
    }

    @Test
    fun `réessayer relance le scan après un échec caméra`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(
            resultsByQuery = emptyMap(),
            alimentsParCode = mapOf("5449000000996" to soda),
        )
        val scanner = FakeScanner(null, "5449000000996")
        val viewModel = AddViewModel(repository, FakeJournalRepository(), dispatcher, scanner = scanner)
        viewModel.onScanClick()
        advanceUntilIdle()
        assertEquals(ScanUiState.Failed, viewModel.state.value.scan)

        viewModel.onScanRetry()
        advanceUntilIdle()

        assertEquals(2, scanner.appels)
        assertEquals(soda, viewModel.state.value.selectedAliment)
    }

    @Test
    fun `la saisie manuelle reste accessible après un échec caméra`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner(null),
        )
        viewModel.onScanClick()
        advanceUntilIdle()

        viewModel.onManualCodeClick()

        assertEquals(ScanUiState.ManualEntry(), viewModel.state.value.scan)
    }

    @Test
    fun `annuler le scan efface l'état de scan`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner("96385074"),
        )
        viewModel.onScanClick()
        advanceUntilIdle()
        assertEquals(ScanUiState.NotFound("96385074"), viewModel.state.value.scan)

        viewModel.onScanCancel()

        assertNull(viewModel.state.value.scan)
    }

    @Test
    fun `la saisie manuelle d'un code EAN-8 présent ouvre l'ajout`() = runTest(dispatcher) {
        val eau = banane.copy(
            id = "off:96385074",
            source = Source.OPEN_FOOD_FACTS,
            nom = "Eau embouteillée",
            nomNormalise = "eau embouteillee",
            marque = "Marque",
            codeBarres = "96385074",
        )
        val repository = FakeAlimentRepository(
            resultsByQuery = emptyMap(),
            alimentsParCode = mapOf("96385074" to eau),
        )
        val viewModel = AddViewModel(
            repository,
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner("0000000000000"),
        )
        viewModel.onScanClick()
        advanceUntilIdle()
        viewModel.onManualCodeClick()
        assertEquals(ScanUiState.ManualEntry(), viewModel.state.value.scan)

        viewModel.onManualCodeChange(" 96385074 ")
        viewModel.onManualCodeConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.scan)
        assertEquals(eau, viewModel.state.value.selectedAliment)
        assertEquals("96385074", repository.codes.last())
    }

    @Test
    fun `la saisie manuelle d'un code inconnu affiche un produit absent`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner("0000000000000"),
        )
        viewModel.onScanClick()
        advanceUntilIdle()
        viewModel.onManualCodeClick()

        viewModel.onManualCodeChange("96385074")
        viewModel.onManualCodeConfirm()
        advanceUntilIdle()

        assertEquals(ScanUiState.NotFound("96385074"), viewModel.state.value.scan)
        assertNull(viewModel.state.value.selectedAliment)
    }

    @Test
    fun `une saisie manuelle invalide affiche l'erreur sans chercher dans la base`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(emptyMap())
        val viewModel = AddViewModel(
            repository,
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner("96385074"),
        )
        viewModel.onScanClick()
        advanceUntilIdle()
        viewModel.onManualCodeClick()

        viewModel.onManualCodeChange("123")
        viewModel.onManualCodeConfirm()

        assertEquals(
            ScanUiState.ManualEntry(codeInput = "123", codeInvalide = true),
            viewModel.state.value.scan,
        )
        assertEquals(listOf("96385074"), repository.codes)

        viewModel.onManualCodeChange("96385074")
        assertEquals(
            ScanUiState.ManualEntry(codeInput = "96385074", codeInvalide = false),
            viewModel.state.value.scan,
        )
    }

    @Test
    fun `les actions de scan hors de leur état sont ignorées`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            scanner = FakeScanner("5449000000996"),
        )

        viewModel.onScanRetry()
        viewModel.onManualCodeChange("123")
        viewModel.onManualCodeConfirm()
        viewModel.onScanCancel()
        assertNull(viewModel.state.value.scan)

        viewModel.onManualCodeClick()
        assertEquals(ScanUiState.ManualEntry(), viewModel.state.value.scan)
        viewModel.onManualCodeChange("123")
        viewModel.onManualCodeClick()
        assertEquals(ScanUiState.ManualEntry(codeInput = "123"), viewModel.state.value.scan)
    }

    @Test
    fun `choisir la saisie manuelle pendant un scan arrête la lecture caméra`() = runTest(dispatcher) {
        val scanner = FakeScanner("5449000000996")
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            scanner = scanner,
        )

        viewModel.onScanClick()
        viewModel.onManualCodeChange("123")
        viewModel.onManualCodeConfirm()
        assertEquals(ScanUiState.Scanning, viewModel.state.value.scan)
        viewModel.onManualCodeClick()
        advanceUntilIdle()

        assertEquals(ScanUiState.ManualEntry(), viewModel.state.value.scan)
        assertEquals(0, scanner.appels)
    }

    @Test
    fun `ajouter une entrée donne un retour et onFeedbackShown l'efface`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onQuantityChange("100")

        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(AddFeedback(Creneau.DEJEUNER, 1), viewModel.state.value.feedback)

        viewModel.onFeedbackShown()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `deux ajouts enchaînés dans le même créneau donnent deux retours distincts`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { LocalDateTime.of(2026, 12, 27, 12, 0) },
        )
        viewModel.onOpen(Creneau.DEJEUNER)

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onQuantityChange("100")
        viewModel.onConfirmAdd()
        advanceUntilIdle()
        val premier = viewModel.state.value.feedback

        viewModel.onAlimentClick(yaourt)
        advanceUntilIdle()
        viewModel.onQuantityChange("125")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(AddFeedback(Creneau.DEJEUNER, 1), premier)
        assertEquals(AddFeedback(Creneau.DEJEUNER, 2), viewModel.state.value.feedback)
    }

    @Test
    fun `rouvrir l'écran d'ajout efface le retour précédent`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { LocalDateTime.of(2026, 12, 27, 12, 0) },
        )
        viewModel.onOpen(Creneau.DEJEUNER)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onQuantityChange("100")
        viewModel.onConfirmAdd()
        advanceUntilIdle()
        assertEquals(Creneau.DEJEUNER, viewModel.state.value.feedback?.creneau)

        viewModel.onOpen(Creneau.DEJEUNER)
        assertNull(viewModel.state.value.feedback)

        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onQuantityChange("100")
        viewModel.onConfirmAdd()
        advanceUntilIdle()
        viewModel.onOpenForScan()
        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `un ajout enchaîné garde le créneau et enregistre une nouvelle entrée`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            journal,
            dispatcher,
            clock = { LocalDateTime.of(2026, 12, 27, 12, 0) },
        )

        viewModel.onOpen(Creneau.DEJEUNER)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onQuantityChange("100")
        viewModel.onConfirmAdd()
        advanceUntilIdle()
        assertEquals("", viewModel.state.value.query)
        assertNull(viewModel.state.value.selectedAliment)
        assertNull(viewModel.state.value.selectedCreneau)
        assertEquals(AddFeedback(Creneau.DEJEUNER, 1), viewModel.state.value.feedback)

        viewModel.onAlimentClick(yaourt)
        advanceUntilIdle()

        assertEquals(Creneau.DEJEUNER, viewModel.state.value.selectedCreneau)
        viewModel.onQuantityChange("125")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(2, journal.enregistrees.size)
        assertTrue(journal.enregistrees.all { it.creneau == Creneau.DEJEUNER })
        assertEquals(listOf("ciqual:13005", "ciqual:19593"), journal.enregistrees.map { it.alimentId })
        assertEquals(2, journal.entreesDuJour(LocalDate.of(2026, 12, 27)).size)
    }

    @Test
    fun `une quantité invalide ou un ajout annulé ne donne pas de retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onQuantityChange("0")

        viewModel.onConfirmAdd()
        assertNull(viewModel.state.value.feedback)

        viewModel.onCancelAdd()
        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `ouvrir l'ajout depuis le plus central présélectionne le créneau selon l'heure`() =
        runTest(dispatcher) {
            val cas = listOf(
                LocalDateTime.of(2026, 12, 27, 4, 59) to Creneau.DINER,
                LocalDateTime.of(2026, 12, 27, 5, 0) to Creneau.PETIT_DEJEUNER,
                LocalDateTime.of(2026, 12, 27, 10, 59) to Creneau.PETIT_DEJEUNER,
                LocalDateTime.of(2026, 12, 27, 11, 0) to Creneau.DEJEUNER,
                LocalDateTime.of(2026, 12, 27, 14, 59) to Creneau.DEJEUNER,
                LocalDateTime.of(2026, 12, 27, 15, 0) to Creneau.COLLATION,
                LocalDateTime.of(2026, 12, 27, 18, 29) to Creneau.COLLATION,
                LocalDateTime.of(2026, 12, 27, 18, 30) to Creneau.DINER,
                LocalDateTime.of(2026, 12, 27, 23, 59) to Creneau.DINER,
            )
            cas.forEach { (instant, attendu) ->
                val viewModel = AddViewModel(
                    FakeAlimentRepository(emptyMap()),
                    FakeJournalRepository(),
                    dispatcher,
                    clock = { instant },
                )
                viewModel.onOpen()
                viewModel.onAlimentClick(banane)
                advanceUntilIdle()
                assertEquals(instant.toString(), attendu, viewModel.state.value.selectedCreneau)
            }
        }

    @Test
    fun `ouvrir l'ajout depuis une carte présélectionne son créneau`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { LocalDateTime.of(2026, 12, 27, 20, 0) },
        )

        viewModel.onOpen(Creneau.COLLATION)
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()

        assertEquals(Creneau.COLLATION, viewModel.state.value.selectedCreneau)
    }

    @Test
    fun `le créneau choisi dans une fiche reste celui des fiches suivantes de la session`() =
        runTest(dispatcher) {
            val journal = FakeJournalRepository()
            val viewModel = AddViewModel(
                FakeAlimentRepository(emptyMap()),
                journal,
                dispatcher,
                clock = { LocalDateTime.of(2026, 12, 27, 20, 0) },
            )

            viewModel.onOpen(Creneau.DEJEUNER)
            viewModel.onAlimentClick(banane)
            advanceUntilIdle()
            viewModel.onQuantityChange("100")
            viewModel.onConfirmAdd()
            advanceUntilIdle()
            assertEquals(Creneau.DEJEUNER, journal.enregistrees.single().creneau)

            viewModel.onAlimentClick(yaourt)
            advanceUntilIdle()
            assertEquals(Creneau.DEJEUNER, viewModel.state.value.selectedCreneau)

            viewModel.onCreneauChange(Creneau.COLLATION)
            viewModel.onCancelAdd()
            viewModel.onAlimentClick(banane)
            advanceUntilIdle()
            assertEquals(Creneau.COLLATION, viewModel.state.value.selectedCreneau)
        }

    @Test
    fun `ouvrir l'ajout depuis le scan garde le créneau choisi dans la session`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { LocalDateTime.of(2026, 12, 27, 20, 0) },
        )

        viewModel.onOpen(Creneau.DEJEUNER)
        viewModel.onCancelAdd()
        viewModel.onOpenForScan()
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()

        assertEquals(Creneau.DEJEUNER, viewModel.state.value.selectedCreneau)
    }

    @Test
    fun `ouvrir l'ajout depuis le scan sans session utilise le créneau de l'heure`() = runTest(dispatcher) {
        val viewModel = AddViewModel(
            FakeAlimentRepository(emptyMap()),
            FakeJournalRepository(),
            dispatcher,
            clock = { LocalDateTime.of(2026, 12, 27, 16, 0) },
        )

        viewModel.onOpenForScan()
        viewModel.onAlimentClick(banane)
        advanceUntilIdle()

        assertEquals(Creneau.COLLATION, viewModel.state.value.selectedCreneau)
    }

    @Test
    fun `champ vide charge les récents et les fréquents depuis le journal`() = runTest(dispatcher) {
        val aliments = (1..7).map { numero ->
            yaourt.copy(id = "aliment:$numero", nom = "Aliment $numero", nomNormalise = "aliment $numero")
        }
        val journal = FakeJournalRepository()
        (1..5).forEach { numero ->
            journal.enregistrerEntree(entree(aliments[numero - 1], dateAujourdHui.minusDays(numero.toLong())))
        }
        repeat(4) { index ->
            journal.enregistrerEntree(entree(aliments[5], dateAujourdHui.minusDays(10L + index)))
        }
        journal.enregistrerEntree(entree(aliments[6], dateAujourdHui.minusDays(40)))
        val viewModel = AddViewModel(
            FakeAlimentRepository(
                resultsByQuery = emptyMap(),
                alimentsParId = aliments.associateBy { it.id },
            ),
            journal,
            dispatcher,
            clock = { dateAujourdHui.atTime(12, 0) },
        )

        viewModel.onOpen()
        advanceUntilIdle()

        assertEquals(aliments.take(5), viewModel.state.value.recents)
        assertEquals(listOf(aliments[5]), viewModel.state.value.frequents)
    }

    @Test
    fun `une entrée sans aliment ne consomme pas les quotas de récents et de fréquents`() =
        runTest(dispatcher) {
            val aliments = (1..5).map { numero ->
                yaourt.copy(id = "aliment:$numero", nom = "Aliment $numero", nomNormalise = "aliment $numero")
            }
            val journal = FakeJournalRepository()
            repeat(3) { index ->
                journal.enregistrerEntree(
                    entree(banane, dateAujourdHui.minusDays(2L + index))
                        .copy(alimentId = "recette:1", alimentNom = "Gâteau"),
                )
            }
            aliments.forEach { aliment ->
                journal.enregistrerEntree(entree(aliment, dateAujourdHui.minusDays(5)))
            }
            val viewModel = AddViewModel(
                FakeAlimentRepository(
                    resultsByQuery = emptyMap(),
                    alimentsParId = aliments.associateBy { it.id },
                ),
                journal,
                dispatcher,
                clock = { dateAujourdHui.atTime(12, 0) },
            )

            viewModel.onOpen()
            advanceUntilIdle()

            assertEquals(aliments.reversed(), viewModel.state.value.recents)
            assertEquals(emptyList<Aliment>(), viewModel.state.value.frequents)
        }

    @Test
    fun `un aliment ajouté passe en tête des récents et sort des fréquents`() = runTest(dispatcher) {
        val aliments = (1..6).map { numero ->
            banane.copy(id = "aliment:$numero", nom = "Aliment $numero", nomNormalise = "aliment $numero")
        }
        val journal = FakeJournalRepository()
        (1..5).forEach { numero ->
            journal.enregistrerEntree(entree(aliments[numero - 1], dateAujourdHui.minusDays(numero.toLong())))
        }
        repeat(3) { index ->
            journal.enregistrerEntree(entree(aliments[5], dateAujourdHui.minusDays(10L + index)))
        }
        val ajoute = aliments[5]
        val viewModel = AddViewModel(
            FakeAlimentRepository(
                resultsByQuery = emptyMap(),
                alimentsParId = aliments.associateBy { it.id },
            ),
            journal,
            dispatcher,
            clock = { dateAujourdHui.atTime(12, 0) },
        )
        viewModel.onOpen()
        advanceUntilIdle()
        assertEquals(listOf(ajoute), viewModel.state.value.frequents)

        viewModel.onQueryChange("aliment 6")
        advanceUntilIdle()
        viewModel.onAlimentClick(ajoute)
        advanceUntilIdle()
        viewModel.onQuantityChange("100")
        viewModel.onConfirmAdd()
        advanceUntilIdle()

        assertEquals(listOf(ajoute, aliments[0], aliments[1], aliments[2], aliments[3]), viewModel.state.value.recents)
        assertEquals(listOf(aliments[4]), viewModel.state.value.frequents)
        assertEquals("", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())
    }

    @Test
    fun `les récents et les fréquents sont relus après relance de l'application`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val repository = FakeAlimentRepository(
            resultsByQuery = emptyMap(),
            alimentsParId = mapOf(banane.id to banane),
        )
        val horloge = { dateAujourdHui.atTime(12, 0) }
        val premier = AddViewModel(repository, journal, dispatcher, clock = horloge)
        premier.onOpen()
        advanceUntilIdle()
        premier.onAlimentClick(banane)
        advanceUntilIdle()
        premier.onQuantityChange("100")
        premier.onConfirmAdd()
        advanceUntilIdle()

        val second = AddViewModel(repository, journal, dispatcher, clock = horloge)
        second.onOpen()
        advanceUntilIdle()

        assertEquals(listOf(banane), second.state.value.recents)
        assertEquals(emptyList<Aliment>(), second.state.value.frequents)
    }

    @Test
    fun `saisir puis effacer le texte garde les listes pour les réafficher`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.enregistrerEntree(entree(yaourt, dateAujourdHui))
        val repository = FakeAlimentRepository(
            resultsByQuery = mapOf("yaourt" to listOf(yaourt)),
            alimentsParId = mapOf(yaourt.id to yaourt),
        )
        val viewModel = AddViewModel(
            repository,
            journal,
            dispatcher,
            clock = { dateAujourdHui.atTime(12, 0) },
        )
        viewModel.onOpen()
        advanceUntilIdle()

        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()
        assertEquals(listOf(yaourt), viewModel.state.value.results)
        assertEquals(listOf(yaourt), viewModel.state.value.recents)

        viewModel.onQueryChange("")
        assertTrue(viewModel.state.value.results.isEmpty())
        assertEquals(listOf(yaourt), viewModel.state.value.recents)
    }

    @Test
    fun `la quantité met à jour l'aperçu à chaque frappe`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), journal, dispatcher)
        viewModel.onAlimentClick(banane.copy(categorie = null))
        advanceUntilIdle()
        assertNull(viewModel.state.value.apercu)

        viewModel.onQuantityChange("150")
        assertEquals(Apport(131.4, 1.59, 29.55, null), viewModel.state.value.apercu)

        viewModel.onQuantityChange("200")
        assertEquals(Apport(175.2, 2.12, 39.4, null), viewModel.state.value.apercu)

        viewModel.onQuantityChange("abc")
        assertNull(viewModel.state.value.apercu)

        viewModel.onQuantityChange("0")
        assertNull(viewModel.state.value.apercu)

        viewModel.onQuantityChange("100")
        viewModel.onCreneauChange(Creneau.DEJEUNER)
        viewModel.onConfirmAdd()
        advanceUntilIdle()
        assertNull(viewModel.state.value.apercu)
    }

    @Test
    fun `changer d'unité met à jour l'aperçu`() = runTest(dispatcher) {
        val viewModel = AddViewModel(FakeAlimentRepository(emptyMap()), FakeJournalRepository(), dispatcher)
        viewModel.onAlimentClick(soda)
        advanceUntilIdle()
        assertEquals(Apport(84.0, 0.0, 21.2, 0.0), viewModel.state.value.apercu)

        viewModel.onQuantityChange("33")
        assertEquals(Apport(138.6, 0.0, 34.98, 0.0), viewModel.state.value.apercu)

        viewModel.onUniteChange(Unite.G)
        assertEquals("33", viewModel.state.value.quantityInput)
        assertEquals(42.0 * 33.0 / 100.0, viewModel.state.value.apercu?.kcal!!, 1e-9)

        viewModel.onUniteChange(Unite.CL)
        assertEquals(138.6, viewModel.state.value.apercu?.kcal!!, 1e-9)
    }

    private val dateAujourdHui: LocalDate = LocalDate.of(2026, 12, 31)

    private fun entree(aliment: Aliment, jour: LocalDate): Entree = Entree(
        jour = jour,
        creneau = Creneau.DEJEUNER,
        alimentId = aliment.id,
        alimentNom = aliment.nom,
        quantiteG = 100.0,
        kcalPour100g = aliment.kcal,
        proteinesPour100g = aliment.proteines,
        glucidesPour100g = aliment.glucides,
        lipidesPour100g = aliment.lipides,
    )

    private class FakeScanner(private val results: ArrayDeque<String?>) : ScannerCodeBarres {
        constructor(vararg results: String?) : this(ArrayDeque(results.toList()))

        var appels = 0

        override suspend fun scanner(): String? {
            appels += 1
            return results.removeFirstOrNull()
        }
    }

    private class FakeDepotCodesInconnus : DepotCodesInconnus {
        private val parCode = mutableMapOf<String, CodeInconnu>()

        override fun enregistrer(code: String, rencontre: LocalDateTime) {
            parCode[code] = CodeInconnu(code, rencontre)
        }

        override fun codes(): List<CodeInconnu> = parCode.values.sortedBy { it.code }
    }

    private class FakeAlimentRepository(
        private val resultsByQuery: Map<String, List<Aliment>>,
        private val alimentsParCode: Map<String, Aliment> = emptyMap(),
        private val alimentsParId: Map<String, Aliment> = emptyMap(),
    ) : DepotAliments {
        val queries = mutableListOf<String>()
        val codes = mutableListOf<String>()
        val portions = mutableMapOf<String, PortionPersonnelle>()
        val portionsEnregistrees = mutableListOf<PortionPersonnelle>()

        override fun trouverParId(id: String): Aliment? = alimentsParId[id]

        override fun trouverParCodeBarres(code: String): Aliment? {
            codes += code
            return alimentsParCode[code]
        }

        override fun rechercher(requete: String): List<Aliment> {
            queries += requete
            return resultsByQuery[requete].orEmpty()
        }

        override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = portions[alimentId]

        override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) {
            portions[portion.alimentId] = portion
            portionsEnregistrees += portion
        }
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

        override fun enregistrerCombinaison(combinaison: Combinaison): Long = 0L

        override fun modifierCombinaison(combinaison: Combinaison) = Unit

        override fun supprimerCombinaison(id: Long) = Unit

        override fun recettes(): List<Recette> = emptyList()

        override fun enregistrerRecette(recette: Recette): Long = 0L

        override fun modifierRecette(recette: Recette) = Unit

        override fun supprimerRecette(id: Long) = Unit
    }
}
