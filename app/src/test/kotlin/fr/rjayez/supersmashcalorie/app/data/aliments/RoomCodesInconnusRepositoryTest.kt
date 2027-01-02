package fr.rjayez.supersmashcalorie.app.data.aliments

import fr.rjayez.supersmashcalorie.app.data.journal.CodeInconnuDao
import fr.rjayez.supersmashcalorie.app.data.journal.CodeInconnuEntity
import fr.rjayez.supersmashcalorie.domain.CodeInconnu
import java.io.File
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RoomCodesInconnusRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val dao = FakeCodeInconnuDao()
    private val exportFile: File get() = File(folder.root, CODES_INCONNUS_EXPORT_NAME)

    @Test
    fun `sans code inconnu la liste est vide et aucun fichier n'est écrit`() {
        val repository = RoomCodesInconnusRepository(dao, exportFile)

        assertTrue(repository.codes().isEmpty())
        assertFalse(exportFile.exists())
    }

    @Test
    fun `un même code inconnu n'est enregistré qu'une fois avec la date de dernière rencontre`() {
        val repository = RoomCodesInconnusRepository(dao, exportFile)
        val premiere = LocalDateTime.of(2027, 1, 2, 18, 30)
        val seconde = LocalDateTime.of(2027, 1, 3, 8, 15, 5)

        repository.enregistrer("96385074", premiere)
        repository.enregistrer("96385074", seconde)

        assertEquals(1, dao.entites.size)
        assertEquals(listOf(CodeInconnu("96385074", seconde)), repository.codes())
        assertEquals(
            "[\n  {\"code\": \"96385074\", \"derniereRencontre\": \"2027-01-03T08:15:05\"}\n]\n",
            exportFile.readText(),
        )
    }

    @Test
    fun `chaque nouveau code inconnu est ajouté au fichier exporté trié par code`() {
        val repository = RoomCodesInconnusRepository(dao, exportFile)

        repository.enregistrer("96385074", LocalDateTime.of(2027, 1, 2, 18, 30))
        repository.enregistrer("3017620422003", LocalDateTime.of(2027, 1, 2, 19, 0))

        assertEquals(
            listOf(
                CodeInconnu("3017620422003", LocalDateTime.of(2027, 1, 2, 19, 0)),
                CodeInconnu("96385074", LocalDateTime.of(2027, 1, 2, 18, 30)),
            ),
            repository.codes(),
        )
        assertEquals(
            "[\n" +
                "  {\"code\": \"3017620422003\", \"derniereRencontre\": \"2027-01-02T19:00\"},\n" +
                "  {\"code\": \"96385074\", \"derniereRencontre\": \"2027-01-02T18:30\"}\n" +
                "]\n",
            exportFile.readText(),
        )
    }

    @Test
    fun `un échec d'écriture du fichier exporté ne perd pas le code enregistré`() {
        val dossierExport = folder.newFolder("export")
        val repository = RoomCodesInconnusRepository(dao, dossierExport)

        repository.enregistrer("96385074", LocalDateTime.of(2027, 1, 2, 18, 30))

        assertEquals(
            listOf(CodeInconnu("96385074", LocalDateTime.of(2027, 1, 2, 18, 30))),
            repository.codes(),
        )
        assertTrue(dossierExport.isDirectory)
    }

    private class FakeCodeInconnuDao : CodeInconnuDao {
        val entites = mutableMapOf<String, CodeInconnuEntity>()

        override fun codes(): List<CodeInconnuEntity> = entites.values.sortedBy { it.code }

        override fun enregistrer(entite: CodeInconnuEntity) {
            entites[entite.code] = entite
        }
    }
}
