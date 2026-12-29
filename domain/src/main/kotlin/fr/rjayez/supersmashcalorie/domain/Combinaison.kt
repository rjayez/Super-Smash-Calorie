package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate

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

/** Erreurs de l'ajout rapide d'une combinaison à un créneau. */
enum class ErreurAjoutCombinaison {
    ALIMENT_INTROUVABLE,
    QUANTITE_INVALIDE,
}

/** Résultat explicite de l'ajout rapide d'une combinaison. */
sealed interface ResultatAjoutCombinaison {
    data class Valide(val entrees: List<Entree>) : ResultatAjoutCombinaison
    data class Invalide(val erreur: ErreurAjoutCombinaison) : ResultatAjoutCombinaison
}

/**
 * Crée une entrée par ligne de la combinaison dans le créneau du jour, avec les mêmes
 * règles que la saisie manuelle : valeurs figées de chaque aliment et calcul au prorata.
 */
fun creerEntreesCombinaison(
    jour: LocalDate,
    creneau: Creneau,
    combinaison: Combinaison,
    trouverAliment: (String) -> Aliment?,
): ResultatAjoutCombinaison {
    val entrees = mutableListOf<Entree>()
    for (ligne in combinaison.lignes) {
        if (!ligne.quantiteG.isFinite() || ligne.quantiteG <= 0.0) {
            return ResultatAjoutCombinaison.Invalide(ErreurAjoutCombinaison.QUANTITE_INVALIDE)
        }
        val aliment = trouverAliment(ligne.alimentId)
            ?: return ResultatAjoutCombinaison.Invalide(ErreurAjoutCombinaison.ALIMENT_INTROUVABLE)
        entrees += creerEntree(jour, creneau, aliment, ligne.quantiteG)
    }
    return ResultatAjoutCombinaison.Valide(entrees)
}
