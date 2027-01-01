package fr.rjayez.supersmashcalorie.app.feature.day

import fr.rjayez.supersmashcalorie.app.ui.ActionFeedback
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.ObjectifsMacros
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val jour = LocalDate.of(2026, 12, 27)
    private val midi = { LocalDateTime.of(2026, 12, 27, 12, 0) }

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `le chargement initial répartit les entrées du jour par créneau avec leur total`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += entree(id = 2, creneau = Creneau.DEJEUNER, nom = "Yaourt", quantiteG = 125.0, kcal = 50.1)
        journal.entrees += entree(id = 3, creneau = Creneau.DINER, nom = "Pomme", quantiteG = 150.0, kcal = null)
        journal.entrees += entree(id = 4, creneau = Creneau.DINER, nom = "Demain", quantiteG = 100.0, kcal = 10.0, jour = jour.plusDays(1))
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(jour, state.jour)
        assertEquals(Creneau.entries, state.creneaux.map { it.creneau })
        assertEquals(listOf(jour), journal.joursConsultes)

        val dejeuner = state.creneaux.first { it.creneau == Creneau.DEJEUNER }
        assertEquals(listOf("Banane", "Yaourt"), dejeuner.entrees.map { it.entree.alimentNom })
        assertEquals(89.0 + 50.1 * 1.25, dejeuner.total.kcal!!, 1e-9)

        val diner = state.creneaux.first { it.creneau == Creneau.DINER }
        assertEquals(listOf("Pomme"), diner.entrees.map { it.entree.alimentNom })
        assertNull(diner.total.kcal)
        assertNull(diner.entrees.single().apport.kcal)

        val petitDejeuner = state.creneaux.first { it.creneau == Creneau.PETIT_DEJEUNER }
        assertTrue(petitDejeuner.entrees.isEmpty())
        assertEquals(0.0, petitDejeuner.total.kcal!!, 0.0)
    }

    @Test
    fun `le total du jour est la somme des totaux de tous les créneaux`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.PETIT_DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += entree(id = 2, creneau = Creneau.DEJEUNER, nom = "Yaourt", quantiteG = 125.0, kcal = 50.1)
        journal.entrees += entree(id = 3, creneau = Creneau.DINER, nom = "Pomme", quantiteG = 150.0, kcal = null)
        journal.entrees += entree(id = 4, creneau = Creneau.COLLATION, nom = "Amandes", quantiteG = 30.0, kcal = 600.0)
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        val state = viewModel.state.value
        val sommeCreneaux = state.creneaux.mapNotNull { it.total.kcal }.sum()
        assertEquals(sommeCreneaux, state.consomme.kcal!!, 1e-9)
        assertEquals(89.0 + 50.1 * 1.25 + 30.0 * 6.0, state.consomme.kcal!!, 1e-9)
    }

    @Test
    fun `les entrées de la veille n'apparaissent pas`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Hier", quantiteG = 100.0, kcal = 89.0, jour = jour.minusDays(1))
        journal.entrees += entree(id = 2, creneau = Creneau.DINER, nom = "Aujourd'hui", quantiteG = 100.0, kcal = 10.0)
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        val state = viewModel.state.value
        val dejeuner = state.creneaux.first { it.creneau == Creneau.DEJEUNER }
        assertTrue(dejeuner.entrees.isEmpty())
        assertEquals(0.0, dejeuner.total.kcal!!, 0.0)
        assertEquals(
            listOf("Aujourd'hui"),
            state.creneaux.flatMap { it.entrees }.map { it.entree.alimentNom },
        )
        assertEquals(10.0, state.consomme.kcal!!, 1e-9)
    }

    @Test
    fun `modifier la quantité met à jour l'entrée et son total`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        assertEquals("100", viewModel.state.value.editEntree!!.quantityInput)
        viewModel.onEditQuantityChange("150")
        viewModel.onEditConfirm()
        assertNull(viewModel.state.value.editEntree)
        advanceUntilIdle()

        assertEquals(150.0, journal.modifiees.single().quantiteG, 0.0)
        val dejeuner = viewModel.state.value.creneaux.first { it.creneau == Creneau.DEJEUNER }
        assertEquals(133.5, dejeuner.total.kcal!!, 1e-9)
        assertEquals(133.5, dejeuner.entrees.single().apport.kcal!!, 1e-9)
    }

    @Test
    fun `ouvrir la fiche expose le créneau de l'entrée et son aperçu`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)

        val edit = viewModel.state.value.editEntree!!
        assertEquals(Creneau.DEJEUNER, edit.creneau)
        assertEquals(89.0, edit.apercu!!.kcal!!, 1e-9)
        assertEquals(1.0, edit.apercu!!.proteines!!, 1e-9)
        assertNull(viewModel.state.value.suppressionEntree)
    }

    @Test
    fun `ouvrir la fiche propose la portion par défaut de l'aliment`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val aliments = FakeAlimentRepository(
            aliments = listOf(aliment(id = "ciqual:1", nom = "Banane", categorie = "fruits")),
        )
        val viewModel = DayViewModel(journal, FakeProfilRepository(), aliments, dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        advanceUntilIdle()

        assertEquals(
            PortionRaccourciUiState(nom = "1 fruit", grammes = 120.0, personnelle = false),
            viewModel.state.value.editEntree!!.portion,
        )
    }

    @Test
    fun `la portion personnelle remplace la portion par défaut dans la fiche`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val aliments = FakeAlimentRepository(
            aliments = listOf(aliment(id = "ciqual:1", nom = "Banane", categorie = "fruits")),
            portions = mapOf("ciqual:1" to PortionPersonnelle("ciqual:1", "Mon fruit", 150.0)),
        )
        val viewModel = DayViewModel(journal, FakeProfilRepository(), aliments, dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        advanceUntilIdle()

        assertEquals(
            PortionRaccourciUiState(nom = "Mon fruit", grammes = 150.0, personnelle = true),
            viewModel.state.value.editEntree!!.portion,
        )
    }

    @Test
    fun `une entrée de recette n'a pas de raccourci de portion`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val part = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Gâteau", quantiteG = 200.0, kcal = 245.0)
            .copy(alimentId = "recette:12")
        journal.entrees += part
        val aliments = FakeAlimentRepository(
            aliments = listOf(aliment(id = "recette:12", nom = "Gâteau", categorie = "fruits")),
        )
        val viewModel = DayViewModel(journal, FakeProfilRepository(), aliments, dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(part)
        advanceUntilIdle()

        assertNull(viewModel.state.value.editEntree!!.portion)
    }

    @Test
    fun `un aliment sans portion connue n'a pas de raccourci de portion`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val aliments = FakeAlimentRepository(
            aliments = listOf(aliment(id = "ciqual:1", nom = "Banane", categorie = null)),
        )
        val viewModel = DayViewModel(journal, FakeProfilRepository(), aliments, dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        advanceUntilIdle()

        assertNull(viewModel.state.value.editEntree!!.portion)
    }

    @Test
    fun `un aliment absent de la base n'a pas de raccourci de portion`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        advanceUntilIdle()

        assertNull(viewModel.state.value.editEntree!!.portion)
    }

    @Test
    fun `ouvrir une autre fiche ignore la portion de l'entrée précédente`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        val pates = entree(id = 2, creneau = Creneau.DINER, nom = "Pâtes", quantiteG = 200.0, kcal = 150.0)
        journal.entrees += banane
        journal.entrees += pates
        val aliments = FakeAlimentRepository(
            aliments = listOf(
                aliment(id = "ciqual:1", nom = "Banane", categorie = "fruits"),
                aliment(id = "ciqual:2", nom = "Pâtes", categorie = "pâtes, riz et céréales"),
            ),
        )
        val viewModel = DayViewModel(journal, FakeProfilRepository(), aliments, dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        viewModel.onEditClick(pates)
        advanceUntilIdle()

        assertEquals(
            PortionRaccourciUiState(nom = "1 bol", grammes = 250.0, personnelle = false),
            viewModel.state.value.editEntree!!.portion,
        )
    }

    @Test
    fun `changer le créneau déplace l'entrée vers le nouveau créneau`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        viewModel.onEditCreneauChange(Creneau.DINER)
        assertEquals(Creneau.DINER, viewModel.state.value.editEntree!!.creneau)
        viewModel.onEditConfirm()
        advanceUntilIdle()

        assertEquals(Creneau.DINER, journal.modifiees.single().creneau)
        val state = viewModel.state.value
        assertTrue(state.creneaux.first { it.creneau == Creneau.DEJEUNER }.entrees.isEmpty())
        val diner = state.creneaux.first { it.creneau == Creneau.DINER }
        assertEquals(listOf("Banane"), diner.entrees.map { it.entree.alimentNom })
        assertEquals(89.0, diner.total.kcal!!, 1e-9)
        assertEquals(ActionFeedback.ENTREE_MODIFIEE, state.feedback)
    }

    @Test
    fun `changer le créneau sans fiche ouverte ne fait rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditCreneauChange(Creneau.DINER)
        advanceUntilIdle()

        assertNull(viewModel.state.value.editEntree)
        assertTrue(journal.modifiees.isEmpty())
    }

    @Test
    fun `changer la quantité recalcule l'aperçu et une saisie invalide le rend inconnu`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()
        viewModel.onEditClick(banane)

        viewModel.onEditQuantityChange("150")
        assertEquals(133.5, viewModel.state.value.editEntree!!.apercu!!.kcal!!, 1e-9)

        viewModel.onEditQuantityChange("0")
        assertNull(viewModel.state.value.editEntree!!.apercu)
    }

    @Test
    fun `l'aperçu garde une valeur inconnue sans la remplacer par zéro`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val inconnu = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Inconnu", quantiteG = 100.0, kcal = null)
        journal.entrees += inconnu
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(inconnu)

        val apercu = viewModel.state.value.editEntree!!.apercu!!
        assertNull(apercu.kcal)
        assertEquals(1.0, apercu.proteines!!, 1e-9)
    }

    @Test
    fun `une quantité décimale s'affiche dans le champ sans décimale inutile`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 12.5, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)

        assertEquals("12,5", viewModel.state.value.editEntree!!.quantityInput)
    }

    @Test
    fun `une quantité invalide en modification affiche l'erreur sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        viewModel.onEditQuantityChange("0")
        viewModel.onEditConfirm()
        advanceUntilIdle()

        assertEquals(ErreurQuantite.NON_POSITIVE, viewModel.state.value.editEntree!!.quantityError)
        assertTrue(journal.modifiees.isEmpty())
        assertEquals(100.0, journal.entrees.single().quantiteG, 0.0)
    }

    @Test
    fun `changer la quantité efface l'erreur de modification`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()
        viewModel.onEditClick(banane)
        viewModel.onEditQuantityChange("abc")
        viewModel.onEditConfirm()
        assertEquals(ErreurQuantite.NON_NUMERIQUE, viewModel.state.value.editEntree!!.quantityError)

        viewModel.onEditQuantityChange("200")

        assertEquals("200", viewModel.state.value.editEntree!!.quantityInput)
        assertNull(viewModel.state.value.editEntree!!.quantityError)
    }

    @Test
    fun `annuler la modification ferme la fiche sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()
        viewModel.onEditClick(banane)

        viewModel.onEditCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editEntree)
        assertTrue(journal.modifiees.isEmpty())
    }

    @Test
    fun `les actions de modification sans fiche ouverte ne font rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditQuantityChange("150")
        viewModel.onEditConfirm()
        viewModel.onDeleteClick(entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0))
        viewModel.onDeleteConfirm()
        viewModel.onDeleteCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.editEntree)
        assertNull(viewModel.state.value.suppressionEntree)
        assertTrue(journal.modifiees.isEmpty())
        assertTrue(journal.supprimees.isEmpty())
    }

    @Test
    fun `supprimer une entrée demande confirmation puis la retire et met à jour le total`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        val yaourt = entree(id = 2, creneau = Creneau.DEJEUNER, nom = "Yaourt", quantiteG = 100.0, kcal = 50.1)
        journal.entrees += banane
        journal.entrees += yaourt
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()
        viewModel.onEditClick(banane)

        viewModel.onDeleteClick(banane)
        advanceUntilIdle()
        assertEquals(banane, viewModel.state.value.suppressionEntree)
        assertNotNull(viewModel.state.value.editEntree)
        assertTrue(journal.supprimees.isEmpty())

        viewModel.onDeleteConfirm()
        advanceUntilIdle()

        assertEquals(listOf(1L), journal.supprimees)
        assertNull(viewModel.state.value.editEntree)
        assertNull(viewModel.state.value.suppressionEntree)
        val dejeuner = viewModel.state.value.creneaux.first { it.creneau == Creneau.DEJEUNER }
        assertEquals(listOf("Yaourt"), dejeuner.entrees.map { it.entree.alimentNom })
        assertEquals(50.1, dejeuner.total.kcal!!, 1e-9)
    }

    @Test
    fun `annuler la confirmation garde la fiche ouverte et ne supprime rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()
        viewModel.onEditClick(banane)
        viewModel.onDeleteClick(banane)

        viewModel.onDeleteCancel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.suppressionEntree)
        assertNotNull(viewModel.state.value.editEntree)
        assertTrue(journal.supprimees.isEmpty())
    }

    @Test
    fun `confirmer une suppression sans demande ne fait rien`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onDeleteConfirm()
        advanceUntilIdle()

        assertTrue(journal.supprimees.isEmpty())
        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `rafraîchir le lendemain charge le nouveau jour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += entree(
            id = 2,
            creneau = Creneau.DEJEUNER,
            nom = "Demain",
            quantiteG = 100.0,
            kcal = 10.0,
            jour = jour.plusDays(1),
        )
        var now = LocalDateTime.of(2026, 12, 27, 23, 59)
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher) { now }
        advanceUntilIdle()
        assertEquals(jour, viewModel.state.value.jour)

        now = LocalDateTime.of(2026, 12, 28, 0, 1)
        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(jour.plusDays(1), viewModel.state.value.jour)
        assertEquals(
            listOf("Demain"),
            viewModel.state.value.creneaux.first { it.creneau == Creneau.DEJEUNER }.entrees
                .map { it.entree.alimentNom },
        )
        assertEquals(listOf(jour, jour.plusDays(1)), journal.joursConsultes)
    }

    @Test
    fun `un rafraîchissement de la veille n'écrase pas la journée en cours`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Veille", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += entree(
            id = 2,
            creneau = Creneau.DEJEUNER,
            nom = "Jour",
            quantiteG = 100.0,
            kcal = 10.0,
            jour = jour.plusDays(1),
        )
        var now = LocalDateTime.of(2026, 12, 27, 23, 59)
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher) { now }
        now = LocalDateTime.of(2026, 12, 28, 0, 1)
        viewModel.refresh()

        advanceUntilIdle()

        assertEquals(jour.plusDays(1), viewModel.state.value.jour)
        val dejeuner = viewModel.state.value.creneaux.first { it.creneau == Creneau.DEJEUNER }
        assertEquals(listOf("Jour"), dejeuner.entrees.map { it.entree.alimentNom })
    }

    @Test
    fun `modifier la quantité d'une boisson se fait en centilitres et garde l'unité`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val soda = entree(
            id = 1,
            creneau = Creneau.DEJEUNER,
            nom = "Soda",
            quantiteG = 330.0,
            kcal = 42.0,
            unite = Unite.CL,
        )
        journal.entrees += soda
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(soda)
        assertEquals("33", viewModel.state.value.editEntree!!.quantityInput)
        viewModel.onEditQuantityChange("50")
        viewModel.onEditConfirm()
        advanceUntilIdle()

        val modifiee = journal.modifiees.single()
        assertEquals(Unite.CL, modifiee.unite)
        assertEquals(500.0, modifiee.quantiteG, 0.0)
        assertEquals(210.0, apport(journal.entrees.single()).kcal!!, 1e-9)
    }

    @Test
    fun `une quantité vide en centilitres donne l'erreur VIDE sans enregistrer`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val soda = entree(
            id = 1,
            creneau = Creneau.DEJEUNER,
            nom = "Soda",
            quantiteG = 330.0,
            kcal = 42.0,
            unite = Unite.CL,
        )
        journal.entrees += soda
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(soda)
        viewModel.onEditQuantityChange("")
        viewModel.onEditConfirm()
        advanceUntilIdle()

        assertEquals(ErreurQuantite.VIDE, viewModel.state.value.editEntree!!.quantityError)
        assertEquals(Unite.CL, viewModel.state.value.editEntree!!.entree.unite)
        assertTrue(journal.modifiees.isEmpty())
    }

    @Test
    fun `un jour vide affiche zéro consommé et l'objectif du profil`() = runTest(dispatcher) {
        val profil = Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE)
        val viewModel = DayViewModel(FakeJournalRepository(), FakeProfilRepository(profil), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(0.0, state.consomme.kcal!!, 0.0)
        assertEquals(2120, state.objectifKcal)
        assertEquals(2120.0, state.resteKcal!!, 0.0)
        assertTrue(state.creneaux.all { it.entrees.isEmpty() })
    }

    @Test
    fun `sans profil l'objectif est inconnu`() = runTest(dispatcher) {
        val viewModel = DayViewModel(FakeJournalRepository(), FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        assertNull(viewModel.state.value.objectifKcal)
        assertNull(viewModel.state.value.objectifsMacros)
        assertNull(viewModel.state.value.resteKcal)
    }

    @Test
    fun `avec un profil le jour expose les objectifs de macros`() = runTest(dispatcher) {
        val profil = Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE)
        val viewModel = DayViewModel(FakeJournalRepository(), FakeProfilRepository(profil), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        assertEquals(ObjectifsMacros(96, 88, 235), viewModel.state.value.objectifsMacros)
    }

    @Test
    fun `le consommé de macros ignore une valeur inconnue sans la compter`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(
            id = 1,
            creneau = Creneau.DEJEUNER,
            nom = "Banane",
            quantiteG = 100.0,
            kcal = 89.0,
            proteinesPour100g = 10.0,
            glucidesPour100g = null,
            lipidesPour100g = null,
        )
        journal.entrees += entree(
            id = 2,
            creneau = Creneau.DINER,
            nom = "Yaourt",
            quantiteG = 100.0,
            kcal = 50.1,
            proteinesPour100g = null,
            glucidesPour100g = 20.0,
            lipidesPour100g = null,
        )
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        val consomme = viewModel.state.value.consomme
        assertEquals(10.0, consomme.proteines!!, 1e-9)
        assertEquals(20.0, consomme.glucides!!, 1e-9)
        assertNull(consomme.lipides)
    }

    @Test
    fun `le reste est l'objectif moins le consommé`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        val profil = Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE)
        val viewModel = DayViewModel(journal, FakeProfilRepository(profil), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        assertEquals(2120 - 89.0, viewModel.state.value.resteKcal!!, 1e-9)
    }

    @Test
    fun `le reste est négatif quand le consommé dépasse l'objectif`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 1000.0, kcal = 300.0)
        val profil = Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE)
        val viewModel = DayViewModel(journal, FakeProfilRepository(profil), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        assertEquals(-880.0, viewModel.state.value.resteKcal!!, 1e-9)
    }

    @Test
    fun `le reste est inconnu quand le consommé est inconnu`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Inconnu", quantiteG = 100.0, kcal = null)
        val profil = Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE)
        val viewModel = DayViewModel(journal, FakeProfilRepository(profil), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        assertNull(viewModel.state.value.resteKcal)
    }

    @Test
    fun `le consommé additionne les entrées du jour sans compter une valeur inconnue`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        journal.entrees += entree(id = 1, creneau = Creneau.PETIT_DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += entree(id = 2, creneau = Creneau.DINER, nom = "Yaourt", quantiteG = 125.0, kcal = 50.1)
        journal.entrees += entree(id = 3, creneau = Creneau.DINER, nom = "Inconnu", quantiteG = 100.0, kcal = null)
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)

        advanceUntilIdle()

        assertEquals(89.0 + 50.1 * 1.25, viewModel.state.value.consomme.kcal!!, 1e-9)
    }

    @Test
    fun `rafraîchir après modification du profil met à jour l'objectif`() = runTest(dispatcher) {
        val profil = FakeProfilRepository(Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE))
        val viewModel = DayViewModel(FakeJournalRepository(), profil, FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()
        assertEquals(2120, viewModel.state.value.objectifKcal)

        profil.courant = Profil(Sexe.FEMME, 35, 165.0, 60.0, NiveauActivite.LEGERE)
        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(1531, viewModel.state.value.objectifKcal)
    }

    @Test
    fun `une entrée de recette se modifie et se supprime comme une entrée d'aliment`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val part = entree(
            id = 1,
            creneau = Creneau.DEJEUNER,
            nom = "Gâteau",
            quantiteG = 200.0,
            kcal = 245.0,
        ).copy(alimentId = "recette:12")
        journal.entrees += part
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(part)
        viewModel.onEditQuantityChange("150")
        viewModel.onEditConfirm()
        advanceUntilIdle()

        assertEquals(150.0, journal.modifiees.single().quantiteG, 0.0)
        assertEquals("recette:12", journal.modifiees.single().alimentId)
        val dejeuner = viewModel.state.value.creneaux.first { it.creneau == Creneau.DEJEUNER }
        assertEquals(367.5, dejeuner.total.kcal!!, 1e-9)

        viewModel.onEditClick(journal.entrees.single())
        viewModel.onDeleteClick(journal.entrees.single())
        viewModel.onDeleteConfirm()
        advanceUntilIdle()

        assertEquals(listOf(1L), journal.supprimees)
        assertTrue(journal.entrees.isEmpty())
        assertEquals(0.0, viewModel.state.value.consomme.kcal!!, 0.0)
    }

    @Test
    fun `une modification réussie donne un retour et onFeedbackShown l'efface`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        viewModel.onEditQuantityChange("150")
        viewModel.onEditConfirm()
        advanceUntilIdle()

        assertEquals(ActionFeedback.ENTREE_MODIFIEE, viewModel.state.value.feedback)

        viewModel.onFeedbackShown()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `une modification invalide ne donne pas de retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        viewModel.onEditQuantityChange("0")
        viewModel.onEditConfirm()
        advanceUntilIdle()

        assertNull(viewModel.state.value.feedback)
    }

    @Test
    fun `une suppression réussie donne un retour`() = runTest(dispatcher) {
        val journal = FakeJournalRepository()
        val banane = entree(id = 1, creneau = Creneau.DEJEUNER, nom = "Banane", quantiteG = 100.0, kcal = 89.0)
        journal.entrees += banane
        val viewModel = DayViewModel(journal, FakeProfilRepository(), FakeAlimentRepository(), dispatcher, midi)
        advanceUntilIdle()

        viewModel.onEditClick(banane)
        viewModel.onDeleteClick(banane)
        viewModel.onDeleteConfirm()
        advanceUntilIdle()

        assertEquals(ActionFeedback.ENTREE_SUPPRIMEE, viewModel.state.value.feedback)
    }

    private fun aliment(id: String, nom: String, categorie: String?): Aliment = Aliment(
        id = id,
        source = Source.CIQUAL,
        nom = nom,
        nomNormalise = nom.lowercase(),
        marque = null,
        codeBarres = null,
        categorie = categorie,
        kcal = 89.0,
        proteines = null,
        glucides = null,
        lipides = null,
    )

    private fun entree(
        id: Long,
        creneau: Creneau,
        nom: String,
        quantiteG: Double,
        kcal: Double?,
        jour: LocalDate = this.jour,
        unite: Unite = Unite.G,
        proteinesPour100g: Double? = 1.0,
        glucidesPour100g: Double? = 10.0,
        lipidesPour100g: Double? = 0.5,
    ): Entree = Entree(
        id = id,
        jour = jour,
        creneau = creneau,
        alimentId = "ciqual:$id",
        alimentNom = nom,
        quantiteG = quantiteG,
        kcalPour100g = kcal,
        proteinesPour100g = proteinesPour100g,
        glucidesPour100g = glucidesPour100g,
        lipidesPour100g = lipidesPour100g,
        unite = unite,
    )

    private class FakeJournalRepository : DepotJournal {
        val entrees = mutableListOf<Entree>()
        val joursConsultes = mutableListOf<LocalDate>()
        val modifiees = mutableListOf<Entree>()
        val supprimees = mutableListOf<Long>()

        override fun entreesDuJour(jour: LocalDate): List<Entree> {
            joursConsultes += jour
            return entrees.filter { it.jour == jour }
        }

        override fun toutesLesEntrees(): List<Entree> = entrees.toList()

        override fun enregistrerEntree(entree: Entree): Long {
            entrees += entree
            return entrees.size.toLong()
        }

        override fun enregistrerEntrees(entrees: List<Entree>) {
            this.entrees += entrees
        }

        override fun modifierEntree(entree: Entree) {
            modifiees += entree
            val index = entrees.indexOfFirst { it.id == entree.id }
            if (index >= 0) entrees[index] = entree
        }

        override fun supprimerEntree(id: Long) {
            supprimees += id
            entrees.removeAll { it.id == id }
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

    private class FakeProfilRepository(var courant: Profil? = null) : DepotProfil {
        override fun profil(): Profil? = courant

        override fun enregistrerProfil(profil: Profil) {
            courant = profil
        }
    }

    private class FakeAlimentRepository(
        private val aliments: List<Aliment> = emptyList(),
        private val portions: Map<String, PortionPersonnelle> = emptyMap(),
    ) : DepotAliments {
        override fun trouverParId(id: String): Aliment? = aliments.firstOrNull { it.id == id }

        override fun trouverParCodeBarres(code: String): Aliment? = null

        override fun rechercher(requete: String): List<Aliment> = emptyList()

        override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = portions[alimentId]

        override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
    }
}
