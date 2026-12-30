package fr.rjayez.supersmashcalorie.app.ui

import java.util.Locale

internal fun formatValeur(valeur: Double?): String {
    if (valeur == null) return "?"
    val arrondi = Math.round(valeur * 10.0) / 10.0
    return if (arrondi % 1.0 == 0.0) {
        arrondi.toLong().toString()
    } else {
        String.format(Locale.FRENCH, "%.1f", arrondi)
    }
}

/** Formate une quantité pour un champ de saisie : sans décimale inutile, avec une virgule. */
internal fun formatSaisie(valeur: Double): String =
    if (valeur % 1.0 == 0.0) valeur.toLong().toString() else valeur.toString().replace('.', ',')

internal fun formatKcal(kcal: Double?): String = formatValeur(kcal)

internal fun formatGrammes(grammes: Double?): String = formatValeur(grammes)
