package fr.rjayez.supersmashcalorie.app.feature.preparation

import fr.rjayez.supersmashcalorie.app.data.aliments.DatabasePreparation
import fr.rjayez.supersmashcalorie.app.data.aliments.FOOD_DATABASE_NAME
import fr.rjayez.supersmashcalorie.app.data.aliments.FOOD_DATABASE_VERSION_NAME
import java.io.File
import java.io.IOException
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class PreparationViewModelTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `au premier lancement la préparation copie la base puis ouvre l'écran du Jour`() =
        runTest(dispatcher) {
            val database = File(folder.root, FOOD_DATABASE_NAME)
            var copies = 0
            val preparation = DatabasePreparation(database, { VERSION_BASE }) { target ->
                copies++
                target.writeText("database")
            }

            val viewModel = PreparationViewModel(preparation, dispatcher)
            assertEquals(PreparationState.InProgress, viewModel.state.value)
            assertEquals(0, copies)

            advanceUntilIdle()

            assertEquals(PreparationState.Ready, viewModel.state.value)
            assertEquals(1, copies)
            assertTrue(database.exists())
        }

    @Test
    fun `au lancement suivant la base existante donne directement l'écran du Jour`() =
        runTest(dispatcher) {
            val database = File(folder.root, FOOD_DATABASE_NAME).apply { writeText("database") }
            File(folder.root, FOOD_DATABASE_VERSION_NAME).writeText(VERSION_BASE)
            var copies = 0
            val preparation = DatabasePreparation(database, { VERSION_BASE }) { copies++ }

            val viewModel = PreparationViewModel(preparation, dispatcher)

            assertEquals(PreparationState.Ready, viewModel.state.value)
            assertEquals(0, copies)
            assertFalse(viewModel.state.value == PreparationState.InProgress)
        }

    @Test
    fun `une copie en échec affiche l'échec de la préparation`() = runTest(dispatcher) {
        val database = File(folder.root, FOOD_DATABASE_NAME)
        val preparation = DatabasePreparation(database, { VERSION_BASE }) { throw IOException("copy failure") }

        val viewModel = PreparationViewModel(preparation, dispatcher)
        assertEquals(PreparationState.InProgress, viewModel.state.value)

        advanceUntilIdle()

        assertEquals(PreparationState.Failed, viewModel.state.value)
        assertFalse(database.exists())
    }

    @Test
    fun `réessayer après un échec relance la préparation et ouvre l'écran du Jour si elle réussit`() =
        runTest(dispatcher) {
            val database = File(folder.root, FOOD_DATABASE_NAME)
            var tentatives = 0
            val preparation = DatabasePreparation(database, { VERSION_BASE }) { target ->
                tentatives++
                if (tentatives == 1) throw IOException("copy failure")
                target.writeText("database")
            }

            val viewModel = PreparationViewModel(preparation, dispatcher)
            advanceUntilIdle()
            assertEquals(PreparationState.Failed, viewModel.state.value)

            viewModel.retry()
            assertEquals(PreparationState.InProgress, viewModel.state.value)

            advanceUntilIdle()

            assertEquals(PreparationState.Ready, viewModel.state.value)
            assertEquals(2, tentatives)
            assertTrue(database.exists())
        }

    @Test
    fun `un nouvel échec après réessayer réaffiche l'échec`() = runTest(dispatcher) {
        val database = File(folder.root, FOOD_DATABASE_NAME)
        var tentatives = 0
        val preparation = DatabasePreparation(database, { VERSION_BASE }) {
            tentatives++
            throw IOException("copy failure")
        }

        val viewModel = PreparationViewModel(preparation, dispatcher)
        advanceUntilIdle()
        assertEquals(PreparationState.Failed, viewModel.state.value)

        viewModel.retry()
        assertEquals(PreparationState.InProgress, viewModel.state.value)
        advanceUntilIdle()

        assertEquals(PreparationState.Failed, viewModel.state.value)
        assertEquals(2, tentatives)
        assertFalse(database.exists())
    }

    @Test
    fun `réessayer est ignoré quand la préparation n'a pas échoué`() = runTest(dispatcher) {
        val database = File(folder.root, FOOD_DATABASE_NAME)
        var copies = 0
        val preparation = DatabasePreparation(database, { VERSION_BASE }) { target ->
            copies++
            target.writeText("database")
        }

        val viewModel = PreparationViewModel(preparation, dispatcher)
        viewModel.retry()
        assertEquals(PreparationState.InProgress, viewModel.state.value)
        advanceUntilIdle()
        assertEquals(PreparationState.Ready, viewModel.state.value)
        assertEquals(1, copies)

        viewModel.retry()
        advanceUntilIdle()
        assertEquals(PreparationState.Ready, viewModel.state.value)
        assertEquals(1, copies)
    }

    private companion object {
        const val VERSION_BASE = "empreinte-v1"
    }
}
