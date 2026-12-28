package fr.rjayez.supersmashcalorie.domain

/** Ligne d'une combinaison : un aliment et une quantité en grammes. */
data class LigneCombinaison(
    val alimentId: String,
    val alimentNom: String,
    val quantiteG: Double,
)

/** Repas sauvegardé composé d'un nom et de lignes (aliment, grammes). */
data class Combinaison(
    val id: Long = 0,
    val nom: String,
    val lignes: List<LigneCombinaison>,
)

/** Erreurs de validation d'une combinaison. */
enum class ErreurCombinaison {
    NOM_VIDE,
    SANS_LIGNE,
    QUANTITE_INVALIDE,
}

/** Résultat explicite de la validation d'une combinaison. */
sealed interface ResultatCombinaison {
    data class Valide(val combinaison: Combinaison) : ResultatCombinaison
    data class Invalide(val erreur: ErreurCombinaison) : ResultatCombinaison
}

/**
 * Valide une combinaison : un nom non vide, au moins une ligne, et chaque quantité
 * finie et strictement positive. Le nom valide est débarrassé de ses espaces de bord.
 */
fun validerCombinaison(combinaison: Combinaison): ResultatCombinaison {
    if (combinaison.nom.isBlank()) return ResultatCombinaison.Invalide(ErreurCombinaison.NOM_VIDE)
    if (combinaison.lignes.isEmpty()) return ResultatCombinaison.Invalide(ErreurCombinaison.SANS_LIGNE)
    if (combinaison.lignes.any { !it.quantiteG.isFinite() || it.quantiteG <= 0.0 }) {
        return ResultatCombinaison.Invalide(ErreurCombinaison.QUANTITE_INVALIDE)
    }
    return ResultatCombinaison.Valide(combinaison.copy(nom = combinaison.nom.trim()))
}
