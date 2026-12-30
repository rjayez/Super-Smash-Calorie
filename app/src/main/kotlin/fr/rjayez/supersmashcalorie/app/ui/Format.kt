package fr.rjayez.supersmashcalorie.app.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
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

/** Formate la date du Jour en français, par exemple « lundi 29 décembre ». */
internal fun formatDateJour(jour: LocalDate): String =
    jour.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH))

/** Formate une tendance en kg par semaine avec son signe et deux décimales, virgule française. */
internal fun formatTendance(tendance: Double): String {
    val arrondi = Math.round(tendance * 100.0) / 100.0
    val valeur = if (arrondi == 0.0) 0.0 else arrondi
    val signe = if (valeur > 0.0) "+" else ""
    return signe + String.format(Locale.FRENCH, "%.2f", valeur)
}

/** Pourcentage consommé arrondi à l'unité, ou « ? » si la valeur consommée est inconnue. */
internal fun formatPourcentage(consomme: Double?, objectif: Int): String {
    if (consomme == null || objectif <= 0) return "?"
    return Math.round(consomme / objectif * 100.0).toString()
}
