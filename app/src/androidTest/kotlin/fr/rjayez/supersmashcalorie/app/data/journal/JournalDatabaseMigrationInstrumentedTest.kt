package fr.rjayez.supersmashcalorie.app.data.journal

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalDatabaseMigrationInstrumentedTest {
    private lateinit var context: Context
    private lateinit var databaseName: String
    private var database: JournalDatabase? = null

    @Before
    fun chooseDatabaseName() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        databaseName = "journal-migration-test-${System.nanoTime()}.db"
    }

    @After
    fun deleteDatabase() {
        database?.close()
        database = null
        context.deleteDatabase(databaseName)
    }

    @Test
    fun la_migration_de_la_version_3_vers_la_version_4_conserve_les_données_et_ajoute_les_recettes() {
        val fichier = context.getDatabasePath(databaseName)
        fichier.parentFile?.mkdirs()
        val sqlite = SQLiteDatabase.openOrCreateDatabase(fichier, null)
        sqlite.execSQL(
            "CREATE TABLE `entree` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `jour` TEXT NOT NULL, " +
                "`creneau` TEXT NOT NULL, `alimentId` TEXT NOT NULL, `alimentNom` TEXT NOT NULL, " +
                "`quantiteG` REAL NOT NULL, `kcalPour100g` REAL, `proteinesPour100g` REAL, " +
                "`glucidesPour100g` REAL, `lipidesPour100g` REAL, `unite` TEXT NOT NULL)",
        )
        sqlite.execSQL(
            "CREATE TABLE `combinaison` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nom` TEXT NOT NULL)",
        )
        sqlite.execSQL(
            "CREATE TABLE `ligne_combinaison` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `combinaisonId` INTEGER NOT NULL, " +
                "`alimentId` TEXT NOT NULL, `alimentNom` TEXT NOT NULL, `quantiteG` REAL NOT NULL)",
        )
        sqlite.execSQL(
            "INSERT INTO entree (jour, creneau, alimentId, alimentNom, quantiteG, kcalPour100g, unite) " +
                "VALUES ('2026-12-27', 'PETIT_DEJEUNER', 'ciqual:13005', 'Banane', 150.0, 89.0, 'G')",
        )
        sqlite.execSQL("INSERT INTO combinaison (nom) VALUES ('Petit-déjeuner')")
        sqlite.execSQL(
            "INSERT INTO ligne_combinaison (combinaisonId, alimentId, alimentNom, quantiteG) " +
                "VALUES (1, 'ciqual:7003', 'Pain baguette', 60.0)",
        )
        sqlite.version = 3
        sqlite.close()

        val db = Room.databaseBuilder(context, JournalDatabase::class.java, databaseName)
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
            )
            .allowMainThreadQueries()
            .build()
        database = db
        val repository = RoomJournalRepository(db.entreeDao(), db.combinaisonDao(), db.recetteDao())

        val entree = repository.entreesDuJour(LocalDate.of(2026, 12, 27)).single()
        assertEquals("Banane", entree.alimentNom)
        assertEquals(Unite.G, entree.unite)
        assertEquals(150.0, entree.quantiteG, 0.0)
        assertNull(entree.lipidesPour100g)
        assertEquals("Petit-déjeuner", repository.combinaisons().single().nom)

        val recette = Recette(
            id = 0,
            nom = "Gâteau",
            ingredients = listOf(Ingredient("ciqual:4001", "Farine de blé", 400.0)),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )
        val id = repository.enregistrerRecette(recette)
        assertEquals(listOf(recette.copy(id = id)), repository.recettes())
        val profil = Profil(Sexe.HOMME, 35, 175.0, 80.0, NiveauActivite.LEGERE)
        RoomProfilRepository(db.profilDao()).enregistrerProfil(profil)
        assertEquals(profil, RoomProfilRepository(db.profilDao()).profil())
        val poidsRepository = RoomPoidsRepository(db.peseeDao())
        val pesee = Pesee(date = LocalDate.of(2026, 12, 30), poidsKg = 79.5)
        val idPesee = poidsRepository.enregistrerPesee(pesee)
        assertEquals(listOf(pesee.copy(id = idPesee)), poidsRepository.pesees())
        val portionDao = db.portionPersonnelleDao()
        val portion = PortionPersonnelle("ciqual:9811", "mon bol de pâtes", 280.0)
        portionDao.enregistrer(portion.toPortionPersonnelleEntity())
        assertEquals(portion, portionDao.portion("ciqual:9811")?.toPortionPersonnelle())
        val codeInconnu = CodeInconnuEntity("96385074", "2027-01-02T18:30")
        db.codeInconnuDao().enregistrer(codeInconnu)
        assertEquals(listOf(codeInconnu), db.codeInconnuDao().codes())
        assertEquals(8, db.openHelper.readableDatabase.version)
        db.close()
        database = null
        val reopened = Room.databaseBuilder(context, JournalDatabase::class.java, databaseName)
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
            )
            .allowMainThreadQueries()
            .build()
        database = reopened
        assertEquals(
            portion,
            reopened.portionPersonnelleDao().portion("ciqual:9811")?.toPortionPersonnelle(),
        )
    }
}
