package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate

/** Tendance visée par l'Écart initial : perte de 0,25 kg par semaine. */
const val TENDANCE_CIBLE = -0.25

/**
 * Écart à la cible au-delà duquel la tendance est jugée nettement trop lente ou trop rapide.
 * Une tendance supérieure ou égale à 0 kg par semaine est trop lente ; une tendance
 * inférieure à -0,5 kg par semaine (perte de plus de 0,5 kg) est trop rapide.
 */
const val SEUIL_TENDANCE = 0.25

/** Variation de l'Écart proposée quand la tendance s'écarte nettement de la cible. */
const val PAS_AJUSTEMENT_ECART = 100.0

/** Sens de l'ajustement proposé pour l'objectif calorique. */
enum class SensAjustement {
    BAISSER_OBJECTIF,
    AUGMENTER_OBJECTIF,
}

/** Proposition d'ajustement de l'Écart : jamais appliquée sans l'accord de l'utilisateur. */
data class PropositionAjustement(
    val sens: SensAjustement,
    val tendance: Double,
    val nouvelEcart: Double,
    val objectifActuel: Int,
    val nouvelObjectif: Int,
)

/**
 * Proposition d'ajustement de l'Écart selon la tendance du poids sur 21 jours à la date donnée.
 * Perte trop lente : Écart augmenté de 100 kcal (objectif plus bas). Perte trop rapide :
 * Écart diminué de 100 kcal (objectif plus haut). Le Plancher s'applique toujours. Aucune
 * proposition sans tendance ou quand l'objectif ne change pas (objectif déjà au Plancher).
 */
fun propositionAjustement(profil: Profil, pesees: List<Pesee>, date: LocalDate): PropositionAjustement? {
    val tendance = tendancePoids(pesees, date) ?: return null
    val sens = when {
        tendance >= TENDANCE_CIBLE + SEUIL_TENDANCE -> SensAjustement.BAISSER_OBJECTIF
        tendance < TENDANCE_CIBLE - SEUIL_TENDANCE -> SensAjustement.AUGMENTER_OBJECTIF
        else -> return null
    }
    val variation = when (sens) {
        SensAjustement.BAISSER_OBJECTIF -> PAS_AJUSTEMENT_ECART
        SensAjustement.AUGMENTER_OBJECTIF -> -PAS_AJUSTEMENT_ECART
    }
    val nouvelEcart = profil.ecart + variation
    val objectifActuel = objectifCalorique(profil)
    val nouvelObjectif = objectifCalorique(profil.copy(ecart = nouvelEcart))
    if (nouvelObjectif == objectifActuel) return null
    return PropositionAjustement(
        sens = sens,
        tendance = tendance,
        nouvelEcart = nouvelEcart,
        objectifActuel = objectifActuel,
        nouvelObjectif = nouvelObjectif,
    )
}

/** Applique une proposition acceptée : le Profil prend le nouvel Écart. */
fun accepterProposition(profil: Profil, proposition: PropositionAjustement): Profil =
    profil.copy(ecart = proposition.nouvelEcart)
