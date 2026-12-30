package fr.rjayez.supersmashcalorie.app.data.scan

import androidx.compose.runtime.Composable

/** Contrat d'aperçu caméra d'un scanner, utilisé par l'interface sans connaître l'adaptateur. */
interface ApercuScannerCodeBarres {
    @Composable
    fun Apercu()
}
