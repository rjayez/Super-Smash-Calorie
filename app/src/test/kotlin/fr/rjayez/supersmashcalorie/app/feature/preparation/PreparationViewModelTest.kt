package fr.rjayez.supersmashcalorie.app.feature.preparation

import fr.rjayez.supersmashcalorie.app.data.aliments.DatabasePreparation
import fr.rjayez.supersmashcalorie.app.data.aliments.FOOD_DATABASE_NAME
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
            val preparation = DatabasePreparation(database) { target ->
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
            var copies = 0
            val preparation = DatabasePreparation(database) { copies++ }

            val viewModel = PreparationViewModel(preparation, dispatcher)

            assertEquals(PreparationState.Ready, viewModel.state.value)
            assertEquals(0, copies)
            assertFalse(viewModel.state.value == PreparationState.InProgress)
        }

    @Test
    fun `une copie en échec affiche l'échec de la préparation`() = runTest(dispatcher) {
        val database = File(folder.root, FOOD_DATABASE_NAME)
        val preparation = DatabasePreparation(database) { throw IOException("copy failure") }

        val viewModel = PreparationViewModel(preparation, dispatcher)
        assertEquals(PreparationState.InProgress, viewModel.state.value)

        advanceUntilIdle()

        assertEquals(PreparationState.Failed, viewModel.state.value)
        assertFalse(database.exists())
    }
}
