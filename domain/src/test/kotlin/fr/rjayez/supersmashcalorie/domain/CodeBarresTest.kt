package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CodeBarresTest {
    @Test
    fun `un EAN-13 valide est accepté`() {
        assertEquals(ResultatCodeBarres.Valide("3017620422003"), validerCodeBarres("3017620422003"))
    }

    @Test
    fun `un EAN-8 valide est accepté`() {
        assertEquals(ResultatCodeBarres.Valide("96385074"), validerCodeBarres("96385074"))
    }

    @Test
    fun `les espaces autour du code sont ignorés`() {
        assertEquals(ResultatCodeBarres.Valide("3017620422003"), validerCodeBarres(" 3017620422003 "))
    }

    @Test
    fun `un code de longueur autre que 8 ou 13 est refusé`() {
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres(""))
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("1234567"))
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("123456789"))
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("12345678901234"))
    }

    @Test
    fun `un code avec un caractère non numérique est refusé`() {
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("30176204220a3"))
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("96385O74"))
    }

    @Test
    fun `un code avec une clé de contrôle fausse est refusé`() {
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("3017620422004"))
        assertEquals(ResultatCodeBarres.Invalide, validerCodeBarres("96385075"))
    }
}
