package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class RecetteTest {
    private val farine = Aliment(
        id = "ciqual:4001",
        source = Source.CIQUAL,
        nom = "Farine de blé",
        nomNormalise = "farine de ble",
        marque = null,
        codeBarres = null,
        categorie = "céréales",
        kcal = 350.0,
        proteines = 10.0,
        glucides = 70.0,
        lipides = 2.0,
    )
    private val oeuf = Aliment(
        id = "ciqual:22000",
        source = Source.CIQUAL,
        nom = "Œuf",
        nomNormalise = "oeuf",
        marque = null,
        codeBarres = null,
        categorie = "œufs",
        kcal = 140.0,
        proteines = 12.0,
        glucides = 1.0,
        lipides = 10.0,
    )
    private val aliments = mapOf(farine.id to farine, oeuf.id to oeuf)

    @Test
    fun `un plat cuit de 800 g en 4 parts donne une part de 200 g et ses valeurs`() {
        val recette = Recette(
            nom = "Gâteau",
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 400.0),
                Ingredient(oeuf.id, oeuf.nom, 400.0),
            ),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )

        val pour100g = valeursPour100g(recette) { aliments[it] }
        val part = valeursPourQuantite(pour100g, poidsPart(recette))

        assertEquals(200.0, poidsPart(recette), 1e-9)
        assertEquals(245.0, pour100g.kcal!!, 1e-9)
        assertEquals(11.0, pour100g.proteines!!, 1e-9)
        assertEquals(35.5, pour100g.glucides!!, 1e-9)
        assertEquals(6.0, pour100g.lipides!!, 1e-9)
        assertEquals(490.0, part.kcal!!, 1e-9)
        assertEquals(22.0, part.proteines!!, 1e-9)
        assertEquals(pour100g.kcal!! * 2.0, part.kcal!!, 1e-9)
    }

    @Test
    fun `les valeurs pour 100 g sont la somme des ingrédients divisée par le poids cuit fois 100`() {
        val recette = Recette(
            nom = "Crêpes",
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 250.0),
                Ingredient(oeuf.id, oeuf.nom, 150.0),
            ),
            poidsCuitG = 500.0,
            nombreParts = 2,
        )

        val valeurs = valeursPour100g(recette) { aliments[it] }

        // farine 250 g : 875 kcal ; œuf 150 g : 210 kcal ; total 1085 / 500 * 100 = 217
        assertEquals(217.0, valeurs.kcal!!, 1e-9)
        assertEquals(8.6, valeurs.proteines!!, 1e-9)
        assertEquals(35.3, valeurs.glucides!!, 1e-9)
        assertEquals(4.0, valeurs.lipides!!, 1e-9)
    }

    @Test
    fun `une valeur inconnue ou un aliment introuvable ne compte pas comme zéro`() {
        val sansKcal = oeuf.copy(kcal = null)
        val recette = Recette(
            nom = "Préparation",
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 200.0),
                Ingredient(sansKcal.id, sansKcal.nom, 100.0),
                Ingredient("absent", "Absent", 100.0),
            ),
            poidsCuitG = 400.0,
            nombreParts = 1,
        )

        val valeurs = valeursPour100g(recette) { id ->
            when (id) {
                farine.id -> farine
                sansKcal.id -> sansKcal
                else -> null
            }
        }

        assertEquals(175.0, valeurs.kcal!!, 1e-9)
        assertEquals(8.0, valeurs.proteines!!, 1e-9)
        assertEquals(3.5, valeurs.lipides!!, 1e-9)
        assertNull(sansKcal.kcal)
    }

    @Test
    fun `une valeur reste inconnue si aucun ingrédient ne la donne`() {
        val sansLipides = farine.copy(lipides = null)
        val recette = Recette(
            nom = "Pâte",
            ingredients = listOf(Ingredient(sansLipides.id, sansLipides.nom, 200.0)),
            poidsCuitG = 200.0,
            nombreParts = 2,
        )

        val valeurs = valeursPour100g(recette) { sansLipides }

        assertNull(valeurs.lipides)
        assertNull(valeursPourQuantite(valeurs, poidsPart(recette)).lipides)
        assertEquals(350.0, valeurs.kcal!!, 1e-9)
    }

    @Test
    fun `appliquer des valeurs pour 100 g à une quantité suit la règle du prorata`() {
        val pour100g = Apport(kcal = 200.0, proteines = 10.0, glucides = null, lipides = 5.0)

        val apport = valeursPourQuantite(pour100g, 150.0)

        assertEquals(300.0, apport.kcal!!, 1e-9)
        assertEquals(15.0, apport.proteines!!, 1e-9)
        assertNull(apport.glucides)
        assertEquals(7.5, apport.lipides!!, 1e-9)
    }

    @Test
    fun `une recette valide est acceptée et son nom est nettoyé`() {
        val recette = Recette(
            id = 5,
            nom = "  Gâteau  ",
            ingredients = listOf(Ingredient(farine.id, farine.nom, 400.0)),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )

        assertEquals(
            ResultatRecette.Valide(recette.copy(nom = "Gâteau")),
            validerRecette(recette),
        )
    }

    @Test
    fun `un nom vide donne l'erreur NOM_VIDE`() {
        val recette = Recette(
            nom = "   ",
            ingredients = listOf(Ingredient(farine.id, farine.nom, 400.0)),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )
        assertEquals(ResultatRecette.Invalide(ErreurRecette.NOM_VIDE), validerRecette(recette))
    }

    @Test
    fun `une recette sans ingrédient donne l'erreur SANS_INGREDIENT`() {
        val recette = Recette(
            nom = "Gâteau",
            ingredients = emptyList(),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )
        assertEquals(ResultatRecette.Invalide(ErreurRecette.SANS_INGREDIENT), validerRecette(recette))
    }

    @Test
    fun `un ingrédient avec une quantité nulle, négative ou non finie donne QUANTITE_INVALIDE`() {
        listOf(0.0, -10.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { quantite ->
            val recette = Recette(
                nom = "Gâteau",
                ingredients = listOf(Ingredient(farine.id, farine.nom, quantite)),
                poidsCuitG = 800.0,
                nombreParts = 4,
            )
            assertEquals(
                "Quantité $quantite",
                ResultatRecette.Invalide(ErreurRecette.QUANTITE_INVALIDE),
                validerRecette(recette),
            )
        }
    }

    @Test
    fun `un poids cuit nul, négatif ou non fini donne POIDS_CUIT_INVALIDE`() {
        listOf(0.0, -10.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { poids ->
            val recette = Recette(
                nom = "Gâteau",
                ingredients = listOf(Ingredient(farine.id, farine.nom, 400.0)),
                poidsCuitG = poids,
                nombreParts = 4,
            )
            assertEquals(
                "Poids $poids",
                ResultatRecette.Invalide(ErreurRecette.POIDS_CUIT_INVALIDE),
                validerRecette(recette),
            )
        }
    }

    @Test
    fun `un nombre de parts nul ou négatif donne NOMBRE_PARTS_INVALIDE`() {
        listOf(0, -2).forEach { parts ->
            val recette = Recette(
                nom = "Gâteau",
                ingredients = listOf(Ingredient(farine.id, farine.nom, 400.0)),
                poidsCuitG = 800.0,
                nombreParts = parts,
            )
            assertEquals(
                "Parts $parts",
                ResultatRecette.Invalide(ErreurRecette.NOMBRE_PARTS_INVALIDE),
                validerRecette(recette),
            )
        }
    }

    @Test
    fun `un nom vide est signalé avant l'absence d'ingrédient`() {
        val recette = Recette(nom = "", ingredients = emptyList(), poidsCuitG = 800.0, nombreParts = 4)
        assertEquals(ResultatRecette.Invalide(ErreurRecette.NOM_VIDE), validerRecette(recette))
    }

    @Test
    fun `ajouter 150 g d'une recette donne les valeurs attendues dans le créneau du jour`() {
        val recette = Recette(
            id = 12,
            nom = "Gâteau",
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 400.0),
                Ingredient(oeuf.id, oeuf.nom, 400.0),
            ),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )

        val entree = creerEntreeRecette(
            jour = LocalDate.of(2026, 12, 30),
            creneau = Creneau.DEJEUNER,
            recette = recette,
            quantite = 150.0,
            unite = UnitePortion.G,
            trouverAliment = { aliments[it] },
        )

        assertEquals(LocalDate.of(2026, 12, 30), entree.jour)
        assertEquals(Creneau.DEJEUNER, entree.creneau)
        assertEquals("recette:12", entree.alimentId)
        assertEquals("Gâteau", entree.alimentNom)
        assertEquals(150.0, entree.quantiteG, 1e-9)
        assertEquals(Unite.G, entree.unite)
        assertEquals(245.0, entree.kcalPour100g!!, 1e-9)
        val apport = apport(entree)
        assertEquals(367.5, apport.kcal!!, 1e-9)
        assertEquals(16.5, apport.proteines!!, 1e-9)
        assertEquals(53.25, apport.glucides!!, 1e-9)
        assertEquals(9.0, apport.lipides!!, 1e-9)
    }

    @Test
    fun `ajouter 1 part donne les mêmes valeurs que 200 g pour une recette de 800 g en 4 parts`() {
        val recette = Recette(
            nom = "Gâteau",
            ingredients = listOf(
                Ingredient(farine.id, farine.nom, 400.0),
                Ingredient(oeuf.id, oeuf.nom, 400.0),
            ),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )
        val jour = LocalDate.of(2026, 12, 30)

        val part = creerEntreeRecette(jour, Creneau.DINER, recette, 1.0, UnitePortion.PARTS) { aliments[it] }
        val grammes = creerEntreeRecette(jour, Creneau.DINER, recette, 200.0, UnitePortion.G) { aliments[it] }

        assertEquals(200.0, part.quantiteG, 1e-9)
        assertEquals(grammes.quantiteG, part.quantiteG, 1e-9)
        assertEquals(apport(grammes), apport(part))
        assertEquals(490.0, apport(part).kcal!!, 1e-9)
    }

    @Test
    fun `l'entrée d'une recette fige ses valeurs et garde une valeur inconnue nulle`() {
        val sansLipides = farine.copy(lipides = null)
        val recette = Recette(
            id = 5,
            nom = "Pâte",
            ingredients = listOf(Ingredient(sansLipides.id, sansLipides.nom, 200.0)),
            poidsCuitG = 200.0,
            nombreParts = 2,
        )

        val entree = creerEntreeRecette(
            LocalDate.of(2026, 12, 30),
            Creneau.COLLATION,
            recette,
            100.0,
            UnitePortion.G,
        ) { sansLipides }

        assertEquals(350.0, entree.kcalPour100g!!, 1e-9)
        assertNull(entree.lipidesPour100g)
        val apport = apport(entree)
        assertEquals(350.0, apport.kcal!!, 1e-9)
        assertNull(apport.lipides)
        // Les valeurs restent celles de l'ajout même si les ingrédients changent ensuite.
        val modifiee = recette.copy(ingredients = listOf(Ingredient(sansLipides.id, sansLipides.nom, 50.0)))
        val nouvelle = creerEntreeRecette(
            LocalDate.of(2026, 12, 30),
            Creneau.DINER,
            modifiee,
            100.0,
            UnitePortion.G,
        ) { sansLipides }
        assertEquals(87.5, nouvelle.kcalPour100g!!, 1e-9)
        assertEquals(350.0, entree.kcalPour100g!!, 1e-9)
        assertEquals(350.0, apport(entree).kcal!!, 1e-9)
    }

    @Test
    fun `une quantité de portion de recette nulle, négative ou non finie est refusée`() {
        val recette = Recette(
            nom = "Gâteau",
            ingredients = listOf(Ingredient(farine.id, farine.nom, 400.0)),
            poidsCuitG = 800.0,
            nombreParts = 4,
        )
        listOf(0.0, -10.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { quantite ->
            assertThrows(IllegalArgumentException::class.java) {
                creerEntreeRecette(
                    LocalDate.of(2026, 12, 30),
                    Creneau.DEJEUNER,
                    recette,
                    quantite,
                    UnitePortion.G,
                ) { aliments[it] }
            }
        }
    }

    @Test
    fun `calculer le poids d'une part avec zéro part est refusé`() {
        val recette = Recette(
            nom = "Gâteau",
            ingredients = listOf(Ingredient(farine.id, farine.nom, 400.0)),
            poidsCuitG = 800.0,
            nombreParts = 0,
        )
        assertThrows(IllegalArgumentException::class.java) { poidsPart(recette) }
    }
}
