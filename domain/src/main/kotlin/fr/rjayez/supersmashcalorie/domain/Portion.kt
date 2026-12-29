package fr.rjayez.supersmashcalorie.domain

/** Portion par défaut proposée pour une catégorie d'aliment, avec son nom et ses grammes. */
data class PortionParDefaut(
    val nom: String,
    val grammes: Double,
)

/**
 * Table des portions par défaut, indexée par catégorie d'aliment normalisée.
 * Chaque portion reste en grammes ; elle est modifiable avant validation sans changer la table.
 */
val tablePortionsParDefaut: Map<String, PortionParDefaut> = listOf(
    "légumes" to PortionParDefaut("1 portion de légumes", 200.0),
    "fruits" to PortionParDefaut("1 fruit", 120.0),
    "pâtes, riz et céréales" to PortionParDefaut("1 bol", 250.0),
    "pommes de terre et autres tubercules" to PortionParDefaut("1 portion", 200.0),
    "légumineuses" to PortionParDefaut("1 portion", 150.0),
    "pains et assimilés" to PortionParDefaut("1 tranche", 50.0),
    "charcuteries" to PortionParDefaut("1 portion", 50.0),
    "viandes crues" to PortionParDefaut("1 portion", 125.0),
    "viandes cuites" to PortionParDefaut("1 portion", 125.0),
    "poissons crus" to PortionParDefaut("1 portion", 125.0),
    "poissons cuits" to PortionParDefaut("1 portion", 125.0),
    "produits à base de poissons et produits de la mer" to PortionParDefaut("1 portion", 125.0),
    "oeufs" to PortionParDefaut("1 œuf", 50.0),
    "produits laitiers frais et alternatives végétales" to PortionParDefaut("1 pot", 125.0),
    "fromages et alternatives végétales" to PortionParDefaut("1 portion", 30.0),
    "laits" to PortionParDefaut("1 verre", 200.0),
    "boissons sans alcool" to PortionParDefaut("1 verre", 200.0),
    "eaux" to PortionParDefaut("1 verre", 200.0),
    "boisson alcoolisées" to PortionParDefaut("1 verre", 150.0),
    "bières" to PortionParDefaut("1 bière", 330.0),
    "vins" to PortionParDefaut("1 verre de vin", 150.0),
    "huiles et graisses végétales" to PortionParDefaut("1 cuillère à soupe", 10.0),
    "beurres" to PortionParDefaut("1 noisette", 10.0),
    "margarines" to PortionParDefaut("1 noisette", 10.0),
    "sauces" to PortionParDefaut("1 cuillère à soupe", 15.0),
    "soupes" to PortionParDefaut("1 bol", 250.0),
    "plats composés" to PortionParDefaut("1 portion", 300.0),
    "sandwichs" to PortionParDefaut("1 sandwich", 180.0),
    "pizzas, tartes et crêpes salées" to PortionParDefaut("1 part", 150.0),
    "gâteaux et pâtisseries" to PortionParDefaut("1 part", 100.0),
    "viennoiseries" to PortionParDefaut("1 pièce", 60.0),
    "céréales de petit-déjeuner" to PortionParDefaut("1 bol", 40.0),
    "chocolats et produits à base de chocolat" to PortionParDefaut("1 carré", 10.0),
    "confitures et assimilés" to PortionParDefaut("1 cuillère à soupe", 20.0),
    "fruits à coque et graines oléagineuses" to PortionParDefaut("1 poignée", 30.0),
    "snacks" to PortionParDefaut("1 portion", 30.0),
    "boissons" to PortionParDefaut("1 verre", 200.0),
).associate { (categorie, portion) -> normaliser(categorie) to portion }

/**
 * Retourne la portion par défaut d'un aliment selon sa catégorie, ou null s'il n'en a pas.
 * La catégorie est d'abord comparée en entier, puis segment par segment pour les catégories
 * hiérarchiques d'Open Food Facts.
 */
fun portionParDefaut(aliment: Aliment): PortionParDefaut? {
    val categorie = aliment.categorie ?: return null
    val normalisee = normaliser(categorie)
    return tablePortionsParDefaut[normalisee]
        ?: normalisee.split(',').firstNotNullOfOrNull { segment ->
            tablePortionsParDefaut[segment.trim()]
        }
}
