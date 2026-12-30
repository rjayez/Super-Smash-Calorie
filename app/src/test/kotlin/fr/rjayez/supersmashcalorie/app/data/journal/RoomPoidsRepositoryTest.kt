package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.Pesee
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomPoidsRepositoryTest {
    private val pesee = Pesee(
        id = 0,
        date = LocalDate.of(2026, 12, 30),
        poidsKg = 79.5,
    )

    @Test
    fun `sans Pesée enregistrée le dépôt retourne une liste vide`() {
        val repository = RoomPoidsRepository(FakePeseeDao())

        assertTrue(repository.pesees().isEmpty())
    }

    @Test
    fun `le dépôt enregistre puis relit les Pesées triées par date`() {
        val repository = RoomPoidsRepository(FakePeseeDao())

        val id = repository.enregistrerPesee(pesee)
        repository.enregistrerPesee(pesee.copy(date = LocalDate.of(2026, 12, 23), poidsKg = 80.0))

        assertEquals(1L, id)
        assertEquals(
            listOf(
                Pesee(id = 2, date = LocalDate.of(2026, 12, 23), poidsKg = 80.0),
                Pesee(id = 1, date = LocalDate.of(2026, 12, 30), poidsKg = 79.5),
            ),
            repository.pesees(),
        )
    }

    @Test
    fun `la conversion préserve tous les champs de la Pesée`() {
        val entite = Pesee(id = 3, date = LocalDate.of(2026, 12, 30), poidsKg = 79.5).toEntity()
        val relu = entite.toPesee()

        assertEquals("2026-12-30", entite.date)
        assertEquals(Pesee(id = 3, date = LocalDate.of(2026, 12, 30), poidsKg = 79.5), relu)
    }

    private class FakePeseeDao : PeseeDao {
        private val entites = mutableListOf<PeseeEntity>()
        private var nextId = 1L

        override fun pesees(): List<PeseeEntity> = entites.sortedWith(compareBy({ it.date }, { it.id }))

        override fun inserer(pesee: PeseeEntity): Long {
            val id = if (pesee.id == 0L) nextId++ else pesee.id
            entites += pesee.copy(id = id)
            return id
        }
    }
}
