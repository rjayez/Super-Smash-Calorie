package fr.rjayez.supersmashcalorie.app.ui

import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurPesee
import fr.rjayez.supersmashcalorie.domain.ErreurPortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ErreurRecette
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.UnitePortion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LabelsTest {
    @Test
    fun `chaque créneau a un libellé distinct`() {
        assertEquals(Creneau.entries.size, Creneau.entries.map { it.labelRes() }.distinct().size)
    }

    @Test
    fun `chaque créneau a un retour d'ajout distinct`() {
        assertEquals(Creneau.entries.size, Creneau.entries.map { it.addFeedbackRes() }.distinct().size)
        Creneau.entries.forEach { creneau ->
            assertEquals(
                creneau.addFeedbackRes(),
                AddFeedback(creneau, 1).messageRes(),
            )
        }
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

    @Test
    fun `l'erreur de quantité vide en parts a un message distinct`() {
        assertEquals(ErreurQuantite.VIDE.messageRes(Unite.G), ErreurQuantite.VIDE.messageRes(UnitePortion.G))
        assertNotEquals(
            ErreurQuantite.VIDE.messageRes(UnitePortion.G),
            ErreurQuantite.VIDE.messageRes(UnitePortion.PARTS),
        )
        assertEquals(
            ErreurQuantite.NON_NUMERIQUE.messageRes(Unite.G),
            ErreurQuantite.NON_NUMERIQUE.messageRes(UnitePortion.PARTS),
        )
    }

    @Test
    fun `chaque erreur de combinaison a un message distinct`() {
        assertEquals(ErreurCombinaison.entries.size, ErreurCombinaison.entries.map { it.messageRes() }.distinct().size)
    }

    @Test
    fun `chaque erreur d'ajout de combinaison a un message distinct`() {
        assertEquals(
            ErreurAjoutCombinaison.entries.size,
            ErreurAjoutCombinaison.entries.map { it.messageRes() }.distinct().size,
        )
    }

    @Test
    fun `chaque erreur de recette a un message distinct`() {
        assertEquals(ErreurRecette.entries.size, ErreurRecette.entries.map { it.messageRes() }.distinct().size)
    }

    @Test
    fun `chaque erreur de profil a un message distinct`() {
        assertEquals(ErreurProfil.entries.size, ErreurProfil.entries.map { it.messageRes() }.distinct().size)
    }

    @Test
    fun `chaque erreur de Pesée a un message distinct`() {
        assertEquals(ErreurPesee.entries.size, ErreurPesee.entries.map { it.messageRes() }.distinct().size)
    }

    @Test
    fun `chaque sexe a un libellé distinct`() {
        assertEquals(Sexe.entries.size, Sexe.entries.map { it.labelRes() }.distinct().size)
    }

    @Test
    fun `chaque niveau d'activité a un libellé distinct`() {
        assertEquals(NiveauActivite.entries.size, NiveauActivite.entries.map { it.labelRes() }.distinct().size)
    }

    @Test
    fun `chaque erreur de portion personnelle a un message distinct`() {
        assertEquals(
            ErreurPortionPersonnelle.entries.size,
            ErreurPortionPersonnelle.entries.map { it.messageRes() }.distinct().size,
        )
    }

    @Test
    fun `chaque retour d'action a un message distinct`() {
        assertEquals(ActionFeedback.entries.size, ActionFeedback.entries.map { it.messageRes() }.distinct().size)
    }
}
