package fr.rjayez.supersmashcalorie.app.feature.recipes

import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ErreurRecette
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.UnitePortion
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
class RecipesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val farine = Aliment(
        id = "ciqual:4001",
        source = Source.CIQUAL,
        nom = "Farine de blé",
        nomNormalise = "farine de ble",
        marque = null,
        codeBarres = null,
        categorie = "céréales",
        kcal = 350.0,
        proteines = 10.0,
        glucides = 70.0,
        lipides = 2.0,
    )
    private val oeuf = Aliment(
        id = "ciqual:22000",
        source = Source.CIQUAL,
        nom = "Œuf",
        nomNormalise = "oeuf",
        marque = null,
        codeBarres = null,
        categorie = "œufs",
        kcal = 140.0,
        proteines = 12.0,
        glucides = 1.0,
        lipides = 10.0,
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
    fun `le chargement initial calcule les valeurs pour 100 g et le poids d'une part`() = runTest(dispatcher) {
        val journal = FakeJournalRepository().apply {
            recettes += recette(
                id = 1,
                ingredients = listOf(
                    Ingredient(farine.id, farine.nom, 400.0),
                    Ingredient(oeuf.id, oeuf.nom, 400.0),
                ),
            )
        }
        val viewModel = nouveauViewModel(journal)

        val item = viewModel.state.value.recettes.single()
        assertEquals(200.0, item.poidsPartG, 1e-9)
        assertEquals(245.0, item.valeursPour100g.kcal!!, 1e-9)
        assertEquals(490.0, item.valeursPart.kcal!!, 1e-9)
        assertEquals(item.valeursPour100g.kcal!! * 2.0, item.valeursPart.kcal!!, 1e-9)
    }

    @Test
    fun `créer une recette de deux ingrédients la retrouve dans la liste`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val aliments = FakeAlimentRepository(
            mapOf("farine" to listOf(farine), "oeuf" to listOf(oeuf)),
            alimentsParId(),
        )
        val viewModel = nouveauViewModel(journal, aliments)

        viewModel.onAddClick()
        viewModel.onEditorNomChange("Gâteau")
        ajouterIngredient(viewModel, "farine", farine, "400")
        ajouterIngredient(viewModel, "oeuf", oeuf, "400")
        viewModel.onEditorPoidsCuitChange("800")
        viewModel.onEditorNombrePartsChange("4")
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editor)
        val recette = journal.enregistrees.single()
        assertEquals(1L, recette.id)
        assertEquals("Gâteau", recette.nom)
        assertEquals(
            listOf(
                Ingredient(farine.id, farine.nom, 400.0),
                Ingredient(oeuf.id, oeuf.nom, 400.0),
            ),
            recette.ingredients,
        )
        assertEquals(800.0, recette.poidsCuitG, 0.0)
        assertEquals(4, recette.nombreParts)
        val item = viewModel.state.value.recettes.single()
        assertEquals(200.0, item.poidsPartG, 1e-9)
        assertEquals(245.0, item.valeursPour100g.kcal!!, 1e-9)
    }

    @Test
    fun `modifier une recette préremplit les champs puis met à jour la recette`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = recette(
            id = 7,
            ingredients = listOf(Ingredient(farine.id, farine.nom, 12.5)),
            poidsCuitG = 400.5,
        )
        journal.recettes += existante
        val viewModel = nouveauViewModel(
            journal,
            FakeAlimentRepository(mapOf("oeuf" to listOf(oeuf)), alimentsParId()),
        )

        viewModel.onEditClick(existante)
        val editor = viewModel.state.value.editor!!
        assertEquals("Gâteau", editor.nom)
        assertEquals("400,5", editor.poidsCuitInput)
        assertEquals("4", editor.nombrePartsInput)
        assertEquals(
            listOf(IngredientEditorUiState(farine.id, farine.nom, "12,5")),
            editor.ingredients,
        )
        viewModel.onEditorNomChange("Gâteau léger")
        viewModel.onEditorIngredientQuantiteChange(0, "300")
        ajouterIngredient(viewModel, "oeuf", oeuf, "100")
        viewModel.onEditorPoidsCuitChange("500")
        viewModel.onEditorNombrePartsChange("5")
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        val modifiee = journal.modifiees.single()
        assertEquals(7L, modifiee.id)
        assertEquals("Gâteau léger", modifiee.nom)
        assertEquals(
            listOf(
                Ingredient(farine.id, farine.nom, 300.0),
                Ingredient(oeuf.id, oeuf.nom, 100.0),
            ),
            modifiee.ingredients,
        )
        assertEquals(500.0, modifiee.poidsCuitG, 0.0)
        assertEquals(5, modifiee.nombreParts)
        assertEquals(100.0, viewModel.state.value.recettes.single().poidsPartG, 1e-9)
    }

    @Test
    fun `supprimer une recette la retire et ferme sa fiche, une autre garde sa fiche`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val premiere = recette(id = 1)
        val seconde = recette(id = 2, nom = "Soupe", ingredients = listOf(Ingredient(oeuf.id, oeuf.nom, 100.0)))
        journal.recettes += listOf(premiere, seconde)
        val viewModel = nouveauViewModel(journal)
        viewModel.onRecetteClick(viewModel.state.value.recettes.first { it.recette.id == 1L })

        viewModel.onDeleteClick(seconde)
        advanceUntilIdle()
        assertEquals(1L, viewModel.state.value.fiche!!.recette.id)
        assertEquals(listOf(premiere), viewModel.state.value.recettes.map { it.recette })

        viewModel.onDeleteClick(premiere)
        advanceUntilIdle()
        assertEquals(listOf(2L, 1L), journal.supprimees)
        assertTrue(viewModel.state.value.recettes.isEmpty())
        assertNull(viewModel.state.value.fiche)
    }

    @Test
    fun `ouvrir puis fermer une fiche garde la liste`() = runTest(dispatcher) {
        val journal = FakeJournalRepository().apply { recettes += recette(id = 1) }
        val viewModel = nouveauViewModel(journal)

        val item = viewModel.state.value.recettes.single()
        viewModel.onRecetteClick(item)
        assertEquals(item, viewModel.state.value.fiche)

        viewModel.onFicheClose()
        assertNull(viewModel.state.value.fiche)
        assertEquals(listOf(item), viewModel.state.value.recettes)
    }

    @Test
    fun `valider sans nom puis sans ingrédient affiche les erreurs sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        remplirRecetteValide(viewModel, nom = "   ")

        viewModel.onEditorConfirm()
        advanceUntilIdle()
        assertEquals(ErreurRecette.NOM_VIDE, viewModel.state.value.editor!!.validationError)

        viewModel.onEditorNomChange("Gâteau")
        viewModel.onEditorRemoveIngredient(0)
        viewModel.onEditorConfirm()
        advanceUntilIdle()
        assertEquals(ErreurRecette.SANS_INGREDIENT, viewModel.state.value.editor!!.validationError)
        assertTrue(journal.enregistrees.isEmpty())
        assertNotNull(viewModel.state.value.editor)
    }

    @Test
    fun `un poids cuit invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        remplirRecetteValide(viewModel)

        listOf("abc" to ErreurQuantite.NON_NUMERIQUE, "0" to ErreurQuantite.NON_POSITIVE, "" to ErreurQuantite.VIDE)
            .forEach { (saisie, erreur) ->
                viewModel.onEditorPoidsCuitChange(saisie)
                viewModel.onEditorConfirm()
                assertEquals("Saisie '$saisie'", erreur, viewModel.state.value.editor!!.poidsCuitError)
            }
        advanceUntilIdle()
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `un nombre de parts invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        remplirRecetteValide(viewModel)

        listOf("", "0", "-2", "abc", "2.5").forEach { saisie ->
            viewModel.onEditorNombrePartsChange(saisie)
            viewModel.onEditorConfirm()
            assertEquals(
                "Saisie '$saisie'",
                ErreurRecette.NOMBRE_PARTS_INVALIDE,
                viewModel.state.value.editor!!.nombrePartsError,
            )
        }
        advanceUntilIdle()
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `changer un champ efface son erreur affichée`() = runTest(dispatcher) {
        val viewModel = nouveauViewModel()
        remplirRecetteValide(viewModel)
        viewModel.onEditorNomChange("")
        viewModel.onEditorConfirm()
        assertEquals(ErreurRecette.NOM_VIDE, viewModel.state.value.editor!!.validationError)

        viewModel.onEditorNomChange("Gâteau")
        assertNull(viewModel.state.value.editor!!.validationError)

        viewModel.onEditorPoidsCuitChange("0")
        viewModel.onEditorConfirm()
        assertNotNull(viewModel.state.value.editor!!.poidsCuitError)
        viewModel.onEditorPoidsCuitChange("800")
        assertNull(viewModel.state.value.editor!!.poidsCuitError)

        viewModel.onEditorNombrePartsChange("0")
        viewModel.onEditorConfirm()
        assertEquals(ErreurRecette.NOMBRE_PARTS_INVALIDE, viewModel.state.value.editor!!.nombrePartsError)
        viewModel.onEditorNombrePartsChange("4")
        assertNull(viewModel.state.value.editor!!.nombrePartsError)

        viewModel.onEditorConfirm()
        advanceUntilIdle()
        assertNull(viewModel.state.value.editor)
        assertEquals(1, viewModel.state.value.recettes.size)
    }

    @Test
    fun `une quantité d'ingrédient invalide affiche l'erreur sur la ligne sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val existante = recette(
            id = 7,
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 400.0),
                Ingredient(oeuf.id, oeuf.nom, 100.0),
            ),
        )
        journal.recettes += existante
        val viewModel = nouveauViewModel(journal)
        viewModel.onEditClick(existante)
        viewModel.onEditorIngredientQuantiteChange(1, "abc")

        viewModel.onEditorConfirm()
        advanceUntilIdle()
        val ingredients = viewModel.state.value.editor!!.ingredients
        assertNull(ingredients[0].quantiteError)
        assertEquals(ErreurQuantite.NON_NUMERIQUE, ingredients[1].quantiteError)
        assertTrue(journal.modifiees.isEmpty())

        viewModel.onEditorIngredientQuantiteChange(1, "300")
        assertEquals("300", viewModel.state.value.editor!!.ingredients[1].quantiteInput)
        assertNull(viewModel.state.value.editor!!.ingredients[1].quantiteError)

        viewModel.onEditorIngredientQuantiteChange(3, "80")
        assertEquals("300", viewModel.state.value.editor!!.ingredients[1].quantiteInput)
    }

    @Test
    fun `annuler le dialogue ferme l'éditeur sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        remplirRecetteValide(viewModel)

        viewModel.onEditorCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editor)
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `la recherche dans l'éditeur remplit les résultats puis les vide si la requête est vide`() =
        runTest(dispatcher) {
            val aliments = FakeAlimentRepository(mapOf("farine" to listOf(farine)))
            val viewModel = nouveauViewModel(aliments = aliments)
            viewModel.onAddClick()

            viewModel.onEditorQueryChange("farine")
            advanceUntilIdle()
            assertEquals(listOf(farine), viewModel.state.value.editor!!.results)

            viewModel.onEditorQueryChange("   ")
            advanceUntilIdle()
            assertEquals("   ", viewModel.state.value.editor!!.query)
            assertTrue(viewModel.state.value.editor!!.results.isEmpty())
            assertEquals(listOf("farine"), aliments.queries)
        }

    @Test
    fun `une recherche annulée n'écrit pas ses résultats`() = runTest(dispatcher) {
        lateinit var viewModel: RecipesViewModel
        val aliments = object : DepotAliments {
            override fun trouverParId(id: String): Aliment? = null

            override fun trouverParCodeBarres(code: String): Aliment? = null

            override fun rechercher(requete: String): List<Aliment> {
                if (requete == "farine") viewModel.onEditorQueryChange("oeuf")
                return if (requete == "farine") listOf(farine) else listOf(oeuf)
            }

            override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

            override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
        }
        viewModel = nouveauViewModel(aliments = aliments)
        viewModel.onAddClick()

        viewModel.onEditorQueryChange("farine")
        advanceUntilIdle()

        assertEquals(listOf(oeuf), viewModel.state.value.editor!!.results)
    }

    @Test
    fun `ajouter un ingrédient avec une quantité invalide affiche l'erreur sans l'ajouter`() =
        runTest(dispatcher) {
            val viewModel = nouveauViewModel()
            viewModel.onAddClick()
            viewModel.onEditorAlimentClick(farine)

            listOf("abc" to ErreurQuantite.NON_NUMERIQUE, "0" to ErreurQuantite.NON_POSITIVE, "" to ErreurQuantite.VIDE)
                .forEach { (saisie, erreur) ->
                    viewModel.onEditorQuantityChange(saisie)
                    viewModel.onEditorAddIngredient()
                    assertEquals("Saisie '$saisie'", erreur, viewModel.state.value.editor!!.quantityError)
                }
            assertTrue(viewModel.state.value.editor!!.ingredients.isEmpty())
            assertEquals(farine, viewModel.state.value.editor!!.selectedAliment)

            viewModel.onEditorQuantityChange("100")
            assertEquals("100", viewModel.state.value.editor!!.quantityInput)
            assertNull(viewModel.state.value.editor!!.quantityError)
        }

    @Test
    fun `ajouter un ingrédient sans aliment sélectionné ne fait rien`() = runTest(dispatcher) {
        val viewModel = nouveauViewModel()
        viewModel.onAddClick()
        viewModel.onEditorQuantityChange("100")

        viewModel.onEditorAddIngredient()

        assertTrue(viewModel.state.value.editor!!.ingredients.isEmpty())
        assertNull(viewModel.state.value.editor!!.quantityError)
    }

    @Test
    fun `ajouter 150 g d'une recette au déjeuner crée une entrée figée dans ce créneau`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val recette = recette(
            id = 12,
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 400.0),
                Ingredient(oeuf.id, oeuf.nom, 400.0),
            ),
        )
        journal.recettes += recette
        val clock = { LocalDateTime.of(2026, 12, 30, 12, 0) }
        val viewModel = nouveauViewModel(journal, clock = clock)

        viewModel.onAjouterClick(recette)
        assertEquals(recette, viewModel.state.value.ajout!!.recette)
        assertEquals(UnitePortion.PARTS, viewModel.state.value.ajout!!.unite)
        assertEquals("1", viewModel.state.value.ajout!!.quantiteInput)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)
        viewModel.onAjoutUniteChange(UnitePortion.G)
        viewModel.onAjoutQuantiteChange("150")
        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.ajout)
        val entree = journal.entrees.single()
        assertEquals(LocalDate.of(2026, 12, 30), entree.jour)
        assertEquals(Creneau.DEJEUNER, entree.creneau)
        assertEquals("recette:12", entree.alimentId)
        assertEquals("Gâteau", entree.alimentNom)
        assertEquals(150.0, entree.quantiteG, 1e-9)
        assertEquals(245.0, entree.kcalPour100g!!, 1e-9)
        assertEquals(367.5, apport(entree).kcal!!, 1e-9)
        assertEquals(16.5, apport(entree).proteines!!, 1e-9)
        assertEquals(53.25, apport(entree).glucides!!, 1e-9)
        assertEquals(9.0, apport(entree).lipides!!, 1e-9)
    }

    @Test
    fun `ajouter 1 part d'une recette de 800 g en 4 parts donne les mêmes valeurs que 200 g`() =
        runTest(dispatcher) {
            val journal = FakeJournalRepository()
            val recette = recette(
                id = 12,
                ingredients = listOf(
                    Ingredient(farine.id, farine.nom, 400.0),
                    Ingredient(oeuf.id, oeuf.nom, 400.0),
                ),
            )
            val clock = { LocalDateTime.of(2026, 12, 30, 12, 0) }
            val viewModel = nouveauViewModel(journal, clock = clock)

            viewModel.onAjouterClick(recette)
            viewModel.onAjoutCreneauChange(Creneau.DINER)
            viewModel.onAjoutConfirm()
            advanceUntilIdle()
            viewModel.onAjouterClick(recette)
            viewModel.onAjoutCreneauChange(Creneau.DINER)
            viewModel.onAjoutUniteChange(UnitePortion.G)
            viewModel.onAjoutQuantiteChange("200")
            viewModel.onAjoutConfirm()
            advanceUntilIdle()

            assertEquals(2, journal.entrees.size)
            val part = journal.entrees[0]
            val grammes = journal.entrees[1]
            assertEquals(200.0, part.quantiteG, 1e-9)
            assertEquals(200.0, grammes.quantiteG, 1e-9)
            assertEquals(490.0, apport(part).kcal!!, 1e-9)
            assertEquals(apport(grammes), apport(part))
        }

    @Test
    fun `changer d'unité convertit la quantité saisie entre parts et grammes`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val recette = recette(id = 12)
        val viewModel = nouveauViewModel(journal)
        viewModel.onAjouterClick(recette)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)

        assertEquals("1", viewModel.state.value.ajout!!.quantiteInput)
        viewModel.onAjoutUniteChange(UnitePortion.G)
        assertEquals(UnitePortion.G, viewModel.state.value.ajout!!.unite)
        assertEquals("200", viewModel.state.value.ajout!!.quantiteInput)

        viewModel.onAjoutQuantiteChange("150")
        viewModel.onAjoutUniteChange(UnitePortion.PARTS)
        assertEquals(UnitePortion.PARTS, viewModel.state.value.ajout!!.unite)
        assertEquals("0,75", viewModel.state.value.ajout!!.quantiteInput)

        viewModel.onAjoutQuantiteChange("0,5")
        viewModel.onAjoutUniteChange(UnitePortion.PARTS)
        assertEquals("0,5", viewModel.state.value.ajout!!.quantiteInput)
        viewModel.onAjoutUniteChange(UnitePortion.G)
        assertEquals("100", viewModel.state.value.ajout!!.quantiteInput)
    }

    @Test
    fun `changer d'unité avec une quantité invalide garde la saisie et efface l'erreur`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val recette = recette(id = 12)
        val viewModel = nouveauViewModel(journal)
        viewModel.onAjouterClick(recette)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)
        viewModel.onAjoutQuantiteChange("abc")
        viewModel.onAjoutConfirm()
        assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.ajout!!.quantiteError)

        viewModel.onAjoutUniteChange(UnitePortion.G)

        assertEquals("abc", viewModel.state.value.ajout!!.quantiteInput)
        assertNull(viewModel.state.value.ajout!!.quantiteError)
    }

    @Test
    fun `une quantité de recette invalide affiche l'erreur typée sans ajouter d'entrée`() =
        runTest(dispatcher) {
            val journal = FakeJournalRepository()
            val recette = recette(id = 12)
            val viewModel = nouveauViewModel(journal)
            viewModel.onAjouterClick(recette)
            viewModel.onAjoutCreneauChange(Creneau.COLLATION)

            listOf(
                "" to ErreurQuantite.VIDE,
                "abc" to ErreurQuantite.NON_NUMERIQUE,
                "0" to ErreurQuantite.NON_POSITIVE,
            ).forEach { (saisie, erreur) ->
                viewModel.onAjoutQuantiteChange(saisie)
                viewModel.onAjoutConfirm()
                advanceUntilIdle()
                assertEquals("Saisie '$saisie'", erreur, viewModel.state.value.ajout!!.quantiteError)
            }
            assertTrue(journal.entrees.isEmpty())
            assertNotNull(viewModel.state.value.ajout)

            viewModel.onAjoutQuantiteChange("150")
            assertNull(viewModel.state.value.ajout!!.quantiteError)
        }

    @Test
    fun `supprimer une recette ne retire pas les entrées déjà ajoutées au jour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val recette = recette(id = 12)
        journal.recettes += recette
        val viewModel = nouveauViewModel(journal)
        viewModel.onAjouterClick(recette)
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)
        viewModel.onAjoutConfirm()
        advanceUntilIdle()
        assertEquals(1, journal.entrees.size)

        viewModel.onDeleteClick(recette)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.recettes.isEmpty())
        assertEquals(1, journal.entrees.size)
        assertEquals("recette:12", journal.entrees.single().alimentId)
    }

    @Test
    fun `deux validations successives n'ajoutent qu'une entrée et changer d'unité ou de créneau en cours ne fait rien`() =
        runTest(dispatcher) {
            val journal = FakeJournalRepository()
            val recette = recette(id = 12)
            val viewModel = nouveauViewModel(journal)
            viewModel.onAjouterClick(recette)
            viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)
            viewModel.onAjoutUniteChange(UnitePortion.G)
            viewModel.onAjoutQuantiteChange("150")

            viewModel.onAjoutConfirm()
            assertTrue(viewModel.state.value.ajout!!.enCours)
            viewModel.onAjoutConfirm()
            viewModel.onAjoutCreneauChange(Creneau.DINER)
            viewModel.onAjoutUniteChange(UnitePortion.PARTS)
            viewModel.onAjoutQuantiteChange("80")
            advanceUntilIdle()

            assertNull(viewModel.state.value.ajout)
            val entree = journal.entrees.single()
            assertEquals(Creneau.DEJEUNER, entree.creneau)
            assertEquals(150.0, entree.quantiteG, 1e-9)
        }

    @Test
    fun `annuler pendant l'enregistrement garde le dialogue fermé et enregistre l'entrée`() =
        runTest(dispatcher) {
            val journal = FakeJournalRepository()
            val recette = recette(id = 12)
            val viewModel = nouveauViewModel(journal)
            viewModel.onAjouterClick(recette)
            viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)

            viewModel.onAjoutConfirm()
            viewModel.onAjoutCancel()
            advanceUntilIdle()

            assertNull(viewModel.state.value.ajout)
            assertEquals(1, journal.entrees.size)
        }

    @Test
    fun `valider l'ajout sans créneau ne fait rien et annuler ferme le dialogue`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val recette = recette(id = 12)
        val viewModel = nouveauViewModel(journal)
        viewModel.onAjouterClick(recette)
        viewModel.onAjoutQuantiteChange("150")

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
    fun `les actions d'ajout de recette sans dialogue ouvert ne font rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)

        viewModel.onAjoutCreneauChange(Creneau.DINER)
        viewModel.onAjoutUniteChange(UnitePortion.G)
        viewModel.onAjoutQuantiteChange("150")
        viewModel.onAjoutConfirm()
        viewModel.onAjoutCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.ajout)
        assertTrue(journal.entrees.isEmpty())
    }

    @Test
    fun `les actions sur l'éditeur sans dialogue ouvert ne font rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)

        viewModel.onEditorNomChange("Gâteau")
        viewModel.onEditorPoidsCuitChange("800")
        viewModel.onEditorNombrePartsChange("4")
        viewModel.onEditorQueryChange("farine")
        viewModel.onEditorAlimentClick(farine)
        viewModel.onEditorQuantityChange("100")
        viewModel.onEditorAddIngredient()
        viewModel.onEditorIngredientQuantiteChange(0, "80")
        viewModel.onEditorRemoveIngredient(0)
        viewModel.onEditorConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editor)
        assertTrue(journal.enregistrees.isEmpty())
    }

    @Test
    fun `enregistrer une recette donne un retour et onFeedbackShown l'efface`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        remplirRecetteValide(viewModel)

        viewModel.onEditorConfirm()
        assertEquals(ActionFeedback.RECETTE_ENREGISTREE, viewModel.state.value.feedback)
        advanceUntilIdle()
        assertEquals(ActionFeedback.RECETTE_ENREGISTREE, viewModel.state.value.feedback)

        viewModel.onFeedbackShown()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `enregistrer une recette invalide ne donne pas de retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        viewModel.onAddClick()

        viewModel.onEditorConfirm()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `ajouter une recette à un créneau donne un retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = nouveauViewModel(journal)
        viewModel.onAjouterClick(recette(id = 12))
        viewModel.onAjoutCreneauChange(Creneau.DEJEUNER)

        viewModel.onAjoutConfirm()
        advanceUntilIdle()

        assertEquals(ActionFeedback.RECETTE_AJOUTEE, viewModel.state.value.feedback)
    }

    @Test
    fun `supprimer une recette donne un retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val recette = recette(id = 12)
        journal.recettes += recette
        val viewModel = nouveauViewModel(journal)

        viewModel.onDeleteClick(recette)
        advanceUntilIdle()

        assertEquals(ActionFeedback.RECETTE_SUPPRIMEE, viewModel.state.value.feedback)
    }

    private fun recette(
        id: Long = 0,
        nom: String = "Gâteau",
        ingredients: List<Ingredient> = listOf(Ingredient(farine.id, farine.nom, 400.0)),
        poidsCuitG: Double = 800.0,
        nombreParts: Int = 4,
    ): Recette = Recette(id, nom, ingredients, poidsCuitG, nombreParts)

    private fun TestScope.nouveauViewModel(
        journal: FakeJournalRepository = FakeJournalRepository(),
        aliments: DepotAliments = FakeAlimentRepository(alimentsParId = alimentsParId()),
        clock: () -> LocalDateTime = { LocalDateTime.of(2026, 12, 30, 12, 0) },
    ): RecipesViewModel {
        val viewModel = RecipesViewModel(journal, aliments, dispatcher, clock)
        advanceUntilIdle()
        return viewModel
    }

    private suspend fun TestScope.remplirRecetteValide(
        viewModel: RecipesViewModel,
        nom: String = "Gâteau",
    ) {
        viewModel.onAddClick()
        viewModel.onEditorNomChange(nom)
        ajouterIngredient(viewModel, "farine", farine, "400")
        viewModel.onEditorPoidsCuitChange("800")
        viewModel.onEditorNombrePartsChange("4")
    }

    private suspend fun TestScope.ajouterIngredient(
        viewModel: RecipesViewModel,
        requete: String,
        aliment: Aliment,
        quantite: String,
    ) {
        viewModel.onEditorQueryChange(requete)
        advanceUntilIdle()
        viewModel.onEditorAlimentClick(aliment)
        viewModel.onEditorQuantityChange(quantite)
        viewModel.onEditorAddIngredient()
    }

    private fun alimentsParId(): Map<String, Aliment> = mapOf(farine.id to farine, oeuf.id to oeuf)

    private class FakeAlimentRepository(
        private val resultsByQuery: Map<String, List<Aliment>> = emptyMap(),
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
        val recettes = mutableListOf<Recette>()
        val entrees = mutableListOf<Entree>()
        val enregistrees = mutableListOf<Recette>()
        val modifiees = mutableListOf<Recette>()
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

        override fun combinaisons(): List<Combinaison> = emptyList()

        override fun enregistrerCombinaison(combinaison: Combinaison): Long = 0L

        override fun modifierCombinaison(combinaison: Combinaison) = Unit

        override fun supprimerCombinaison(id: Long) = Unit

        override fun recettes(): List<Recette> = recettes.toList()

        override fun enregistrerRecette(recette: Recette): Long {
            val id = nextId++
            enregistrees += recette.copy(id = id)
            recettes += recette.copy(id = id)
            return id
        }

        override fun modifierRecette(recette: Recette) {
            modifiees += recette
            val index = recettes.indexOfFirst { it.id == recette.id }
            if (index >= 0) recettes[index] = recette
        }

        override fun supprimerRecette(id: Long) {
            supprimees += id
            recettes.removeAll { it.id == id }
        }
    }
}
