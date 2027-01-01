package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ResteCaloriqueTest {
    @Test
    fun `le reste est l'objectif moins le consommé`() {
        assertEquals(1500.0, resteCalorique(2000, 500.0)!!, 1e-9)
    }

    @Test
    fun `le reste vaut zéro quand le consommé atteint l'objectif`() {
        assertEquals(0.0, resteCalorique(2000, 2000.0)!!, 1e-9)
    }

    @Test
    fun `le reste est négatif quand le consommé dépasse l'objectif`() {
        assertEquals(-600.0, resteCalorique(1500, 2100.0)!!, 1e-9)
    }

    @Test
    fun `le reste est inconnu quand le consommé est inconnu`() {
        assertNull(resteCalorique(2000, null))
    }
}
