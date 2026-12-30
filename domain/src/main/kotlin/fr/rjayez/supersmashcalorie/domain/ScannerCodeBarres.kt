package fr.rjayez.supersmashcalorie.domain

/** Port de la lecture d'un code-barres par la caméra. */
fun interface ScannerCodeBarres {
    /** Lit un code-barres EAN-13 ou EAN-8. Renvoie null si la lecture est annulée ou impossible. */
    suspend fun scanner(): String?
}
