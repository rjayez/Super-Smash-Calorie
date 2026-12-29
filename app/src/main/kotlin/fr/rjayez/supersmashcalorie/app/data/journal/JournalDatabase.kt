package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

const val JOURNAL_DATABASE_NAME = "journal.db"

@Dao
interface EntreeDao {
    @Query("SELECT * FROM entree WHERE jour = :jour ORDER BY id")
    fun entreesDuJour(jour: String): List<EntreeEntity>

    @Insert
    fun inserer(entite: EntreeEntity): Long

    @Update
    fun modifier(entite: EntreeEntity)

    @Query("DELETE FROM entree WHERE id = :id")
    fun supprimer(id: Long)
}

/** Ajoute l'unité de quantité aux entrées existantes, qui restent en grammes. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `entree` ADD COLUMN `unite` TEXT NOT NULL DEFAULT 'G'")
    }
}

@Database(entities = [EntreeEntity::class], version = 2, exportSchema = false)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun entreeDao(): EntreeDao
}
