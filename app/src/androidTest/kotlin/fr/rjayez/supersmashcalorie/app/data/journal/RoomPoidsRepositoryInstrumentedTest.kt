package fr.rjayez.supersmashcalorie.app.data.journal

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fr.rjayez.supersmashcalorie.domain.Pesee
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPoidsRepositoryInstrumentedTest {
    private lateinit var context: Context
    private lateinit var databaseName: String
    private var database: JournalDatabase? = null

    @Before
    fun chooseDatabaseName() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        databaseName = "poids-test-${System.nanoTime()}.db"
    }

    @After
    fun deleteDatabase() {
        database?.close()
        database = null
        context.deleteDatabase(databaseName)
    }

    @Test
    fun l_historique_des_Pesées_est_conservé_après_fermeture_et_relance() {
        val premier = openRepository()
        val id1 = premier.enregistrerPesee(Pesee(date = LocalDate.of(2026, 12, 16), poidsKg = 80.0))
        val id2 = premier.enregistrerPesee(Pesee(date = LocalDate.of(2026, 12, 30), poidsKg = 79.5))
        assertEquals(1L, id1)
        assertEquals(2L, id2)
        closeDatabase()

        val second = openRepository()

        assertEquals(
            listOf(
                Pesee(id = 1, date = LocalDate.of(2026, 12, 16), poidsKg = 80.0),
                Pesee(id = 2, date = LocalDate.of(2026, 12, 30), poidsKg = 79.5),
            ),
            second.pesees(),
        )
    }

    private fun openRepository(): RoomPoidsRepository {
        val db = Room.databaseBuilder(context, JournalDatabase::class.java, databaseName)
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
            )
            .allowMainThreadQueries()
            .build()
        database = db
        return RoomPoidsRepository(db.peseeDao())
    }

    private fun closeDatabase() {
        database?.close()
        database = null
    }
}
