package fr.rjayez.supersmashcalorie.domain

/** Port de la base locale des aliments. */
interface DepotAliments {
    fun trouverParId(id: String): Aliment?
    fun trouverParCodeBarres(code: String): Aliment?
    fun rechercher(requete: String): List<Aliment>
}
