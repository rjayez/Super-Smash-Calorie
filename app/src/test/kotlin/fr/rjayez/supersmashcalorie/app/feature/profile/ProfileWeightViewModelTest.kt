package fr.rjayez.supersmashcalorie.app.feature.profile

import fr.rjayez.supersmashcalorie.app.data.preferences.InMemoryAdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.ErreurPesee
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.SensAjustement
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.objectifCalorique
import java.time.LocalDate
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
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(homme), FakeDepotPoids(), dispatcher)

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
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), FakeDepotPoids(), dispatcher)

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
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(profil), FakeDepotPoids(), dispatcher)

        advanceUntilIdle()

        assertEquals("165,5", viewModel.state.value.tailleInput)
        assertEquals("60,5", viewModel.state.value.poidsInput)
    }

    @Test
    fun `saisir un profil valide l'enregistre et affiche l'objectif`() = runTest(dispatcher) {
        val depot = FakeDepotProfil()
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
        advanceUntilIdle()

        viewModel.onSave()
        advanceUntilIdle()

        assertEquals(ErreurProfil.ECART_INVALIDE, viewModel.state.value.ecartError)
        assertTrue(depot.enregistres.isEmpty())
    }

    @Test
    fun `modifier l'écart recalcule l'objectif et l'enregistre`() = runTest(dispatcher) {
        val depot = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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
        val viewModel = ProfileWeightViewModel(depot, FakeDepotPoids(), dispatcher)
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

    @Test
    fun `le chargement initial affiche l'historique des Pesées et la date du jour`() = runTest(dispatcher) {
        val aujourdhui = LocalDate.of(2026, 12, 30)
        val pesees = listOf(
            Pesee(id = 1, date = aujourdhui.minusDays(14), poidsKg = 80.0),
            Pesee(id = 2, date = aujourdhui.minusDays(7), poidsKg = 79.75),
            Pesee(id = 3, date = aujourdhui, poidsKg = 79.5),
        )
        val viewModel = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            FakeDepotPoids(pesees),
            dispatcher,
        ) { aujourdhui }

        advanceUntilIdle()

        assertEquals(pesees, viewModel.state.value.pesees)
        assertEquals(-0.25, viewModel.state.value.tendance!!, 1e-9)
        assertEquals("2026-12-30", viewModel.state.value.datePeseeInput)
    }

    @Test
    fun `avec moins de trois Pesées sur 21 jours aucune tendance n'est affichée`() = runTest(dispatcher) {
        val aujourdhui = LocalDate.of(2026, 12, 30)
        val pesees = listOf(
            Pesee(id = 1, date = aujourdhui.minusDays(7), poidsKg = 80.0),
            Pesee(id = 2, date = aujourdhui, poidsKg = 79.0),
        )
        val viewModel = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            FakeDepotPoids(pesees),
            dispatcher,
        ) { aujourdhui }

        advanceUntilIdle()

        assertEquals(pesees, viewModel.state.value.pesees)
        assertNull(viewModel.state.value.tendance)
    }

    @Test
    fun `ajouter une Pesée valide l'enregistre et met à jour l'historique et la tendance`() = runTest(
        dispatcher,
    ) {
        val aujourdhui = LocalDate.of(2026, 12, 30)
        val depotPoids = FakeDepotPoids(
            listOf(
                Pesee(id = 1, date = aujourdhui.minusDays(14), poidsKg = 80.0),
                Pesee(id = 2, date = aujourdhui.minusDays(7), poidsKg = 79.75),
            ),
        )
        val viewModel = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            depotPoids,
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()
        assertNull(viewModel.state.value.tendance)

        viewModel.onDatePeseeChange("2026-12-30")
        viewModel.onPoidsPeseeChange("79,5")
        viewModel.onAjouterPesee()
        advanceUntilIdle()

        val enregistree = depotPoids.enregistrees.single()
        assertEquals(aujourdhui, enregistree.date)
        assertEquals(79.5, enregistree.poidsKg, 0.0)
        assertEquals(3, viewModel.state.value.pesees.size)
        assertEquals(-0.25, viewModel.state.value.tendance!!, 1e-9)
        assertEquals("", viewModel.state.value.poidsPeseeInput)
        assertNull(viewModel.state.value.datePeseeError)
        assertNull(viewModel.state.value.poidsPeseeError)
    }

    @Test
    fun `une Pesée invalide affiche l'erreur typée sans enregistrer`() = runTest(dispatcher) {
        val depotPoids = FakeDepotPoids()
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), depotPoids, dispatcher)
        advanceUntilIdle()

        viewModel.onDatePeseeChange("30/12/2026")
        viewModel.onPoidsPeseeChange("72")
        viewModel.onAjouterPesee()
        assertEquals(ErreurPesee.DATE_INVALIDE, viewModel.state.value.datePeseeError)
        assertNull(viewModel.state.value.poidsPeseeError)

        viewModel.onDatePeseeChange("2026-12-30")
        viewModel.onPoidsPeseeChange("0")
        viewModel.onAjouterPesee()
        assertEquals(ErreurPesee.POIDS_INVALIDE, viewModel.state.value.poidsPeseeError)
        assertNull(viewModel.state.value.datePeseeError)
        advanceUntilIdle()

        assertTrue(depotPoids.enregistrees.isEmpty())
    }

    @Test
    fun `changer un champ de Pesée efface son erreur affichée`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), FakeDepotPoids(), dispatcher)
        advanceUntilIdle()

        viewModel.onDatePeseeChange("abc")
        viewModel.onPoidsPeseeChange("72")
        viewModel.onAjouterPesee()
        assertNotNull(viewModel.state.value.datePeseeError)
        viewModel.onDatePeseeChange("2026-12-30")
        assertNull(viewModel.state.value.datePeseeError)

        viewModel.onPoidsPeseeChange("abc")
        viewModel.onAjouterPesee()
        assertNotNull(viewModel.state.value.poidsPeseeError)
        viewModel.onPoidsPeseeChange("72")
        assertNull(viewModel.state.value.poidsPeseeError)
    }

    @Test
    fun `enregistrer un profil valide donne un retour et onFeedbackShown l'efface`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), FakeDepotPoids(), dispatcher)
        advanceUntilIdle()
        viewModel.onSexeChange(Sexe.HOMME)
        viewModel.onAgeChange("35")
        viewModel.onTailleChange("175")
        viewModel.onPoidsChange("80")

        viewModel.onSave()
        assertEquals(ActionFeedback.PROFIL_ENREGISTRE, viewModel.state.value.feedback)
        advanceUntilIdle()
        assertEquals(ActionFeedback.PROFIL_ENREGISTRE, viewModel.state.value.feedback)

        viewModel.onFeedbackShown()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `un profil invalide ne donne pas de retour`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), FakeDepotPoids(), dispatcher)
        advanceUntilIdle()

        viewModel.onSave()
        advanceUntilIdle()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `ajouter une Pesée valide donne un retour`() = runTest(dispatcher) {
        val aujourdhui = LocalDate.of(2026, 12, 30)
        val viewModel = ProfileWeightViewModel(
            FakeDepotProfil(),
            FakeDepotPoids(),
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()
        viewModel.onDatePeseeChange("2026-12-30")
        viewModel.onPoidsPeseeChange("79,5")

        viewModel.onAjouterPesee()
        advanceUntilIdle()

        assertEquals(ActionFeedback.PESEE_AJOUTEE, viewModel.state.value.feedback)
    }

    @Test
    fun `une Pesée invalide ne donne pas de retour`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(), FakeDepotPoids(), dispatcher)
        advanceUntilIdle()
        viewModel.onDatePeseeChange("30/12/2026")
        viewModel.onPoidsPeseeChange("72")

        viewModel.onAjouterPesee()
        advanceUntilIdle()

        assertNull(viewModel.state.value.feedback)
    }

    private val aujourdhui = LocalDate.of(2026, 12, 30)

    private fun pesees(poids: List<Double>): List<Pesee> = poids.mapIndexed { index, kg ->
        Pesee(
            id = (index + 1).toLong(),
            date = aujourdhui.minusDays((poids.size - 1 - index) * 7L),
            poidsKg = kg,
        )
    }

    @Test
    fun `une perte trop lente affiche une proposition en attente sans modifier le Profil`() = runTest(
        dispatcher,
    ) {
        val depotProfil = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(
            depotProfil,
            FakeDepotPoids(pesees(listOf(80.0, 80.0, 80.0))),
            dispatcher,
        ) { aujourdhui }

        advanceUntilIdle()

        val state = viewModel.state.value
        assertNotNull(state.proposition)
        assertEquals(SensAjustement.BAISSER_OBJECTIF, state.proposition!!.sens)
        assertEquals(350.0, state.proposition!!.nouvelEcart, 0.0)
        assertEquals(2020, state.proposition!!.nouvelObjectif)
        assertTrue(state.propositionPopupVisible)
        assertEquals(2120, state.objectifKcal)
        assertTrue(depotProfil.enregistres.isEmpty())
        assertEquals(250.0, depotProfil.courant!!.ecart, 0.0)
    }

    @Test
    fun `accepter la proposition enregistre le nouvel Écart et recalcule l'objectif`() = runTest(dispatcher) {
        val depotProfil = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(
            depotProfil,
            FakeDepotPoids(pesees(listOf(80.0, 80.0, 80.0))),
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()

        viewModel.onAccepterProposition()
        advanceUntilIdle()

        val enregistre = depotProfil.enregistres.single()
        assertEquals(350.0, enregistre.ecart, 0.0)
        assertEquals(2020, objectifCalorique(enregistre))
        assertNull(viewModel.state.value.proposition)
        assertFalse(viewModel.state.value.propositionPopupVisible)
        assertEquals("350", viewModel.state.value.ecartInput)
        assertEquals(2020, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `accepter une proposition de hausse enregistre l'Écart diminué et l'objectif plus haut`() = runTest(
        dispatcher,
    ) {
        val depotProfil = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(
            depotProfil,
            FakeDepotPoids(pesees(listOf(80.0, 79.25, 78.5))),
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()
        assertEquals(SensAjustement.AUGMENTER_OBJECTIF, viewModel.state.value.proposition!!.sens)

        viewModel.onAccepterProposition()
        advanceUntilIdle()

        assertEquals(150.0, depotProfil.enregistres.single().ecart, 0.0)
        assertEquals("150", viewModel.state.value.ecartInput)
        assertEquals(2220, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `refuser la proposition ne change ni l'Écart ni l'objectif`() = runTest(dispatcher) {
        val depotProfil = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(
            depotProfil,
            FakeDepotPoids(pesees(listOf(80.0, 80.0, 80.0))),
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()
        assertEquals(2120, viewModel.state.value.objectifKcal)

        viewModel.onRefuserProposition()
        advanceUntilIdle()

        assertNull(viewModel.state.value.proposition)
        assertFalse(viewModel.state.value.propositionPopupVisible)
        assertEquals("250", viewModel.state.value.ecartInput)
        assertEquals(2120, viewModel.state.value.objectifKcal)
        assertTrue(depotProfil.enregistres.isEmpty())
        assertEquals(250.0, depotProfil.courant!!.ecart, 0.0)
    }

    @Test
    fun `plus tard masque la popup et laisse la proposition en attente`() = runTest(dispatcher) {
        val viewModel = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            FakeDepotPoids(pesees(listOf(80.0, 80.0, 80.0))),
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()
        assertTrue(viewModel.state.value.propositionPopupVisible)

        viewModel.onPlusTardProposition()

        assertFalse(viewModel.state.value.propositionPopupVisible)
        assertNotNull(viewModel.state.value.proposition)
        assertEquals(2120, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `sans proposition les actions d'ajustement ne changent rien`() = runTest(dispatcher) {
        val depotProfil = FakeDepotProfil(homme)
        val viewModel = ProfileWeightViewModel(depotProfil, FakeDepotPoids(), dispatcher) { aujourdhui }
        advanceUntilIdle()
        assertNull(viewModel.state.value.proposition)

        viewModel.onAccepterProposition()
        viewModel.onRefuserProposition()
        viewModel.onPlusTardProposition()
        advanceUntilIdle()

        assertEquals(2120, viewModel.state.value.objectifKcal)
        assertEquals("250", viewModel.state.value.ecartInput)
        assertTrue(depotProfil.enregistres.isEmpty())
    }

    @Test
    fun `avec un objectif au Plancher aucune proposition n'est affichée`() = runTest(dispatcher) {
        val femmeAuPlancher = Profil(
            sexe = Sexe.FEMME,
            age = 40,
            tailleCm = 160.0,
            poidsKg = 50.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        val viewModel = ProfileWeightViewModel(
            FakeDepotProfil(femmeAuPlancher),
            FakeDepotPoids(pesees(listOf(50.0, 50.0, 50.0))),
            dispatcher,
        ) { aujourdhui }

        advanceUntilIdle()

        assertNull(viewModel.state.value.proposition)
        assertFalse(viewModel.state.value.propositionPopupVisible)
        assertEquals(1200, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `ajouter une Pesée calcule la proposition sans rouvrir la popup`() = runTest(dispatcher) {
        val depotPoids = FakeDepotPoids(
            listOf(
                Pesee(id = 1, date = aujourdhui.minusDays(14), poidsKg = 80.0),
                Pesee(id = 2, date = aujourdhui.minusDays(7), poidsKg = 80.0),
            ),
        )
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(homme), depotPoids, dispatcher) {
            aujourdhui
        }
        advanceUntilIdle()
        assertNull(viewModel.state.value.proposition)

        viewModel.onDatePeseeChange("2026-12-30")
        viewModel.onPoidsPeseeChange("80")
        viewModel.onAjouterPesee()
        advanceUntilIdle()

        assertNotNull(viewModel.state.value.proposition)
        assertEquals(SensAjustement.BAISSER_OBJECTIF, viewModel.state.value.proposition!!.sens)
        assertFalse(viewModel.state.value.propositionPopupVisible)
    }

    @Test
    fun `après un refus une nouvelle Pesée permet une nouvelle proposition`() = runTest(dispatcher) {
        val depotPoids = FakeDepotPoids(pesees(listOf(80.0, 80.0, 80.0)))
        val viewModel = ProfileWeightViewModel(FakeDepotProfil(homme), depotPoids, dispatcher) {
            aujourdhui
        }
        advanceUntilIdle()
        viewModel.onRefuserProposition()
        assertNull(viewModel.state.value.proposition)

        viewModel.onSave()
        advanceUntilIdle()
        assertNull(viewModel.state.value.proposition)

        viewModel.onDatePeseeChange("2026-12-30")
        viewModel.onPoidsPeseeChange("80")
        viewModel.onAjouterPesee()
        advanceUntilIdle()

        assertNotNull(viewModel.state.value.proposition)
        assertFalse(viewModel.state.value.propositionPopupVisible)
    }

    @Test
    fun `accepter la proposition ne fait rien si le Profil a disparu`() = runTest(dispatcher) {
        var lecture = 0
        val depotProfil = object : DepotProfil {
            val enregistres = mutableListOf<Profil>()

            override fun profil(): Profil? {
                lecture += 1
                return if (lecture == 1) homme else null
            }

            override fun enregistrerProfil(profil: Profil) {
                enregistres += profil
            }
        }
        val viewModel = ProfileWeightViewModel(
            depotProfil,
            FakeDepotPoids(pesees(listOf(80.0, 80.0, 80.0))),
            dispatcher,
        ) { aujourdhui }
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.proposition)

        viewModel.onAccepterProposition()
        advanceUntilIdle()

        assertTrue(depotProfil.enregistres.isEmpty())
        assertNotNull(viewModel.state.value.proposition)
        assertEquals("250", viewModel.state.value.ecartInput)
        assertEquals(2120, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `une décision est conservée au lancement suivant jusqu'à la prochaine Pesée`() = runTest(
        dispatcher,
    ) {
        val store = InMemoryAdjustmentProposalStore()
        val pesees = pesees(listOf(80.0, 80.0, 80.0))
        val premier = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            FakeDepotPoids(pesees),
            dispatcher,
            store,
        ) { aujourdhui }
        advanceUntilIdle()
        assertNotNull(premier.state.value.proposition)

        premier.onRefuserProposition()
        advanceUntilIdle()

        val second = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            FakeDepotPoids(pesees),
            dispatcher,
            store,
        ) { aujourdhui }
        advanceUntilIdle()
        assertNull(second.state.value.proposition)
        assertFalse(second.state.value.propositionPopupVisible)
        assertEquals(2120, second.state.value.objectifKcal)

        second.onPoidsPeseeChange("80")
        second.onAjouterPesee()
        advanceUntilIdle()

        assertNotNull(second.state.value.proposition)
        assertEquals(SensAjustement.BAISSER_OBJECTIF, second.state.value.proposition!!.sens)
    }

    @Test
    fun `après une acceptation aucune nouvelle proposition n'est faite avant la prochaine Pesée`() = runTest(
        dispatcher,
    ) {
        val store = InMemoryAdjustmentProposalStore()
        val pesees = pesees(listOf(80.0, 80.0, 80.0))
        val premier = ProfileWeightViewModel(
            FakeDepotProfil(homme),
            FakeDepotPoids(pesees),
            dispatcher,
            store,
        ) { aujourdhui }
        advanceUntilIdle()

        premier.onAccepterProposition()
        advanceUntilIdle()

        val second = ProfileWeightViewModel(
            FakeDepotProfil(homme.copy(ecart = 350.0)),
            FakeDepotPoids(pesees),
            dispatcher,
            store,
        ) { aujourdhui }
        advanceUntilIdle()

        assertNull(second.state.value.proposition)
        assertEquals(2020, second.state.value.objectifKcal)
    }

    private class FakeDepotPoids(initial: List<Pesee> = emptyList()) : DepotPoids {
        val enregistrees = mutableListOf<Pesee>()
        private var stockees = initial.toList()

        override fun pesees(): List<Pesee> = stockees

        override fun enregistrerPesee(pesee: Pesee): Long {
            val id = (stockees.maxOfOrNull { it.id } ?: 0L) + 1L
            enregistrees += pesee
            stockees = stockees + pesee.copy(id = id)
            return id
        }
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
