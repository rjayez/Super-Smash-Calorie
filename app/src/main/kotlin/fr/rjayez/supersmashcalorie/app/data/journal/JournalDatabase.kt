package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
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

    @Insert
    fun insererToutes(entites: List<EntreeEntity>): List<Long>

    @Update
    fun modifier(entite: EntreeEntity)

    @Query("DELETE FROM entree WHERE id = :id")
    fun supprimer(id: Long)
}

@Dao
interface CombinaisonDao {
    @Query("SELECT * FROM combinaison ORDER BY id")
    fun combinaisons(): List<CombinaisonEntity>

    @Query("SELECT * FROM ligne_combinaison WHERE combinaisonId = :combinaisonId ORDER BY id")
    fun lignes(combinaisonId: Long): List<LigneCombinaisonEntity>

    @Insert
    fun inserer(combinaison: CombinaisonEntity): Long

    @Update
    fun modifier(combinaison: CombinaisonEntity)

    @Query("DELETE FROM combinaison WHERE id = :id")
    fun supprimer(id: Long)

    @Insert
    fun insererLignes(lignes: List<LigneCombinaisonEntity>)

    @Query("DELETE FROM ligne_combinaison WHERE combinaisonId = :combinaisonId")
    fun supprimerLignes(combinaisonId: Long)

    /** Insère une combinaison et ses lignes dans une seule transaction. */
    @Transaction
    fun enregistrerAvecLignes(combinaison: CombinaisonEntity, lignes: List<LigneCombinaisonEntity>): Long {
        val id = inserer(combinaison)
        insererLignes(lignes.map { it.copy(combinaisonId = id) })
        return id
    }

    /** Remplace le nom et les lignes d'une combinaison dans une seule transaction. */
    @Transaction
    fun modifierAvecLignes(combinaison: CombinaisonEntity, lignes: List<LigneCombinaisonEntity>) {
        modifier(combinaison)
        supprimerLignes(combinaison.id)
        insererLignes(lignes)
    }

    /** Supprime une combinaison et ses lignes dans une seule transaction. */
    @Transaction
    fun supprimerAvecLignes(id: Long) {
        supprimerLignes(id)
        supprimer(id)
    }
}

/** Ajoute les tables des combinaisons à la base utilisateur version 1. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `combinaison` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nom` TEXT NOT NULL)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `ligne_combinaison` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`combinaisonId` INTEGER NOT NULL, `alimentId` TEXT NOT NULL, " +
                "`alimentNom` TEXT NOT NULL, `quantiteG` REAL NOT NULL)",
        )
    }
}

/** Ajoute l'unité de quantité aux entrées existantes, qui restent en grammes. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `entree` ADD COLUMN `unite` TEXT NOT NULL DEFAULT 'G'")
    }
}

@Database(
    entities = [EntreeEntity::class, CombinaisonEntity::class, LigneCombinaisonEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun entreeDao(): EntreeDao
    abstract fun combinaisonDao(): CombinaisonDao
}
