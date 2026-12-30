package fr.rjayez.supersmashcalorie.domain

/** Port de la base utilisateur pour le profil et l'Écart courant. */
interface DepotProfil {
    fun profil(): Profil?
    fun enregistrerProfil(profil: Profil)
}
