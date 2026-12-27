package fr.rjayez.supersmashcalorie.app.feature.add

import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
        val viewModel = AddViewModel(repository, dispatcher)

        viewModel.onQueryChange("yaourt nature")

        assertEquals("yaourt nature", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())

        advanceUntilIdle()

        assertEquals(listOf(yaourt), viewModel.state.value.results)
        assertEquals(listOf("yaourt nature"), repository.queries)
    }

    @Test
    fun `une requête vide vide les résultats sans chercher`() = runTest(dispatcher) {
        val repository = FakeAlimentRepository(mapOf("yaourt" to listOf(yaourt)))
        val viewModel = AddViewModel(repository, dispatcher)
        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        viewModel.onQueryChange("   ")

        assertEquals("   ", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())
        assertEquals(listOf("yaourt"), repository.queries)
    }

    @Test
    fun `une nouvelle recherche remplace les résultats précédents`() = runTest(dispatcher) {
        val banane = yaourt.copy(id = "ciqual:13005", nom = "Banane", nomNormalise = "banane")
        val repository = FakeAlimentRepository(
            mapOf("yaourt" to listOf(yaourt), "banane" to listOf(banane)),
        )
        val viewModel = AddViewModel(repository, dispatcher)
        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        viewModel.onQueryChange("banane")
        advanceUntilIdle()

        assertEquals(listOf(banane), viewModel.state.value.results)
    }

    @Test
    fun `une recherche annulée n'écrit pas ses résultats`() = runTest(dispatcher) {
        val banane = yaourt.copy(id = "ciqual:13005", nom = "Banane", nomNormalise = "banane")
        lateinit var viewModel: AddViewModel
        val repository = object : DepotAliments {
            override fun trouverParId(id: String): Aliment? = null

            override fun rechercher(requete: String): List<Aliment> {
                if (requete == "yaourt") viewModel.onQueryChange("banane")
                return if (requete == "yaourt") listOf(yaourt) else listOf(banane)
            }
        }
        viewModel = AddViewModel(repository, dispatcher)

        viewModel.onQueryChange("yaourt")
        advanceUntilIdle()

        assertEquals(listOf(banane), viewModel.state.value.results)
    }

    private class FakeAlimentRepository(
        private val resultsByQuery: Map<String, List<Aliment>>,
    ) : DepotAliments {
        val queries = mutableListOf<String>()

        override fun trouverParId(id: String): Aliment? = null

        override fun rechercher(requete: String): List<Aliment> {
            queries += requete
            return resultsByQuery[requete].orEmpty()
        }
    }
}
