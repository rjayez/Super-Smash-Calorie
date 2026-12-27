package fr.rjayez.supersmashcalorie.app.feature.add

import java.util.Locale

internal fun formatKcal(kcal: Double?): String {
    if (kcal == null) return "?"
    val arrondi = Math.round(kcal * 10.0) / 10.0
    return if (arrondi % 1.0 == 0.0) {
        arrondi.toLong().toString()
    } else {
        String.format(Locale.FRENCH, "%.1f", arrondi)
    }
}
