package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle

/** Ligne Room d'une portion personnelle : une seule portion par aliment. */
@Entity(tableName = "portion_personnelle")
data class PortionPersonnelleEntity(
    @PrimaryKey val alimentId: String,
    val nom: String,
    val grammes: Double,
)

/** Convertit la ligne Room d'une portion personnelle en portion du domaine. */
internal fun PortionPersonnelleEntity.toPortionPersonnelle(): PortionPersonnelle = PortionPersonnelle(
    alimentId = alimentId,
    nom = nom,
    grammes = grammes,
)

/** Convertit une portion personnelle du domaine en ligne Room. */
internal fun PortionPersonnelle.toPortionPersonnelleEntity(): PortionPersonnelleEntity =
    PortionPersonnelleEntity(
        alimentId = alimentId,
        nom = nom,
        grammes = grammes,
    )
