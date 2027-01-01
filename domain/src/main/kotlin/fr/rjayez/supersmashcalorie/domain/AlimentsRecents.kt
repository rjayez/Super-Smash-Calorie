package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate

/** Aliments proposés quand le champ de recherche est vide : récents puis fréquents. */
data class HistoriqueAliments(
    val recents: List<String>,
    val frequents: List<String>,
)

private const val LIMITE_ALIMENTS = 5
private const val FENETRE_FREQUENTS_JOURS = 30L

/**
 * Calcule les 5 derniers aliments distincts ajoutés, du plus récent au plus ancien,
 * puis les 5 aliments les plus ajoutés sur les 30 derniers jours (aujourd'hui inclus),
 * hors aliments déjà présents dans les récents. Un ajout est daté par sa journée puis son id.
 */
fun alimentsRecentsEtFrequents(
    entrees: List<Entree>,
    date: LocalDate,
): HistoriqueAliments {
    val plusRecentDAbord = entrees.sortedWith(
        compareByDescending<Entree> { it.jour }.thenByDescending { it.id },
    )
    val ordreDistinct = plusRecentDAbord.map { it.alimentId }.distinct()
    val recents = ordreDistinct.take(LIMITE_ALIMENTS)
    val positionRecente = ordreDistinct.withIndex().associate { (index, id) -> id to index }
    val debutFenetre = date.minusDays(FENETRE_FREQUENTS_JOURS - 1)
    val frequents = entrees
        .filter { it.jour >= debutFenetre && it.jour <= date }
        .groupingBy { it.alimentId }
        .eachCount()
        .entries
        .filter { it.key !in recents }
        .sortedWith(
            compareByDescending<Map.Entry<String, Int>> { it.value }
                .thenBy { positionRecente.getValue(it.key) },
        )
        .map { it.key }
        .take(LIMITE_ALIMENTS)
    return HistoriqueAliments(recents = recents, frequents = frequents)
}
