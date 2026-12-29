package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate

/** Unité de saisie d'une quantité : grammes, ou centilitres pour un aliment liquide. */
enum class Unite {
    G,
    CL,
}

/** Approximation retenue pour convertir les centilitres en grammes (1 ml = 1 g). */
const val GRAMMES_PAR_CENTILITRE = 10.0

/**
 * Aliment enregistré dans un créneau d'une journée, avec les valeurs pour 100 g
 * figées au moment de l'ajout (instantané).
 */
data class Entree(
    val id: Long = 0,
    val jour: LocalDate,
    val creneau: Creneau,
    val alimentId: String,
    val alimentNom: String,
    val quantiteG: Double,
    val kcalPour100g: Double?,
    val proteinesPour100g: Double?,
    val glucidesPour100g: Double?,
    val lipidesPour100g: Double?,
    val unite: Unite = Unite.G,
)

/** Apports calculés pour une quantité d'aliment. Une valeur inconnue reste nulle. */
data class Apport(
    val kcal: Double?,
    val proteines: Double?,
    val glucides: Double?,
    val lipides: Double?,
)

/** Erreurs de validation d'une quantité. */
enum class ErreurQuantite {
    VIDE,
    NON_NUMERIQUE,
    NON_POSITIVE,
}

/** Résultat explicite de la validation d'une quantité, exprimée en grammes si elle est valide. */
sealed interface ResultatQuantite {
    data class Valide(val grammes: Double) : ResultatQuantite
    data class Invalide(val erreur: ErreurQuantite) : ResultatQuantite
}

/** Valide une quantité saisie au clavier (virgule ou point acceptés) et la convertit en grammes. */
fun validerQuantite(saisie: String, unite: Unite = Unite.G): ResultatQuantite {
    val texte = saisie.trim().replace(',', '.')
    if (texte.isEmpty()) return ResultatQuantite.Invalide(ErreurQuantite.VIDE)
    val valeur = texte.toDoubleOrNull()
    if (valeur == null || !valeur.isFinite()) {
        return ResultatQuantite.Invalide(ErreurQuantite.NON_NUMERIQUE)
    }
    if (valeur <= 0.0) return ResultatQuantite.Invalide(ErreurQuantite.NON_POSITIVE)
    val grammes = if (unite == Unite.CL) valeur * GRAMMES_PAR_CENTILITRE else valeur
    return ResultatQuantite.Valide(grammes)
}

/** Valide une quantité en grammes saisie au clavier. */
fun validerQuantiteG(saisie: String): ResultatQuantite = validerQuantite(saisie, Unite.G)

/** Crée une entrée qui fige les valeurs de l'aliment pour 100 g. */
fun creerEntree(
    jour: LocalDate,
    creneau: Creneau,
    aliment: Aliment,
    grammes: Double,
    unite: Unite = Unite.G,
): Entree {
    require(grammes > 0.0) { "La quantité en grammes doit être strictement positive" }
    require(unite == Unite.G || aliment.liquide) { "Un centilitre n'est possible que pour un aliment liquide" }
    return Entree(
        jour = jour,
        creneau = creneau,
        alimentId = aliment.id,
        alimentNom = aliment.nom,
        quantiteG = grammes,
        kcalPour100g = aliment.kcal,
        proteinesPour100g = aliment.proteines,
        glucidesPour100g = aliment.glucides,
        lipidesPour100g = aliment.lipides,
        unite = unite,
    )
}

/** Quantité d'une entrée exprimée dans son unité de saisie. */
fun quantiteDansUnite(entree: Entree): Double = when (entree.unite) {
    Unite.G -> entree.quantiteG
    Unite.CL -> entree.quantiteG / GRAMMES_PAR_CENTILITRE
}

/** Apports d'une entrée : valeur pour 100 g x grammes / 100. */
fun apport(entree: Entree): Apport = Apport(
    kcal = pourQuantite(entree.kcalPour100g, entree.quantiteG),
    proteines = pourQuantite(entree.proteinesPour100g, entree.quantiteG),
    glucides = pourQuantite(entree.glucidesPour100g, entree.quantiteG),
    lipides = pourQuantite(entree.lipidesPour100g, entree.quantiteG),
)

private fun pourQuantite(valeurPour100g: Double?, grammes: Double): Double? =
    valeurPour100g?.let { it * grammes / 100.0 }

/**
 * Somme des apports d'un ensemble d'entrées. Une valeur inconnue n'est jamais comptée comme 0 :
 * elle est exclue de la somme, et le total reste inconnu si aucune entrée ne donne de valeur.
 * Sans entrée, le total vaut 0.
 */
fun totalApport(entrees: List<Entree>): Apport {
    val apports = entrees.map { apport(it) }
    return Apport(
        kcal = somme(apports.map { it.kcal }),
        proteines = somme(apports.map { it.proteines }),
        glucides = somme(apports.map { it.glucides }),
        lipides = somme(apports.map { it.lipides }),
    )
}

private fun somme(valeurs: List<Double?>): Double? {
    if (valeurs.isEmpty()) return 0.0
    val connues = valeurs.filterNotNull()
    return if (connues.isEmpty()) null else connues.sum()
}
