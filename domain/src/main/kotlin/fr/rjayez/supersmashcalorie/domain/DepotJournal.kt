package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate

/** Port de la base utilisateur pour les entrées du journal, les combinaisons et les recettes. */
interface DepotJournal {
    fun entreesDuJour(jour: LocalDate): List<Entree>
    fun toutesLesEntrees(): List<Entree>
    fun enregistrerEntree(entree: Entree): Long
    fun enregistrerEntrees(entrees: List<Entree>)
    fun modifierEntree(entree: Entree)
    fun supprimerEntree(id: Long)
    fun combinaisons(): List<Combinaison>
    fun enregistrerCombinaison(combinaison: Combinaison): Long
    fun modifierCombinaison(combinaison: Combinaison)
    fun supprimerCombinaison(id: Long)
    fun recettes(): List<Recette>
    fun enregistrerRecette(recette: Recette): Long
    fun modifierRecette(recette: Recette)
    fun supprimerRecette(id: Long)
}
