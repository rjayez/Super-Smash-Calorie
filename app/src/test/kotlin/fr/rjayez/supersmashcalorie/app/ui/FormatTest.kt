package fr.rjayez.supersmashcalorie.app.ui

import java.time.LocalDate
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

    @Test
    fun `une tendance négative s'affiche avec deux décimales et la virgule française`() {
        assertEquals("-0,25", formatTendance(-0.25))
    }

    @Test
    fun `une tendance positive s'affiche avec un signe plus`() {
        assertEquals("+0,50", formatTendance(0.5))
        assertEquals("+0,33", formatTendance(0.333))
    }

    @Test
    fun `une tendance nulle s'affiche sans signe`() {
        assertEquals("0,00", formatTendance(0.0))
        assertEquals("0,00", formatTendance(-0.0))
    }

    @Test
    fun `un pourcentage consommé s'arrondit à l'unité`() {
        assertEquals("21", formatPourcentage(20.0, 96))
        assertEquals("100", formatPourcentage(235.0, 235))
        assertEquals("250", formatPourcentage(250.0, 100))
    }

    @Test
    fun `un pourcentage inconnu ou un objectif nul s'affiche avec un point d'interrogation`() {
        assertEquals("?", formatPourcentage(null, 96))
        assertEquals("?", formatPourcentage(20.0, 0))
    }

    @Test
    fun `la date du jour s'affiche en français avec le jour et le mois`() {
        assertEquals("mardi 29 décembre", formatDateJour(LocalDate.of(2026, 12, 29)))
    }
}
