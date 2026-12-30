package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Pesée de l'utilisateur : une date et un poids en kg. */
data class Pesee(
    val id: Long = 0,
    val date: LocalDate,
    val poidsKg: Double,
)

/** Erreurs de validation d'une Pesée. */
enum class ErreurPesee {
    DATE_INVALIDE,
    POIDS_INVALIDE,
}

/** Résultat explicite de la validation d'une Pesée. */
sealed interface ResultatPesee {
    data class Valide(val pesee: Pesee) : ResultatPesee
    data class Invalide(val erreur: ErreurPesee) : ResultatPesee
}

/** Valide une Pesée saisie au clavier : date AAAA-MM-JJ, poids fini et positif (virgule acceptée). */
fun validerSaisiePesee(dateSaisie: String, poidsSaisie: String): ResultatPesee {
    val date = try {
        LocalDate.parse(dateSaisie.trim())
    } catch (e: DateTimeParseException) {
        return ResultatPesee.Invalide(ErreurPesee.DATE_INVALIDE)
    }
    val poids = poidsSaisie.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
        ?: return ResultatPesee.Invalide(ErreurPesee.POIDS_INVALIDE)
    if (poids <= 0.0) return ResultatPesee.Invalide(ErreurPesee.POIDS_INVALIDE)
    return ResultatPesee.Valide(Pesee(date = date, poidsKg = poids))
}

/** Nombre de jours de la fenêtre de tendance, aujourd'hui inclus. */
const val FENETRE_TENDANCE_JOURS = 21L

/** Nombre minimal de Pesées dans la fenêtre pour calculer une tendance. */
const val PESEES_MIN_TENDANCE = 3

/**
 * Tendance du poids sur les 21 derniers jours à la date donnée : pente de la droite de
 * régression linéaire, en kg par semaine. Nulle avec moins de 3 Pesées dans la fenêtre,
 * ou quand toutes les Pesées tombent le même jour. La date passe en paramètre.
 */
fun tendancePoids(pesees: List<Pesee>, date: LocalDate): Double? {
    val debut = date.minusDays(FENETRE_TENDANCE_JOURS - 1)
    val dansFenetre = pesees.filter { !it.date.isBefore(debut) && !it.date.isAfter(date) }
    if (dansFenetre.size < PESEES_MIN_TENDANCE) return null
    val jours = dansFenetre.map { it.date.toEpochDay().toDouble() }
    val poids = dansFenetre.map { it.poidsKg }
    val moyenneJours = jours.average()
    val moyennePoids = poids.average()
    var numerateur = 0.0
    var denominateur = 0.0
    for (i in jours.indices) {
        val ecartJour = jours[i] - moyenneJours
        numerateur += ecartJour * (poids[i] - moyennePoids)
        denominateur += ecartJour * ecartJour
    }
    if (denominateur == 0.0) return null
    return numerateur / denominateur * 7.0
}
