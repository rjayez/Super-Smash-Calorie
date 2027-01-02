package fr.rjayez.supersmashcalorie.app.data.journal

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomJournalRepositoryInstrumentedTest {
    private lateinit var context: Context
    private lateinit var databaseName: String
    private var database: JournalDatabase? = null

    @Before
    fun chooseDatabaseName() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        databaseName = "journal-test-${System.nanoTime()}.db"
    }

    @After
    fun deleteDatabase() {
        database?.close()
        database = null
        context.deleteDatabase(databaseName)
    }

    @Test
    fun les_entrées_enregistrées_sont_relues_après_réouverture_de_la_base() {
        val premier = openRepository()
        val id1 = premier.enregistrerEntree(banane.copy(id = 0))
        val id2 = premier.enregistrerEntree(banane.copy(id = 0, creneau = Creneau.DINER, quantiteG = 120.0))
        assertEquals(1L, id1)
        assertEquals(2L, id2)
        closeDatabase()

        val second = openRepository()

        assertEquals(
            listOf(
                banane.copy(id = 1),
                banane.copy(id = 2, creneau = Creneau.DINER, quantiteG = 120.0),
            ),
            second.entreesDuJour(jour),
        )
        assertEquals(
            listOf(
                banane.copy(id = 2, creneau = Creneau.DINER, quantiteG = 120.0),
                banane.copy(id = 1),
            ),
            second.toutesLesEntrees(),
        )
    }

    @Test
    fun la_modification_et_la_suppression_sont_persistées_après_réouverture() {
        val premier = openRepository()
        val id = premier.enregistrerEntree(banane.copy(id = 0))
        premier.modifierEntree(banane.copy(id = id, quantiteG = 200.0))
        val idSupprime = premier.enregistrerEntree(banane.copy(id = 0, alimentNom = "Pomme"))
        premier.supprimerEntree(idSupprime)
        closeDatabase()

        val second = openRepository()

        assertEquals(listOf(banane.copy(id = 1, quantiteG = 200.0)), second.entreesDuJour(jour))
    }

    @Test
    fun les_valeurs_inconnues_restent_nulles_et_les_jours_sont_séparés() {
        val premier = openRepository()
        premier.enregistrerEntree(
            banane.copy(id = 0, kcalPour100g = null, glucidesPour100g = null),
        )
        premier.enregistrerEntree(banane.copy(id = 0, jour = jour.plusDays(1)))
        closeDatabase()

        val second = openRepository()

        val entree = second.entreesDuJour(jour).single()
        assertNull(entree.kcalPour100g)
        assertNull(entree.glucidesPour100g)
        assertEquals(banane.alimentNom, entree.alimentNom)
        assertEquals(1, second.entreesDuJour(jour.plusDays(1)).size)
        assertTrue(second.entreesDuJour(jour.plusDays(2)).isEmpty())
    }

    @Test
    fun une_entrée_de_la_base_version_1_reste_en_grammes_après_migration_vers_la_version_7() {
        val fichier = context.getDatabasePath(databaseName)
        fichier.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(fichier, null).use { base ->
            base.execSQL(
                "CREATE TABLE IF NOT EXISTS `entree` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`jour` TEXT NOT NULL, `creneau` TEXT NOT NULL, " +
                    "`alimentId` TEXT NOT NULL, `alimentNom` TEXT NOT NULL, " +
                    "`quantiteG` REAL NOT NULL, `kcalPour100g` REAL, " +
                    "`proteinesPour100g` REAL, `glucidesPour100g` REAL, " +
                    "`lipidesPour100g` REAL)",
            )
            base.execSQL(
                "INSERT INTO `entree` (`jour`, `creneau`, `alimentId`, `alimentNom`, `quantiteG`, " +
                    "`kcalPour100g`, `proteinesPour100g`, `glucidesPour100g`, `lipidesPour100g`) " +
                    "VALUES ('2026-12-27', 'PETIT_DEJEUNER', 'ciqual:13005', 'Banane', 150.0, " +
                    "89.0, 1.1, 19.7, NULL)",
            )
            base.version = 1
        }

        val repository = openRepository()

        val entree = repository.entreesDuJour(jour).single()
        assertEquals(Unite.G, entree.unite)
        assertEquals(150.0, entree.quantiteG, 0.0)
        assertEquals(banane.copy(id = 1), entree)
        assertEquals(7, database!!.openHelper.readableDatabase.version)
        assertTrue(repository.combinaisons().isEmpty())
    }

    @Test
    fun l_unité_est_conservée_après_réouverture_de_la_base() {
        val premier = openRepository()
        premier.enregistrerEntree(banane.copy(id = 0, quantiteG = 330.0, unite = Unite.CL))
        closeDatabase()

        val second = openRepository()

        val entree = second.entreesDuJour(jour).single()
        assertEquals(Unite.CL, entree.unite)
        assertEquals(330.0, entree.quantiteG, 0.0)
    }

    @Test
    fun les_combinaisons_sont_conservées_après_réouverture_de_la_base() {
        val premier = openRepository()
        premier.enregistrerCombinaison(combinaison)
        closeDatabase()

        val second = openRepository()

        assertEquals(listOf(combinaison.copy(id = 1)), second.combinaisons())
    }

    @Test
    fun la_modification_et_la_suppression_d_une_combinaison_sont_persistées() {
        val premier = openRepository()
        val id = premier.enregistrerCombinaison(combinaison)
        premier.modifierCombinaison(combinaison.copy(id = id, nom = "Petit-déjeuner léger"))
        closeDatabase()

        val second = openRepository()
        assertEquals("Petit-déjeuner léger", second.combinaisons().single().nom)

        second.supprimerCombinaison(id)
        closeDatabase()

        val troisieme = openRepository()
        assertTrue(troisieme.combinaisons().isEmpty())
    }

    @Test
    fun les_recettes_sont_conservées_après_réouverture_de_la_base() {
        val premier = openRepository()
        val id = premier.enregistrerRecette(recette)
        closeDatabase()

        val second = openRepository()
        assertEquals(listOf(recette.copy(id = id)), second.recettes())

        second.modifierRecette(recette.copy(id = id, nom = "Gâteau léger", nombreParts = 6))
        second.supprimerRecette(id)
        closeDatabase()

        val troisieme = openRepository()
        assertTrue(troisieme.recettes().isEmpty())
    }

    private fun openRepository(): RoomJournalRepository {
        val db = Room.databaseBuilder(context, JournalDatabase::class.java, databaseName)
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
            )
            .allowMainThreadQueries()
            .build()
        database = db
        return RoomJournalRepository(db.entreeDao(), db.combinaisonDao(), db.recetteDao())
    }

    private fun closeDatabase() {
        database?.close()
        database = null
    }

    private companion object {
        val jour: LocalDate = LocalDate.of(2026, 12, 27)
        val combinaison = Combinaison(
            id = 0,
            nom = "Petit-déjeuner",
            lignes = listOf(
                LigneCombinaison("ciqual:7003", "Pain baguette", 60.0),
                LigneCombinaison("ciqual:17001", "Beurre doux", 10.0),
            ),
        )
        val recette = Recette(
            id = 0,
            nom = "Gâteau",
            ingredients = listOf(
                Ingredient("ciqual:4001", "Farine de blé", 400.0),
                Ingredient("ciqual:22000", "Œuf", 400.0),
            ),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )
        val banane = Entree(
            id = 0,
            jour = jour,
            creneau = Creneau.PETIT_DEJEUNER,
            alimentId = "ciqual:13005",
            alimentNom = "Banane",
            quantiteG = 150.0,
            kcalPour100g = 89.0,
            proteinesPour100g = 1.1,
            glucidesPour100g = 19.7,
            lipidesPour100g = null,
        )
    }
}
