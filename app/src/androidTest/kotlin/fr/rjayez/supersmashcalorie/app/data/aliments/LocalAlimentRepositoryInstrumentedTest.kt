package fr.rjayez.supersmashcalorie.app.data.aliments

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fr.rjayez.supersmashcalorie.app.data.journal.PortionPersonnelleDao
import fr.rjayez.supersmashcalorie.app.data.journal.PortionPersonnelleEntity
import fr.rjayez.supersmashcalorie.domain.Source
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalAlimentRepositoryInstrumentedTest {
    private lateinit var databaseFile: File
    private val portionDao = object : PortionPersonnelleDao {
        override fun portion(alimentId: String): PortionPersonnelleEntity? = null

        override fun enregistrer(portion: PortionPersonnelleEntity) = Unit
    }

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        databaseFile = File(context.cacheDir, "aliments-test-${System.nanoTime()}.db")
        databaseFile.delete()
        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { database ->
            database.execSQL(
                "CREATE TABLE aliment (" +
                    "id TEXT PRIMARY KEY, source TEXT, nom TEXT, nom_normalise TEXT, marque TEXT, " +
                    "code_barres TEXT, categorie TEXT, kcal REAL, proteines REAL, glucides REAL, " +
                    "lipides REAL, liquide INTEGER NOT NULL DEFAULT 0)"
            )
            insert(
                database,
                id = "ciqual:19593",
                source = "CIQUAL",
                nom = "Yaourt ou lait fermenté, nature",
                nomNormalise = "yaourt ou lait fermente, nature",
                marque = null,
                codeBarres = null,
                categorie = "produits laitiers",
                kcal = null,
                proteines = 4.0,
                glucides = 5.0,
                lipides = 2.0,
            )
            insert(
                database,
                id = "off:3017620422003",
                source = "OPEN_FOOD_FACTS",
                nom = "Yaourt nature sucré",
                nomNormalise = "yaourt nature sucre",
                marque = "Danone",
                codeBarres = "3017620422003",
                categorie = "Yaourts",
                kcal = 55.5,
                proteines = 3.5,
                glucides = 7.0,
                lipides = 1.5,
            )
            insert(
                database,
                id = "ciqual:1",
                source = "CIQUAL",
                nom = "Eau 100% pure",
                nomNormalise = "eau 100% pure",
                marque = null,
                codeBarres = null,
                categorie = "eaux",
                kcal = 0.0,
                proteines = 0.0,
                glucides = 0.0,
                lipides = 0.0,
                liquide = true,
            )
            insert(
                database,
                id = "ciqual:2",
                source = "CIQUAL",
                nom = "Eau 1000 pure",
                nomNormalise = "eau 1000 pure",
                marque = null,
                codeBarres = null,
                categorie = "eaux",
                kcal = 0.0,
                proteines = 0.0,
                glucides = 0.0,
                lipides = 0.0,
            )
            insert(
                database,
                id = "ciqual:3",
                source = "CIQUAL",
                nom = "Pain a_b",
                nomNormalise = "pain a_b",
                marque = null,
                codeBarres = null,
                categorie = "céréales",
                kcal = 250.0,
                proteines = 8.0,
                glucides = 50.0,
                lipides = 1.0,
            )
            insert(
                database,
                id = "ciqual:4",
                source = "CIQUAL",
                nom = "Pain axb",
                nomNormalise = "pain axb",
                marque = null,
                codeBarres = null,
                categorie = "céréales",
                kcal = 250.0,
                proteines = 8.0,
                glucides = 50.0,
                lipides = 1.0,
            )
        }
    }

    @After
    fun deleteDatabase() {
        databaseFile.delete()
    }

    @Test
    fun la_recherche_retourne_les_aliments_correspondants_tries_avec_les_champs_de_la_base() {
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        val resultats = repository.rechercher("NATURE yaourt")

        assertEquals(listOf("ciqual:19593", "off:3017620422003"), resultats.map { it.id })
        val ciqual = resultats[0]
        assertEquals(Source.CIQUAL, ciqual.source)
        assertEquals("Yaourt ou lait fermenté, nature", ciqual.nom)
        assertNull(ciqual.marque)
        assertNull(ciqual.codeBarres)
        assertNull(ciqual.kcal)
        assertEquals(4.0, ciqual.proteines!!, 0.0)
        assertEquals(5.0, ciqual.glucides!!, 0.0)
        assertEquals(2.0, ciqual.lipides!!, 0.0)
        assertFalse(ciqual.liquide)
        val produit = resultats[1]
        assertEquals(Source.OPEN_FOOD_FACTS, produit.source)
        assertEquals("Danone", produit.marque)
        assertEquals("3017620422003", produit.codeBarres)
        assertEquals("Yaourts", produit.categorie)
        assertEquals(55.5, produit.kcal!!, 0.0)
    }

    @Test
    fun la_recherche_borne_les_résultats_à_50_quand_la_requête_est_large() {
        SQLiteDatabase.openDatabase(databaseFile.path, null, SQLiteDatabase.OPEN_READWRITE).use { database ->
            database.beginTransaction()
            repeat(1_000) { index ->
                insert(
                    database,
                    id = "ciqual:eau:${index.toString().padStart(2, '0')}",
                    source = "CIQUAL",
                    nom = "Eau minérale $index",
                    nomNormalise = "eau minerale $index",
                    marque = null,
                    codeBarres = null,
                    categorie = "eaux",
                    kcal = 0.0,
                    proteines = 0.0,
                    glucides = 0.0,
                    lipides = 0.0,
                    liquide = true,
                )
            }
            database.setTransactionSuccessful()
            database.endTransaction()
        }
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        val resultats = repository.rechercher("eau")

        assertEquals(50, resultats.size)
        assertEquals(listOf("ciqual:1", "ciqual:2"), resultats.take(2).map { it.id })
        assertTrue(resultats.all { it.nomNormalise.contains("eau") })
    }

    @Test
    fun la_recherche_par_code_barres_retourne_le_produit_ou_null() {
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        val produit = repository.trouverParCodeBarres("3017620422003")

        assertEquals("off:3017620422003", produit?.id)
        assertEquals("Danone", produit?.marque)
        assertEquals(55.5, produit?.kcal!!, 0.0)
        assertNull(repository.trouverParCodeBarres("0000000000000"))
        assertNull(repository.trouverParCodeBarres(""))
    }

    @Test
    fun une_requête_vide_ou_blanche_ne_retourne_aucun_résultat() {
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        assertTrue(repository.rechercher("").isEmpty())
        assertTrue(repository.rechercher("   ").isEmpty())
    }

    @Test
    fun une_requête_sans_correspondance_retourne_une_liste_vide() {
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        assertTrue(repository.rechercher("chocolat").isEmpty())
    }

    @Test
    fun les_caractères_spéciaux_LIKE_sont_échappés() {
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        assertEquals(listOf("ciqual:1"), repository.rechercher("100%").map { it.id })
        assertEquals(listOf("ciqual:3"), repository.rechercher("a_b").map { it.id })
    }

    @Test
    fun un_aliment_liquide_est_relu_comme_liquide() {
        val repository = LocalAlimentRepository(databaseFile, portionDao)

        assertTrue(repository.rechercher("100%").single().liquide)
        assertFalse(repository.rechercher("1000").single().liquide)
    }

    private fun insert(
        database: SQLiteDatabase,
        id: String,
        source: String,
        nom: String,
        nomNormalise: String,
        marque: String?,
        codeBarres: String?,
        categorie: String?,
        kcal: Double?,
        proteines: Double?,
        glucides: Double?,
        lipides: Double?,
        liquide: Boolean = false,
    ) {
        val values = ContentValues().apply {
            put("id", id)
            put("source", source)
            put("nom", nom)
            put("nom_normalise", nomNormalise)
            put("marque", marque)
            put("code_barres", codeBarres)
            put("categorie", categorie)
            put("kcal", kcal)
            put("proteines", proteines)
            put("glucides", glucides)
            put("lipides", lipides)
            put("liquide", if (liquide) 1 else 0)
        }
        database.insertOrThrow("aliment", null, values)
    }
}
