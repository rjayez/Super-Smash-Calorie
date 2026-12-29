package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomJournalRepositoryTest {
    private val jour = LocalDate.of(2026, 12, 27)
    private val banane = Entree(
        id = 5,
        jour = jour,
        creneau = Creneau.PETIT_DEJEUNER,
        alimentId = "ciqual:13005",
        alimentNom = "Banane",
        quantiteG = 150.0,
        kcalPour100g = 89.0,
        proteinesPour100g = 1.1,
        glucidesPour100g = null,
        lipidesPour100g = 0.3,
    )

    @Test
    fun `le dépôt enregistre, liste, modifie et supprime les entrées du jour`() {
        val dao = FakeEntreeDao()
        val repository = RoomJournalRepository(dao)

        val id = repository.enregistrerEntree(banane.copy(id = 0))
        assertEquals(1L, id)
        assertEquals(listOf(banane.copy(id = 1)), repository.entreesDuJour(jour))
        assertEquals(listOf("2026-12-27"), dao.joursConsultes)

        val modifiee = banane.copy(id = 1, quantiteG = 200.0)
        repository.modifierEntree(modifiee)
        assertEquals(listOf(modifiee), repository.entreesDuJour(jour))

        repository.supprimerEntree(1)
        assertTrue(repository.entreesDuJour(jour).isEmpty())
    }

    @Test
    fun `le dépôt ne retourne que les entrées du jour demandé`() {
        val repository = RoomJournalRepository(FakeEntreeDao())
        repository.enregistrerEntree(banane.copy(id = 0))
        repository.enregistrerEntree(banane.copy(id = 0, jour = jour.plusDays(1)))

        assertEquals(listOf(1L), repository.entreesDuJour(jour).map { it.id })
        assertEquals(
            listOf(banane.copy(id = 2, jour = jour.plusDays(1))),
            repository.entreesDuJour(jour.plusDays(1)),
        )
    }

    @Test
    fun `la conversion préserve une valeur inconnue sans la remplacer par zéro`() {
        val entree = banane.copy(kcalPour100g = null, glucidesPour100g = null)

        val entite = entree.toEntity()
        val relue = entite.toEntree()

        assertEquals("2026-12-27", entite.jour)
        assertEquals("PETIT_DEJEUNER", entite.creneau)
        assertEquals(entree, relue)
        assertNull(relue.kcalPour100g)
        assertNull(relue.glucidesPour100g)
    }

    @Test
    fun `un créneau inconnu dans la base est refusé`() {
        assertThrows(IllegalArgumentException::class.java) {
            banane.toEntity().copy(creneau = "BRUNCH").toEntree()
        }
    }

    @Test
    fun `la conversion conserve l'unité en centilitres`() {
        val boisson = banane.copy(unite = Unite.CL, quantiteG = 330.0)

        val entite = boisson.toEntity()

        assertEquals("CL", entite.unite)
        assertEquals(boisson, entite.toEntree())
    }

    @Test
    fun `une entrée existante reste en grammes par défaut`() {
        assertEquals("G", banane.toEntity().unite)
        assertEquals(Unite.G, banane.toEntity().toEntree().unite)
    }

    @Test
    fun `une unité inconnue dans la base est refusée`() {
        assertThrows(IllegalArgumentException::class.java) {
            banane.toEntity().copy(unite = "L").toEntree()
        }
    }

    private class FakeEntreeDao : EntreeDao {
        val joursConsultes = mutableListOf<String>()
        private val entites = mutableListOf<EntreeEntity>()
        private var nextId = 1L

        override fun entreesDuJour(jour: String): List<EntreeEntity> {
            joursConsultes += jour
            return entites.filter { it.jour == jour }
        }

        override fun inserer(entite: EntreeEntity): Long {
            val id = if (entite.id == 0L) nextId++ else entite.id
            entites += entite.copy(id = id)
            return id
        }

        override fun modifier(entite: EntreeEntity) {
            val index = entites.indexOfFirst { it.id == entite.id }
            entites[index] = entite
        }

        override fun supprimer(id: Long) {
            entites.removeAll { it.id == id }
        }
    }
}
