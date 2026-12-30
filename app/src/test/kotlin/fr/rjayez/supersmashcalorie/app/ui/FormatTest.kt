package fr.rjayez.supersmashcalorie.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {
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

    @Test
    fun `des grammes inconnus s'affichent avec un point d'interrogation`() {
        assertEquals("?", formatGrammes(null))
    }

    @Test
    fun `des grammes s'arrondissent à une décimale`() {
        assertEquals("1,7", formatGrammes(1.65))
        assertEquals("150", formatGrammes(150.0))
    }

    @Test
    fun `une quantité de saisie entière s'affiche sans décimale`() {
        assertEquals("200", formatSaisie(200.0))
    }

    @Test
    fun `une quantité de saisie décimale s'affiche avec une virgule`() {
        assertEquals("0,75", formatSaisie(0.75))
        assertEquals("12,5", formatSaisie(12.5))
    }
}
