package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ligne Room d'une entrée du journal, avec ses valeurs figées pour 100 g. */
@Entity(tableName = "entree")
data class EntreeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jour: String,
    val creneau: String,
    val alimentId: String,
    val alimentNom: String,
    val quantiteG: Double,
    val kcalPour100g: Double?,
    val proteinesPour100g: Double?,
    val glucidesPour100g: Double?,
    val lipidesPour100g: Double?,
    val unite: String = "G",
)
