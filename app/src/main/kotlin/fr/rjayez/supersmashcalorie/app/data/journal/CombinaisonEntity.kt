package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ligne Room d'une combinaison : un aliment et une quantité en grammes. */
@Entity(tableName = "combinaison")
data class CombinaisonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
)

/** Ligne d'aliment d'une combinaison, rattachée à sa combinaison. */
@Entity(tableName = "ligne_combinaison")
data class LigneCombinaisonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val combinaisonId: Long,
    val alimentId: String,
    val alimentNom: String,
    val quantiteG: Double,
)
