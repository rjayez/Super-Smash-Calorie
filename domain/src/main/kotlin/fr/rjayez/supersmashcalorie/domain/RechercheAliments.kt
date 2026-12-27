package fr.rjayez.supersmashcalorie.domain

import java.text.Normalizer

/** Minuscules, sans accents, sans ligatures, espaces réduits. */
fun normaliser(texte: String): String {
    val sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD)
        .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
    val minuscules = sansAccents.lowercase()
        .replace("œ", "oe")
        .replace("æ", "ae")
    return reduireEspaces(minuscules)
}

/**
 * Réduit les espaces Unicode à un seul espace et retire les espaces de bord,
 * sans utiliser de regex (le drapeau `(?U)` n'est pas accepté par Android).
 */
private fun reduireEspaces(texte: String): String {
    val mots = mutableListOf<String>()
    val mot = StringBuilder()
    for (caractere in texte) {
        if (estEspace(caractere)) {
            if (mot.isNotEmpty()) {
                mots += mot.toString()
                mot.clear()
            }
        } else {
            mot.append(caractere)
        }
    }
    if (mot.isNotEmpty()) mots += mot.toString()
    return mots.joinToString(" ")
}

private fun estEspace(caractere: Char): Boolean =
    Character.isWhitespace(caractere) || Character.isSpaceChar(caractere)

/**
 * Retourne les aliments dont le nom contient tous les mots de la requête,
 * triés avec les Ciqual avant les Open Food Facts, puis par pertinence.
 */
fun rechercherAliments(aliments: List<Aliment>, requete: String): List<Aliment> {
    val requeteNormalisee = normaliser(requete)
    if (requeteNormalisee.isEmpty()) return emptyList()
    val mots = requeteNormalisee.split(' ')
    return aliments
        .filter { aliment -> mots.all { mot -> aliment.nomNormalise.contains(mot) } }
        .sortedWith(
            compareBy<Aliment> { aliment -> if (aliment.source == Source.CIQUAL) 0 else 1 }
                .thenBy { aliment -> pertinence(aliment.nomNormalise, mots) }
                .thenBy { aliment -> aliment.nomNormalise.length }
                .thenBy { aliment -> aliment.nomNormalise }
                .thenBy { aliment -> aliment.id }
        )
}

private fun pertinence(nomNormalise: String, motsRequete: List<String>): Int {
    val motsNom = nomNormalise.split(' ')
    return when {
        motsNom.size == motsRequete.size && motsNom.containsAll(motsRequete) -> 0
        motsNom.take(motsRequete.size).containsAll(motsRequete) -> 1
        else -> 2
    }
}
