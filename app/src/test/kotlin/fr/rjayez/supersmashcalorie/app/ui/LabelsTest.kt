package fr.rjayez.supersmashcalorie.app.ui

import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.Unite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LabelsTest {
    @Test
    fun `chaque créneau a un libellé distinct`() {
        assertEquals(Creneau.entries.size, Creneau.entries.map { it.labelRes() }.distinct().size)
    }

    @Test
    fun `chaque erreur de quantité a un message distinct`() {
        assertEquals(ErreurQuantite.entries.size, ErreurQuantite.entries.map { it.messageRes() }.distinct().size)
    }

    @Test
    fun `l'erreur de quantité vide en centilitres a un message distinct`() {
        assertNotEquals(
            ErreurQuantite.VIDE.messageRes(Unite.G),
            ErreurQuantite.VIDE.messageRes(Unite.CL),
        )
        assertEquals(ErreurQuantite.VIDE.messageRes(Unite.G), ErreurQuantite.VIDE.messageRes())
    }
}
