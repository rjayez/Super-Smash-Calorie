package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ligne Room d'une recette : nom, poids cuit et nombre de parts. */
@Entity(tableName = "recette")
data class RecetteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    val poidsCuitG: Double,
    val nombreParts: Int,
)

/** Ligne d'ingrédient d'une recette, rattachée à sa recette. */
@Entity(tableName = "ingredient_recette")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recetteId: Long,
    val alimentId: String,
    val alimentNom: String,
    val quantiteG: Double,
)
