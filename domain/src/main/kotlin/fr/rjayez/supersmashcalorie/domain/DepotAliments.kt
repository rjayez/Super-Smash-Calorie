package fr.rjayez.supersmashcalorie.domain

/** Port de la base locale des aliments et des portions personnelles. */
interface DepotAliments {
    fun trouverParId(id: String): Aliment?
    fun trouverParCodeBarres(code: String): Aliment?
    fun rechercher(requete: String): List<Aliment>
    fun portionPersonnelle(alimentId: String): PortionPersonnelle?
    fun enregistrerPortionPersonnelle(portion: PortionPersonnelle)
}
