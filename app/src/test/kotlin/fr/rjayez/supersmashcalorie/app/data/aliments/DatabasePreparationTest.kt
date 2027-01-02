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

    private fun databaseFile() = File(folder.root, FOOD_DATABASE_NAME)

    private fun versionFile() = File(folder.root, FOOD_DATABASE_VERSION_NAME)

    private fun temporaryFiles() = listOf(
        File(folder.root, "${FOOD_DATABASE_NAME}.tmp"),
        File(folder.root, "${FOOD_DATABASE_VERSION_NAME}.tmp"),
    )

    @Test
    fun `au premier lancement la base est copiée avec sa version et passée en lecture seule`() {
        val database = databaseFile()
        val preparation = DatabasePreparation(database, { "empreinte-v1" }) { target ->
            target.writeText("database content")
        }

        assertFalse(preparation.isPrepared())

        preparation.prepare()

        assertTrue(preparation.isPrepared())
        assertEquals("database content", database.readText())
        assertEquals("empreinte-v1", versionFile().readText())
        assertFalse(database.canWrite())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `une base déjà préparée à la même version n'est pas recopiée`() {
        databaseFile().apply { writeText("already there") }
        versionFile().writeText("empreinte-v1")
        var copies = 0
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v1" }) { copies++ }

        assertTrue(preparation.isPrepared())
        preparation.prepare()

        assertEquals(0, copies)
        assertEquals("already there", databaseFile().readText())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `une nouvelle version de la base remplace la base existante et sa version`() {
        val ancienne = DatabasePreparation(databaseFile(), { "empreinte-v1" }) { target ->
            target.writeText("old database")
        }
        ancienne.prepare()
        assertFalse(databaseFile().canWrite())

        val nouvelle = DatabasePreparation(databaseFile(), { "empreinte-v2" }) { target ->
            target.writeText("new database")
        }
        assertFalse(nouvelle.isPrepared())

        nouvelle.prepare()

        assertTrue(nouvelle.isPrepared())
        assertEquals("new database", databaseFile().readText())
        assertEquals("empreinte-v2", versionFile().readText())
        assertFalse(databaseFile().canWrite())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `une base existante sans fichier de version est remplacée`() {
        databaseFile().writeText("old database")
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v1" }) { target ->
            target.writeText("new database")
        }

        assertFalse(preparation.isPrepared())
        preparation.prepare()

        assertTrue(preparation.isPrepared())
        assertEquals("new database", databaseFile().readText())
        assertEquals("empreinte-v1", versionFile().readText())
    }

    @Test
    fun `le dossier de destination est créé si besoin`() {
        val database = File(folder.root, "sub/folder/$FOOD_DATABASE_NAME")
        val preparation = DatabasePreparation(database, { "empreinte-v1" }) { target ->
            target.writeText("database")
        }

        preparation.prepare()

        assertTrue(database.exists())
        assertEquals("database", database.readText())
        assertEquals("empreinte-v1", File(folder.root, "sub/folder/$FOOD_DATABASE_VERSION_NAME").readText())
    }

    @Test
    fun `une copie en échec lors d'une mise à jour laisse l'ancienne base intacte et supprime les temporaires`() {
        DatabasePreparation(databaseFile(), { "empreinte-v1" }) { target -> target.writeText("old database") }
            .prepare()
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v2" }) { target ->
            target.writeText("partial copy")
            throw IOException("copy failure")
        }

        assertThrows(IOException::class.java) { preparation.prepare() }

        assertFalse(preparation.isPrepared())
        assertEquals("old database", databaseFile().readText())
        assertEquals("empreinte-v1", versionFile().readText())
        assertFalse(databaseFile().canWrite())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `une copie en échec au premier lancement ne laisse ni base ni fichier temporaire`() {
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v1" }) { target ->
            target.writeText("partial copy")
            throw IOException("copy failure")
        }

        assertThrows(IOException::class.java) { preparation.prepare() }

        assertFalse(preparation.isPrepared())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `un déplacement de base en échec supprime le temporaire et laisse l'ancienne base intacte`() {
        DatabasePreparation(databaseFile(), { "empreinte-v1" }) { target -> target.writeText("old database") }
            .prepare()
        databaseFile().delete()
        // Un dossier non vide occupe le chemin cible : le renommage échoue.
        databaseFile().mkdirs()
        File(databaseFile(), "contenu").writeText("x")
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v2" }) { target ->
            target.writeText("new database")
        }

        assertThrows(IOException::class.java) { preparation.prepare() }

        assertTrue(databaseFile().isDirectory)
        assertEquals("empreinte-v1", versionFile().readText())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `une version livrée illisible laisse la préparation en échec sans rien copier`() {
        databaseFile().writeText("old database")
        val preparation = DatabasePreparation(databaseFile(), { error("asset absent") }) { target ->
            target.writeText("database")
        }

        assertFalse(preparation.isPrepared())
        assertThrows(IllegalStateException::class.java) { preparation.prepare() }

        assertEquals("old database", databaseFile().readText())
        assertTrue(temporaryFiles().none { it.exists() })
    }

    @Test
    fun `un fichier de version illisible rend la base non préparée`() {
        databaseFile().writeText("database")
        versionFile().mkdirs()
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v1" }) {}

        assertFalse(preparation.isPrepared())
    }

    @Test
    fun `un échec d'écriture de la version supprime le temporaire de version`() {
        versionFile().mkdirs()
        File(versionFile(), "contenu").writeText("x")
        val preparation = DatabasePreparation(databaseFile(), { "empreinte-v1" }) { target ->
            target.writeText("database")
        }

        assertThrows(IOException::class.java) { preparation.prepare() }

        assertEquals("database", databaseFile().readText())
        assertFalse(preparation.isPrepared())
        assertTrue(temporaryFiles().none { it.exists() })
    }
}
