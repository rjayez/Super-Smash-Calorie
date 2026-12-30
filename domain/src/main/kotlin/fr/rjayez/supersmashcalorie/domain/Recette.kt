package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate

/** Ingrédient d'une recette : un aliment de la base et une quantité en grammes. */
data class Ingredient(
    val alimentId: String,
    val alimentNom: String,
    val quantiteG: Double,
)

/** Plat maison : un nom, des ingrédients, le poids total cuit et un nombre de parts. */
data class Recette(
    val id: Long = 0,
    val nom: String,
    val ingredients: List<Ingredient>,
    val poidsCuitG: Double,
    val nombreParts: Int,
)

/** Erreurs de validation d'une recette. */
enum class ErreurRecette {
    NOM_VIDE,
    SANS_INGREDIENT,
    QUANTITE_INVALIDE,
    POIDS_CUIT_INVALIDE,
    NOMBRE_PARTS_INVALIDE,
}

/** Résultat explicite de la validation d'une recette. */
sealed interface ResultatRecette {
    data class Valide(val recette: Recette) : ResultatRecette
    data class Invalide(val erreur: ErreurRecette) : ResultatRecette
}

/**
 * Valide une recette : un nom non vide, au moins un ingrédient avec une quantité finie et
 * strictement positive, un poids cuit fini et strictement positif et un nombre de parts positif.
 * Le nom valide est débarrassé de ses espaces de bord.
 */
fun validerRecette(recette: Recette): ResultatRecette {
    if (recette.nom.isBlank()) return ResultatRecette.Invalide(ErreurRecette.NOM_VIDE)
    if (recette.ingredients.isEmpty()) return ResultatRecette.Invalide(ErreurRecette.SANS_INGREDIENT)
    if (recette.ingredients.any { !it.quantiteG.isFinite() || it.quantiteG <= 0.0 }) {
        return ResultatRecette.Invalide(ErreurRecette.QUANTITE_INVALIDE)
    }
    if (!recette.poidsCuitG.isFinite() || recette.poidsCuitG <= 0.0) {
        return ResultatRecette.Invalide(ErreurRecette.POIDS_CUIT_INVALIDE)
    }
    if (recette.nombreParts <= 0) return ResultatRecette.Invalide(ErreurRecette.NOMBRE_PARTS_INVALIDE)
    return ResultatRecette.Valide(recette.copy(nom = recette.nom.trim()))
}

/** Poids d'une part : poids cuit / nombre de parts. */
fun poidsPart(recette: Recette): Double {
    require(recette.nombreParts > 0) { "Le nombre de parts doit être strictement positif" }
    return recette.poidsCuitG / recette.nombreParts
}

/**
 * Valeurs pour 100 g du plat cuit : somme des apports des ingrédients / poids cuit x 100.
 * Une valeur inconnue (ou un aliment introuvable) n'est jamais comptée comme 0 : elle est
 * exclue de la somme, et la valeur reste inconnue si aucun ingrédient ne donne de valeur.
 */
fun valeursPour100g(recette: Recette, trouverAliment: (String) -> Aliment?): Apport {
    val apports = recette.ingredients.map { ingredient ->
        val aliment = trouverAliment(ingredient.alimentId)
        val facteur = ingredient.quantiteG / 100.0
        Apport(
            kcal = aliment?.kcal?.let { it * facteur },
            proteines = aliment?.proteines?.let { it * facteur },
            glucides = aliment?.glucides?.let { it * facteur },
            lipides = aliment?.lipides?.let { it * facteur },
        )
    }
    return Apport(
        kcal = pour100g(apports.map { it.kcal }, recette.poidsCuitG),
        proteines = pour100g(apports.map { it.proteines }, recette.poidsCuitG),
        glucides = pour100g(apports.map { it.glucides }, recette.poidsCuitG),
        lipides = pour100g(apports.map { it.lipides }, recette.poidsCuitG),
    )
}

/** Unité d'une portion de recette : en grammes ou en parts. */
enum class UnitePortion {
    G,
    PARTS,
}

/**
 * Crée une entrée pour une portion de recette dans le créneau du jour, en grammes ou en parts.
 * Les valeurs pour 100 g du plat cuit sont figées au moment de l'ajout.
 */
fun creerEntreeRecette(
    jour: LocalDate,
    creneau: Creneau,
    recette: Recette,
    quantite: Double,
    unite: UnitePortion,
    trouverAliment: (String) -> Aliment?,
): Entree {
    require(quantite.isFinite() && quantite > 0.0) { "La quantité doit être strictement positive" }
    val grammes = if (unite == UnitePortion.PARTS) quantite * poidsPart(recette) else quantite
    val valeurs = valeursPour100g(recette, trouverAliment)
    return Entree(
        jour = jour,
        creneau = creneau,
        alimentId = "recette:${recette.id}",
        alimentNom = recette.nom,
        quantiteG = grammes,
        kcalPour100g = valeurs.kcal,
        proteinesPour100g = valeurs.proteines,
        glucidesPour100g = valeurs.glucides,
        lipidesPour100g = valeurs.lipides,
    )
}

/** Applique une quantité en grammes à des valeurs pour 100 g : valeur x grammes / 100. */
fun valeursPourQuantite(valeursPour100g: Apport, grammes: Double): Apport = Apport(
    kcal = valeursPour100g.kcal?.let { it * grammes / 100.0 },
    proteines = valeursPour100g.proteines?.let { it * grammes / 100.0 },
    glucides = valeursPour100g.glucides?.let { it * grammes / 100.0 },
    lipides = valeursPour100g.lipides?.let { it * grammes / 100.0 },
)

private fun pour100g(valeurs: List<Double?>, poidsCuitG: Double): Double? {
    val connues = valeurs.filterNotNull()
    if (connues.isEmpty()) return null
    return connues.sum() / poidsCuitG * 100.0
}
