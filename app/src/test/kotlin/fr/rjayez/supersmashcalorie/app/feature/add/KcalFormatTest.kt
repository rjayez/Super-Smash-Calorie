package fr.rjayez.supersmashcalorie.app.feature.add

import org.junit.Assert.assertEquals
import org.junit.Test

class KcalFormatTest {
    @Test
    fun `une kcal inconnue s'affiche avec un point d'interrogation`() {
        assertEquals("?", formatKcal(null))
    }

    @Test
    fun `une kcal entière s'affiche sans décimale`() {
        assertEquals("134", formatKcal(134.0))
    }

    @Test
    fun `une kcal décimale s'affiche avec la virgule française`() {
        assertEquals("42,9", formatKcal(42.9))
    }
}
