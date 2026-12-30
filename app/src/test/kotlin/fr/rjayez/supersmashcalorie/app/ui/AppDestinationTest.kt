package fr.rjayez.supersmashcalorie.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDestinationTest {
    @Test
    fun `les quatre onglets sont déclarés avec des libellés et des icônes distincts`() {
        assertEquals(4, AppDestination.entries.size)
        assertEquals(4, AppDestination.entries.map { it.labelRes }.distinct().size)
        assertEquals(4, AppDestination.entries.map { it.iconRes }.distinct().size)
    }
}
