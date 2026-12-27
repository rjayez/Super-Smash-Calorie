package fr.rjayez.supersmashcalorie.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDestinationTest {
    @Test
    fun `les cinq écrans sont déclarés avec des libellés distincts`() {
        assertEquals(5, AppDestination.entries.size)
        assertEquals(5, AppDestination.entries.map { it.labelRes }.distinct().size)
        assertEquals(5, AppDestination.entries.map { it.iconRes }.distinct().size)
    }
}
