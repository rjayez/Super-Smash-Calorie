package fr.rjayez.supersmashcalorie.app.data.scan

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Contrat d'aperçu caméra d'un scanner, utilisé par l'interface sans connaître l'adaptateur. */
interface ApercuScannerCodeBarres {
    @Composable
    fun Apercu(modifier: Modifier = Modifier)
}
