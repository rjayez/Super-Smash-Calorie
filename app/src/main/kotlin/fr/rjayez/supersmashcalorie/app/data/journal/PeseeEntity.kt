package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ligne Room d'une Pesée : date au format AAAA-MM-JJ et poids en kg. */
@Entity(tableName = "pesee")
data class PeseeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val poidsKg: Double,
)
