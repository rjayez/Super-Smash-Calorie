package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import java.time.LocalDateTime

/** Journée locale de la date et de l'heure fournies, de minuit à minuit. */
fun journeeDe(dateHeure: LocalDateTime): LocalDate = dateHeure.toLocalDate()

/** Entrées d'une journée, regroupées par créneau et totalisées. */
data class Journee(
    val date: LocalDate,
    val entrees: List<Entree> = emptyList(),
) {
    fun entreesDuCreneau(creneau: Creneau): List<Entree> =
        entrees.filter { it.creneau == creneau }

    fun totalDuCreneau(creneau: Creneau): Apport =
        totalApport(entreesDuCreneau(creneau))
}
