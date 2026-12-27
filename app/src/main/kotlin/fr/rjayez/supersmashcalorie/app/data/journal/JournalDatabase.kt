package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update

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

@Database(entities = [EntreeEntity::class], version = 1, exportSchema = false)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun entreeDao(): EntreeDao
}
