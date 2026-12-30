package fr.rjayez.supersmashcalorie.domain

/** Port de la base utilisateur pour les Pesées. */
interface DepotPoids {
    fun pesees(): List<Pesee>
    fun enregistrerPesee(pesee: Pesee): Long
}
