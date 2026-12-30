package fr.rjayez.supersmashcalorie.domain

/** Résultat de la validation d'un code-barres saisi à la main. */
sealed interface ResultatCodeBarres {
    data class Valide(val code: String) : ResultatCodeBarres
    data object Invalide : ResultatCodeBarres
}

/**
 * Valide un code-barres EAN-13 ou EAN-8 : longueur, chiffres et clé de contrôle.
 * Les espaces autour du code sont ignorés.
 */
fun validerCodeBarres(saisie: String): ResultatCodeBarres {
    val code = saisie.trim()
    if (code.length != 8 && code.length != 13) return ResultatCodeBarres.Invalide
    if (code.any { it !in '0'..'9' }) return ResultatCodeBarres.Invalide
    val somme = code.dropLast(1).reversed().mapIndexed { index, caractere ->
        val chiffre = caractere - '0'
        if (index % 2 == 0) chiffre * 3 else chiffre
    }.sum()
    val cle = (10 - somme % 10) % 10
    if (cle != code.last() - '0') return ResultatCodeBarres.Invalide
    return ResultatCodeBarres.Valide(code)
}
