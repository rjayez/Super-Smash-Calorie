package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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

    @Query("SELECT * FROM entree ORDER BY jour DESC, id DESC")
    fun toutesLesEntrees(): List<EntreeEntity>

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

@Dao
interface RecetteDao {
    @Query("SELECT * FROM recette ORDER BY id")
    fun recettes(): List<RecetteEntity>

    @Query("SELECT * FROM ingredient_recette WHERE recetteId = :recetteId ORDER BY id")
    fun ingredients(recetteId: Long): List<IngredientEntity>

    @Insert
    fun inserer(recette: RecetteEntity): Long

    @Update
    fun modifier(recette: RecetteEntity)

    @Query("DELETE FROM recette WHERE id = :id")
    fun supprimer(id: Long)

    @Insert
    fun insererIngredients(ingredients: List<IngredientEntity>)

    @Query("DELETE FROM ingredient_recette WHERE recetteId = :recetteId")
    fun supprimerIngredients(recetteId: Long)

    /** Insère une recette et ses ingrédients dans une seule transaction. */
    @Transaction
    fun enregistrerAvecIngredients(recette: RecetteEntity, ingredients: List<IngredientEntity>): Long {
        val id = inserer(recette)
        insererIngredients(ingredients.map { it.copy(recetteId = id) })
        return id
    }

    /** Remplace les champs et les ingrédients d'une recette dans une seule transaction. */
    @Transaction
    fun modifierAvecIngredients(recette: RecetteEntity, ingredients: List<IngredientEntity>) {
        modifier(recette)
        supprimerIngredients(recette.id)
        insererIngredients(ingredients)
    }

    /** Supprime une recette et ses ingrédients dans une seule transaction. */
    @Transaction
    fun supprimerAvecIngredients(id: Long) {
        supprimerIngredients(id)
        supprimer(id)
    }
}

@Dao
interface ProfilDao {
    @Query("SELECT * FROM profil WHERE id = 1")
    fun profil(): ProfilEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun enregistrer(profil: ProfilEntity)
}

@Dao
interface PeseeDao {
    @Query("SELECT * FROM pesee ORDER BY date, id")
    fun pesees(): List<PeseeEntity>

    @Insert
    fun inserer(pesee: PeseeEntity): Long
}

@Dao
interface PortionPersonnelleDao {
    @Query("SELECT * FROM portion_personnelle WHERE alimentId = :alimentId")
    fun portion(alimentId: String): PortionPersonnelleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun enregistrer(portion: PortionPersonnelleEntity)
}

@Dao
interface CodeInconnuDao {
    @Query("SELECT * FROM code_inconnu ORDER BY code")
    fun codes(): List<CodeInconnuEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun enregistrer(entite: CodeInconnuEntity)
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

/** Ajoute les tables des recettes à la base utilisateur version 3. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `recette` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nom` TEXT NOT NULL, " +
                "`poidsCuitG` REAL NOT NULL, `nombreParts` INTEGER NOT NULL)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `ingredient_recette` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`recetteId` INTEGER NOT NULL, `alimentId` TEXT NOT NULL, " +
                "`alimentNom` TEXT NOT NULL, `quantiteG` REAL NOT NULL)",
        )
    }
}

/** Ajoute la table du profil à la base utilisateur version 4. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `profil` (" +
                "`id` INTEGER NOT NULL, `sexe` TEXT NOT NULL, `age` INTEGER NOT NULL, " +
                "`tailleCm` REAL NOT NULL, `poidsKg` REAL NOT NULL, `activite` TEXT NOT NULL, " +
                "`ecart` REAL NOT NULL, PRIMARY KEY(`id`))",
        )
    }
}

/** Ajoute la table des Pesées à la base utilisateur version 5. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `pesee` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, " +
                "`poidsKg` REAL NOT NULL)",
        )
    }
}

/** Ajoute la table des portions personnelles à la base utilisateur version 6. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `portion_personnelle` (" +
                "`alimentId` TEXT NOT NULL, `nom` TEXT NOT NULL, `grammes` REAL NOT NULL, " +
                "PRIMARY KEY(`alimentId`))",
        )
    }
}

/** Ajoute la table des codes-barres inconnus à la base utilisateur version 7. */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `code_inconnu` (" +
                "`code` TEXT NOT NULL, `derniereRencontre` TEXT NOT NULL, PRIMARY KEY(`code`))",
        )
    }
}

@Database(
    entities = [
        EntreeEntity::class,
        CombinaisonEntity::class,
        LigneCombinaisonEntity::class,
        RecetteEntity::class,
        IngredientEntity::class,
        ProfilEntity::class,
        PeseeEntity::class,
        PortionPersonnelleEntity::class,
        CodeInconnuEntity::class,
    ],
    version = 8,
    exportSchema = false,
)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun entreeDao(): EntreeDao
    abstract fun combinaisonDao(): CombinaisonDao
    abstract fun recetteDao(): RecetteDao
    abstract fun profilDao(): ProfilDao
    abstract fun peseeDao(): PeseeDao
    abstract fun portionPersonnelleDao(): PortionPersonnelleDao
    abstract fun codeInconnuDao(): CodeInconnuDao
}
