package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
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
    private val petitDejeuner = Combinaison(
        id = 0,
        nom = "Petit-déjeuner",
        lignes = listOf(
            LigneCombinaison("ciqual:7003", "Pain baguette", 60.0),
            LigneCombinaison("ciqual:17001", "Beurre doux", 10.0),
            LigneCombinaison("ciqual:18001", "Café noir", 200.0),
        ),
    )

    @Test
    fun `le dépôt enregistre, liste, modifie et supprime les entrées du jour`() {
        val dao = FakeEntreeDao()
        val repository = RoomJournalRepository(dao, FakeCombinaisonDao())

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
        val repository = RoomJournalRepository(FakeEntreeDao(), FakeCombinaisonDao())
        repository.enregistrerEntree(banane.copy(id = 0))
        repository.enregistrerEntree(banane.copy(id = 0, jour = jour.plusDays(1)))

        assertEquals(listOf(1L), repository.entreesDuJour(jour).map { it.id })
        assertEquals(
            listOf(banane.copy(id = 2, jour = jour.plusDays(1))),
            repository.entreesDuJour(jour.plusDays(1)),
        )
    }

    @Test
    fun `le dépôt enregistre plusieurs entrées en une fois`() {
        val repository = RoomJournalRepository(FakeEntreeDao(), FakeCombinaisonDao())
        val pomme = banane.copy(id = 0, alimentId = "ciqual:13039", alimentNom = "Pomme", quantiteG = 100.0)

        repository.enregistrerEntrees(listOf(banane.copy(id = 0), pomme))

        assertEquals(
            listOf(banane.copy(id = 1), pomme.copy(id = 2)),
            repository.entreesDuJour(jour),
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

    @Test
    fun `le dépôt enregistre, liste, modifie et supprime les combinaisons avec leurs lignes`() {
        val dao = FakeCombinaisonDao()
        val repository = RoomJournalRepository(FakeEntreeDao(), dao)

        val id = repository.enregistrerCombinaison(petitDejeuner)
        assertEquals(1L, id)
        assertEquals(listOf(petitDejeuner.copy(id = 1)), repository.combinaisons())

        val modifiee = petitDejeuner.copy(
            id = 1,
            nom = "Petit-déjeuner léger",
            lignes = listOf(LigneCombinaison("ciqual:7003", "Pain baguette", 40.0)),
        )
        repository.modifierCombinaison(modifiee)
        assertEquals(listOf(modifiee), repository.combinaisons())

        repository.supprimerCombinaison(1)
        assertTrue(repository.combinaisons().isEmpty())
        assertTrue(dao.lignesRestantes.isEmpty())
    }

    @Test
    fun `supprimer une combinaison ne touche pas les autres`() {
        val repository = RoomJournalRepository(FakeEntreeDao(), FakeCombinaisonDao())
        repository.enregistrerCombinaison(petitDejeuner)
        val autre = Combinaison(nom = "Dîner", lignes = listOf(LigneCombinaison("ciqual:1", "Pâtes", 200.0)))
        val autreId = repository.enregistrerCombinaison(autre)

        repository.supprimerCombinaison(1L)

        assertEquals(listOf(autre.copy(id = autreId)), repository.combinaisons())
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

        override fun insererToutes(entites: List<EntreeEntity>): List<Long> =
            entites.map { inserer(it) }

        override fun modifier(entite: EntreeEntity) {
            val index = entites.indexOfFirst { it.id == entite.id }
            entites[index] = entite
        }

        override fun supprimer(id: Long) {
            entites.removeAll { it.id == id }
        }
    }

    private class FakeCombinaisonDao : CombinaisonDao {
        private val combinaisons = mutableListOf<CombinaisonEntity>()
        val lignesRestantes = mutableListOf<LigneCombinaisonEntity>()
        private var nextCombinaisonId = 1L
        private var nextLigneId = 1L

        override fun combinaisons(): List<CombinaisonEntity> = combinaisons.toList()

        override fun lignes(combinaisonId: Long): List<LigneCombinaisonEntity> =
            lignesRestantes.filter { it.combinaisonId == combinaisonId }

        override fun inserer(combinaison: CombinaisonEntity): Long {
            val id = if (combinaison.id == 0L) nextCombinaisonId++ else combinaison.id
            combinaisons += combinaison.copy(id = id)
            return id
        }

        override fun modifier(combinaison: CombinaisonEntity) {
            val index = combinaisons.indexOfFirst { it.id == combinaison.id }
            combinaisons[index] = combinaison
        }

        override fun supprimer(id: Long) {
            combinaisons.removeAll { it.id == id }
        }

        override fun insererLignes(lignes: List<LigneCombinaisonEntity>) {
            lignes.forEach { lignesRestantes += it.copy(id = nextLigneId++) }
        }

        override fun supprimerLignes(combinaisonId: Long) {
            lignesRestantes.removeAll { it.combinaisonId == combinaisonId }
        }
    }
}
