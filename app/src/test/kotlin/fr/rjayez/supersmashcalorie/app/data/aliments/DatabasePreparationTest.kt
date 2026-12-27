package fr.rjayez.supersmashcalorie.app.data.aliments

import java.io.File
import java.io.IOException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DatabasePreparationTest {
    @get:Rule
    val folder = TemporaryFolder()

    @After
    fun makeFilesWritable() {
        folder.root.walkBottomUp().forEach { it.setWritable(true) }
    }

    @Test
    fun `au premier lancement la base est copiée et passée en lecture seule`() {
        val database = File(folder.root, FOOD_DATABASE_NAME)
        val preparation = DatabasePreparation(database) { target -> target.writeText("database content") }

        assertFalse(preparation.isPrepared())

        preparation.prepare()

        assertTrue(preparation.isPrepared())
        assertEquals("database content", database.readText())
        assertFalse(database.canWrite())
        assertFalse(File(folder.root, "${database.name}.tmp").exists())
    }

    @Test
    fun `une base déjà préparée n'est pas recopiée`() {
        val database = File(folder.root, FOOD_DATABASE_NAME).apply { writeText("already there") }
        var copies = 0
        val preparation = DatabasePreparation(database) { copies++ }

        assertTrue(preparation.isPrepared())
        preparation.prepare()

        assertEquals(0, copies)
        assertEquals("already there", database.readText())
    }

    @Test
    fun `le dossier de destination est créé si besoin`() {
        val database = File(folder.root, "sub/folder/$FOOD_DATABASE_NAME")
        val preparation = DatabasePreparation(database) { target -> target.writeText("database") }

        preparation.prepare()

        assertTrue(database.exists())
        assertEquals("database", database.readText())
    }

    @Test
    fun `une copie en échec ne laisse ni base ni fichier temporaire`() {
        val database = File(folder.root, FOOD_DATABASE_NAME)
        val preparation = DatabasePreparation(database) { target ->
            target.writeText("partial copy")
            throw IOException("copy failure")
        }

        assertThrows(IOException::class.java) { preparation.prepare() }

        assertFalse(preparation.isPrepared())
        assertFalse(File(folder.root, "${database.name}.tmp").exists())
    }
}
