package fr.rjayez.supersmashcalorie.domain

/** Source d'un aliment de la base locale. */
enum class Source {
    CIQUAL,
    OPEN_FOOD_FACTS,
}

/**
 * Un aliment ou un produit de la base locale, avec ses valeurs pour 100 g.
 * Une valeur inconnue vaut null et n'est jamais remplacée par 0.
 */
data class Aliment(
    val id: String,
    val source: Source,
    val nom: String,
    val nomNormalise: String,
    val marque: String?,
    val codeBarres: String?,
    val categorie: String?,
    val kcal: Double?,
    val proteines: Double?,
    val glucides: Double?,
    val lipides: Double?,
    val liquide: Boolean = false,
)
