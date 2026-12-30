package fr.rjayez.supersmashcalorie.domain

/** Portion par défaut proposée pour une catégorie d'aliment, avec son nom et ses grammes. */
data class PortionParDefaut(
    val nom: String,
    val grammes: Double,
)

/** Portion enregistrée par l'utilisateur pour un aliment, avec son nom et ses grammes. */
data class PortionPersonnelle(
    val alimentId: String,
    val nom: String,
    val grammes: Double,
)

/** Erreurs de validation d'une portion personnelle. */
enum class ErreurPortionPersonnelle {
    NOM_VIDE,
    QUANTITE_INVALIDE,
}

/** Résultat explicite de la validation d'une portion personnelle. */
sealed interface ResultatPortionPersonnelle {
    data class Valide(val portion: PortionPersonnelle) : ResultatPortionPersonnelle
    data class Invalide(val erreur: ErreurPortionPersonnelle) : ResultatPortionPersonnelle
}

/**
 * Valide une portion personnelle : un nom non vide et des grammes finis et strictement
 * positifs. Le nom valide est débarrassé de ses espaces de bord.
 */
fun validerPortionPersonnelle(
    alimentId: String,
    nom: String,
    grammes: Double,
): ResultatPortionPersonnelle {
    if (nom.isBlank()) return ResultatPortionPersonnelle.Invalide(ErreurPortionPersonnelle.NOM_VIDE)
    if (!grammes.isFinite() || grammes <= 0.0) {
        return ResultatPortionPersonnelle.Invalide(ErreurPortionPersonnelle.QUANTITE_INVALIDE)
    }
    return ResultatPortionPersonnelle.Valide(
        PortionPersonnelle(alimentId = alimentId, nom = nom.trim(), grammes = grammes),
    )
}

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
 * La catégorie est d'abord comparée en entier. Pour les catégories hiérarchiques d'Open Food
 * Facts, les segments sont parcourus du plus spécifique au plus général : clé exacte de la
 * table, puis mots-clés français et anglais.
 */
fun portionParDefaut(aliment: Aliment): PortionParDefaut? {
    val categorie = aliment.categorie ?: return null
    val normalisee = normaliser(categorie)
    tablePortionsParDefaut[normalisee]?.let { return it }
    return normalisee.split(',').asReversed().firstNotNullOfOrNull { segment ->
        portionDuSegment(segment)
    }
}

private fun portionDuSegment(segment: String): PortionParDefaut? {
    val propre = normaliserSegment(segment)
    if (propre.isEmpty() || segmentsIgnores.containsMatchIn(propre)) return null
    tablePortionsParDefaut[propre]?.let { return it }
    val regle = reglesSegments.firstOrNull { it.motif.containsMatchIn(propre) } ?: return null
    return tablePortionsParDefaut[regle.cle]
}

/** Retire le préfixe de langue (`en:`), les tirets et les apostrophes d'un segment. */
private fun normaliserSegment(segment: String): String {
    val sansLangue = normaliser(segment).replace(Regex("^[a-z]{2}:"), "")
    return normaliser(sansLangue.replace('-', ' ').replace('\'', ' '))
}

/** Clé de la table et motif reconnus dans un segment de catégorie Open Food Facts. */
internal data class RegleSegment(
    val cle: String,
    val motif: Regex,
)

/**
 * Segments trop larges pour proposer une portion : ils regroupent des aliments très différents.
 * Un segment de ce type est ignoré et le segment parent est examiné.
 */
private val segmentsIgnores = Regex(
    """ a base de | d'origine | et de |^matieres grasses$|^produits laitiers$|^produits a tartiner( |$)|""" +
        """^cereales et pommes de terre$|^boissons? et preparations de boissons?$|""" +
        """^poissons et viandes et oeufs$|^fruits? et legumes?$"""
)

/**
 * Règles du mapping Open Food Facts, ordonnées du plus spécifique au plus général.
 * La première règle dont le motif correspond au segment donne sa portion.
 * Chaque clé doit exister dans [tablePortionsParDefaut].
 */
internal val reglesSegments = listOf(
    RegleSegment(
        "pizzas, tartes et crepes salees",
        Regex("""\b(pizzas?|tartes? salees?|crepes? salees?|quiches?|fougasse|pissaladiere|flammekueche)\b"""),
    ),
    RegleSegment(
        "sandwichs",
        Regex("""\b(sandwichs?|wraps?|burritos?)\b"""),
    ),
    RegleSegment(
        "soupes",
        Regex("""\b(soupes?|veloutes?|potages?|gaspacho|bouillons?)\b"""),
    ),
    RegleSegment(
        "plats composes",
        Regex(
            """\b(plats? composes?|plats? prepares?|plats? cuisines?|lasagnes?|gratins?|""" +
                """hachis parmentier|paella|risotto|tajine|curry|salades? composees?|prepared meals?)\b"""
        ),
    ),
    RegleSegment(
        "viennoiseries",
        Regex(
            """\b(viennoiseries?|croissants?|pains? au chocolat|chocolatines?|brioches?|""" +
                """chaussons? aux pommes?|pains? aux raisins|panettone|pastries|pastry)\b"""
        ),
    ),
    RegleSegment(
        "pains et assimiles",
        Regex("""\b(pains?|baguettes?|biscottes?|breads?)\b"""),
    ),
    RegleSegment(
        "snacks",
        Regex(
            """\b(snacks?|amuse gueules?|chips|bonbons?|confiseries?|confectioneries?|candies|candy|""" +
                """aperitifs?|biscuits?|madeleines?|marshmallows?|shortbread cookies?)\b"""
        ),
    ),
    RegleSegment(
        "produits laitiers frais et alternatives vegetales",
        Regex(
            """\b(yaourts?|yogourts?|yogurts?|fromages? blancs?|faisselle|skyr|quark|""" +
                """desserts? lactes?|produits? laitiers? frais|produits? laitiers? fermentes?|""" +
                """fermented milk products?)\b"""
        ),
    ),
    RegleSegment(
        "fromages et alternatives vegetales",
        Regex(
            """^(fromages?|comtes?|camemberts?|mozzarella|chevres?|bries?|emmental|raclette|fetas?|""" +
                """parmesan)( |$)|\bcheeses?\b"""
        ),
    ),
    RegleSegment(
        "gateaux et patisseries",
        Regex(
            """\b(gateaux?|patisseries?|cakes?|brownies?|muffins?|tartes? sucrees?|eclairs?|""" +
                """millefeuilles?|macarons?|donuts?|desserts?|cookies?)\b"""
        ),
    ),
    RegleSegment(
        "chocolats et produits a base de chocolat",
        Regex("""\b(chocolats?|chocolates?|cacao|pate de cacao)\b"""),
    ),
    RegleSegment(
        "confitures et assimiles",
        Regex(
            """\b(confitures?|marmelades?|jams?|pates? a tartiner|""" +
                """produits? a tartiner sucres?|spreads?)\b"""
        ),
    ),
    RegleSegment(
        "fruits a coque et graines oleagineuses",
        Regex(
            """\b(fruits? a coques?|noix|amandes?|noisettes?|pistaches?|""" +
                """cacahuetes?|graines?|oleagineux|nuts?|peanuts?|almonds?|peanut butters?|seeds?)\b"""
        ),
    ),
    RegleSegment(
        "laits",
        Regex("""^laits?( |$)|\b(milks?|plant based milks?)\b"""),
    ),
    RegleSegment(
        "beurres",
        Regex("""^beurres?( |$)"""),
    ),
    RegleSegment(
        "margarines",
        Regex("""^margarines?( |$)"""),
    ),
    RegleSegment(
        "huiles et graisses vegetales",
        Regex("""\b(huiles?|matieres? grasses? vegetales?|graisses? vegetales?|oils?)\b"""),
    ),
    RegleSegment(
        "sauces",
        Regex(
            """\b(sauces?|condiments?|mayonnaises?|ketchups?|moutardes?|mustards?|vinaigrettes?|vinaigres?|""" +
                """pestos?|tomato sauces?|tapeno?ades?)\b"""
        ),
    ),
    RegleSegment(
        "oeufs",
        Regex("""^(oeufs?|oeufs? durs?|oeufs? frais|oeufs? de poule|eggs?|chicken eggs?|large eggs?)$"""),
    ),
    RegleSegment(
        "charcuteries",
        Regex(
            """\b(charcuteries?|jambons?|lardons?|lards?|bacons?|saucisses?|saucissons?|terrines?|""" +
                """rillettes?|pates? en croute|boudins?|chorizos?|salamis?|mortadelles?|andouillettes?|""" +
                """cervelas|coppas?|fuets?|foies? gras)\b"""
        ),
    ),
    RegleSegment(
        "viandes cuites",
        Regex(
            """\b(viandes?|volailles?|poulets?|dindes?|boeufs?|porcs?|veaux?|agneaux?|moutons?|canards?|""" +
                """gigots?|escalopes?|steaks?|rotis?|meats?|poultry|chickens?|turkeys?|beefs?|porks?)\b"""
        ),
    ),
    RegleSegment(
        "poissons cuits",
        Regex(
            """\b(poissons?|saumons?|thons?|cabillauds?|truites?|sardines?|""" +
                """maquereaux?|harengs?|fish(es)?|salmon|tuna|cod)\b"""
        ),
    ),
    RegleSegment(
        "produits a base de poissons et produits de la mer",
        Regex(
            """\b(produits? de la mer|fruits? de mer|salades? de fruits de mer|crevettes?|crabes?|moules?|""" +
                """huitres?|coquillages?|calmars?|poulpes?|surimi|seafoods?|shrimps?)\b"""
        ),
    ),
    RegleSegment(
        "legumineuses",
        Regex(
            """\b(legumineuses?|pois chiches?|lentilles?|feves?|pois casses?|legumes? secs?|""" +
                """haricots? (blancs?|rouges?|noirs?|secs?))\b"""
        ),
    ),
    RegleSegment(
        "cereales de petit-dejeuner",
        Regex(
            """\b(cereales? (de|pour) petit dejeuner|mueslis?|corn flakes|petales? de cereales?|""" +
                """breakfast cereals?)\b"""
        ),
    ),
    RegleSegment(
        "pates, riz et cereales",
        Regex(
            """\b(pates? alimentaires?|pates? a cuire|nouilles?|riz|rice|pastas?|semoule|quinoa|""" +
                """boulgour|polenta|cereales? et derives?|cereals?)\b"""
        ),
    ),
    RegleSegment(
        "pommes de terre et autres tubercules",
        Regex("""\b(pommes? de terre|patates?|potatos?|potatoes|tubercules?|manioc)\b"""),
    ),
    RegleSegment(
        "fruits",
        Regex(
            """^(fruits?|salades? de fruits( |$)|pommes?( |$)|bananes?( |$)|""" +
                """oranges?( |$)|fraises?( |$)|raisins?( |$)|cerises?( |$)|peches?( |$)|poires?( |$)|""" +
                """mangues?( |$)|kiwis?( |$)|ananas( |$)|melons?( |$)|framboises?( |$)|citrons?( |$)|""" +
                """figues? seches?)"""
        ),
    ),
    RegleSegment(
        "legumes",
        Regex(
            """^(legumes?|vegetables?|petits pois|tomates?( |$)|carottes?( |$)|""" +
                """courgettes?( |$)|oignons?( |$)|epinards?( |$)|haricots? verts?( |$)|brocolis?( |$)|""" +
                """concombres?( |$)|poivrons?( |$)|choux?( |$)|champignons?( |$)|salades?( |$))"""
        ),
    ),
    RegleSegment(
        "eaux",
        Regex("""^(eaux?( (minerales?|de sources?|de coco))?|waters?|mineral waters?)( |$)"""),
    ),
    RegleSegment(
        "bieres",
        Regex("""^(bieres?|beers?)( |$)"""),
    ),
    RegleSegment(
        "vins",
        Regex("""^(vins?|wines?)( |$)"""),
    ),
    RegleSegment(
        "boisson alcoolisees",
        Regex("""\b(boissons? alcoolisees?|alcools?|spiritueux|liqueurs?|cidres?|champagne)\b"""),
    ),
    RegleSegment(
        "boissons sans alcool",
        Regex(
            """\b(boissons? sans alcool|boissons? aux fruits|jus|nectars?|sodas?|limonades?|colas?|""" +
                """soft drinks?|juices?)\b"""
        ),
    ),
    RegleSegment(
        "boissons",
        Regex("""\b(boissons?|cafes?|thes?|tisanes?|infusions?|beverages?|drinks?|coffees?|teas?)\b"""),
    ),
)
