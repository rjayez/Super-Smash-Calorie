package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ligne Room du profil utilisateur : une seule ligne, identifiée par l'identifiant 1. */
@Entity(tableName = "profil")
data class ProfilEntity(
    @PrimaryKey val id: Int = 1,
    val sexe: String,
    val age: Int,
    val tailleCm: Double,
    val poidsKg: Double,
    val activite: String,
    val ecart: Double,
)
