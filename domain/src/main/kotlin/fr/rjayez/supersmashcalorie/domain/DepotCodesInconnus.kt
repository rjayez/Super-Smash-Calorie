package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDateTime

/** Port de la liste des codes-barres inconnus, stockée sur le téléphone sans appel réseau. */
interface DepotCodesInconnus {
    fun enregistrer(code: String, rencontre: LocalDateTime)
    fun codes(): List<CodeInconnu>
}
