package fr.rjayez.supersmashcalorie.app.feature.profile

import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Sexe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class ProfileWeightViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val homme = Profil(
        sexe = Sexe.HOMME,
        age = 35,
        tailleCm = 175.0,
        poidsKg = 80.0,
        activite = NiveauActivite.LEGERE,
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
    fun `le chargement initial préremplit les champs et calcule l'objectif`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(homme), dispatcher)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(Sexe.HOMME, state.sexe)
        assertEquals("35", state.ageInput)
        assertEquals("175", state.tailleInput)
        assertEquals("80", state.poidsInput)
        assertEquals(NiveauActivite.LEGERE, state.activite)
        assertEquals("250", state.ecartInput)
        assertEquals(2120, state.objectifKcal)
    }

    @Test
    fun `sans profil enregistré les champs restent vides et l'objectif est nul`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), dispatcher)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertNull(state.sexe)
        assertEquals("", state.ageInput)
        assertEquals("", state.tailleInput)
        assertEquals("", state.poidsInput)
        assertEquals("250", state.ecartInput)
        assertNull(state.objectifKcal)
    }

    @Test
    fun `un profil décimal est prérempli sans zéro inutile`() = runTest(dispatcher) {
        val profil = Profil(Sexe.FEMME, 30, 165.5, 60.5, NiveauActivite.ACTIVE)
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(profil), dispatcher)

        advanceUntilIdle()

        assertEquals("165.5", viewModel.state.value.tailleInput)
        assertEquals("60.5", viewModel.state.value.poidsInput)
    }

    @Test
    fun `saisir un profil valide l'enregistre et affiche l'objectif`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()

        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onAgeChange("35")
        viewModel.onTailleChange("175")
        viewModel.onPoidsChange("80")
        viewModel.onActiviteChange(NiveauActivite.LEGERE)
        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(listOf(homme), depot.enregistres)
        assertEquals(2120, viewModel.state.value.objectifKcal)
        assertNull(viewModel.state.value.ecartError)
        assertNull(viewModel.state.value.sexeError)
    }

    @Test
    fun `une virgule décimale est acceptée pour la taille et le poids`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()

        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onAgeChange("35")
        viewModel.onTailleChange("175,5")
        viewModel.onPoidsChange("80,5")
        viewModel.onActiviteChange(NiveauActivite.LEGERE)
        viewModel.onSave()
        advanceUntilIdle()

        val enregistre = depot.enregistres.single()
        assertEquals(175.5, enregistre.tailleCm, 0.0)
        assertEquals(80.5, enregistre.poidsKg, 0.0)
        assertTrue(viewModel.state.value.objectifKcal!! > 0)
    }

    @Test
    fun `modifier le profil recalcule l'objectif et remplace le profil enregistré`() = runTest(dispatcher) {
        val depot = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()
        assertEquals(2120, viewModel.state.value.objectifKcal)

        viewModel.onPoidsChange("70")
        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(70.0, depot.enregistres.single().poidsKg, 0.0)
        assertEquals(70.0, depot.courant!!.poidsKg, 0.0)
        assertEquals(1983, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `un sexe manquant affiche l'erreur sans enregistrer`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()
        viewModel.onAgeChange("35")
        viewModel.onTailleChange("175")
        viewModel.onPoidsChange("80")

        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(ErreurProfil.SEXE_MANQUANT, viewModel.state.value.sexeError)
        assertTrue(depot.enregistres.isEmpty())
    }

    @Test
    fun `un âge invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()
        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onTailleChange("175")
        viewModel.onPoidsChange("80")

        listOf("", "0", "-3", "abc", "2.5").forEach { saisie ->
            viewModel.onAgeChange(saisie)
            viewModel.onSave()
            assertEquals("Saisie '$saisie'", ErreurProfil.AGE_INVALIDE, viewModel.state.value.ageError)
        }
        advanceUntilIdle()

        assertTrue(depot.enregistres.isEmpty())
        assertNull(viewModel.state.value.ecartError)
    }

    @Test
    fun `une taille invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()
        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onAgeChange("35")
        viewModel.onPoidsChange("80")

        listOf("", "0", "-1", "abc", "Infinity").forEach { saisie ->
            viewModel.onTailleChange(saisie)
            viewModel.onSave()
            assertEquals(
                "Saisie '$saisie'",
                ErreurProfil.TAILLE_INVALIDE,
                viewModel.state.value.tailleError,
            )
        }
        advanceUntilIdle()

        assertTrue(depot.enregistres.isEmpty())
    }

    @Test
    fun `un poids invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()
        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onAgeChange("35")
        viewModel.onTailleChange("175")

        listOf("", "0", "-1", "abc", "NaN").forEach { saisie ->
            viewModel.onPoidsChange(saisie)
            viewModel.onSave()
            assertEquals(
                "Saisie '$saisie'",
                ErreurProfil.POIDS_INVALIDE,
                viewModel.state.value.poidsError,
            )
        }
        advanceUntilIdle()

        assertTrue(depot.enregistres.isEmpty())
    }

    @Test
    fun `changer un champ efface son erreur affichée`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), dispatcher)
        advanceUntilIdle()

        viewModel.onSave()
        assertEquals(ErreurProfil.SEXE_MANQUANT, viewModel.state.value.sexeError)
        assertNull(viewModel.state.value.ageError)
        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onSave()
        viewModel.onAgeChange("abc")
        assertNull(viewModel.state.value.ageError)
        viewModel.onSave()
        assertNotNull(viewModel.state.value.ageError)
        viewModel.onAgeChange("35")
        viewModel.onTailleChange("0")
        viewModel.onPoidsChange("80")
        viewModel.onSave()
        assertNotNull(viewModel.state.value.tailleError)
        viewModel.onTailleChange("175")
        assertNull(viewModel.state.value.tailleError)
        viewModel.onEcartChange("abc")
        assertNull(viewModel.state.value.ecartError)
        viewModel.onSave()
        assertNotNull(viewModel.state.value.ecartError)
        viewModel.onEcartChange("250")
        assertNull(viewModel.state.value.ecartError)
        viewModel.onSave()
        assertNull(viewModel.state.value.sexeError)
        assertNull(viewModel.state.value.ageError)
        assertNull(viewModel.state.value.tailleError)
        assertNull(viewModel.state.value.poidsError)
        assertNull(viewModel.state.value.ecartError)
    }

    @Test
    fun `un écart non fini est refusé à l'enregistrement`() = runTest(dispatcher) {
        val profilInvalide = homme.copy(ecart = Double.NaN)
        val depot = FakeDepotProfil(profilInvalide)
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()

        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(ErreurProfil.ECART_INVALIDE, viewModel.state.value.ecartError)
        assertTrue(depot.enregistres.isEmpty())
    }

    @Test
    fun `modifier l'écart recalcule l'objectif et l'enregistre`() = runTest(dispatcher) {
        val depot = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()
        assertEquals(2120, viewModel.state.value.objectifKcal)

        viewModel.onEcartChange("150")
        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(150.0, depot.enregistres.single().ecart, 0.0)
        assertEquals(2220, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `un écart saisi invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val depot = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(depot, dispatcher)
        advanceUntilIdle()

        listOf("", "abc", "Infinity").forEach { saisie ->
            viewModel.onEcartChange(saisie)
            viewModel.onSave()
            assertEquals(
                "Saisie '$saisie'",
                ErreurProfil.ECART_INVALIDE,
                viewModel.state.value.ecartError,
            )
        }
        advanceUntilIdle()

        assertTrue(depot.enregistres.isEmpty())
    }

    private class FakeDepotProfil(var courant: Profil? = null) : DepotProfil {
        val enregistres = mutableListOf<Profil>()

        override fun profil(): Profil? = courant

        override fun enregistrerProfil(profil: Profil) {
            enregistres += profil
            courant = profil
        }
    }
}
