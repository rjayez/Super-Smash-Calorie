"""Tests unitaires du script d'extraction de la base d'aliments."""

import hashlib
import importlib.util
import json
import tempfile
import unittest
from pathlib import Path

import build_food_db

DUCKDB_DISPONIBLE = importlib.util.find_spec("duckdb") is not None


class NormalisationTest(unittest.TestCase):
    def test_la_normalisation_python_correspond_au_fichier_de_reference(self):
        build_food_db.verifier_normalisation()

    def test_les_valeurs_absentes_de_ciqual_restent_inconnues(self):
        self.assertIsNone(build_food_db.valeur_ciqual("-"))
        self.assertIsNone(build_food_db.valeur_ciqual(None))
        self.assertIsNone(build_food_db.valeur_ciqual("traces"))
        self.assertIsNone(build_food_db.valeur_ciqual("< 0,5"))

    def test_les_valeurs_ciqual_gardent_leur_precision(self):
        self.assertEqual(371.0, build_food_db.valeur_ciqual("371"))
        self.assertEqual(1.06, build_food_db.valeur_ciqual("1,06"))
        self.assertEqual(0.0, build_food_db.valeur_ciqual(0))
        self.assertEqual(19.7, build_food_db.valeur_ciqual(19.7))

    def test_le_fichier_de_reference_couvre_les_cas_d_usage(self):
        paires = json.loads(
            Path(build_food_db.REFERENCE_NORMALISATION).read_text(encoding="utf-8")
        )
        self.assertGreaterEqual(len(paires), 5)
        for paire in paires:
            self.assertEqual(build_food_db.normaliser(paire["entree"]), paire["normalise"])


class EstLiquideTest(unittest.TestCase):
    def test_les_categories_de_liquides_sont_reconnues(self):
        self.assertTrue(build_food_db.est_liquide("boissons sans alcool"))
        self.assertTrue(build_food_db.est_liquide("eaux"))
        self.assertTrue(build_food_db.est_liquide("laits"))
        self.assertTrue(build_food_db.est_liquide("huiles et graisses végétales"))
        self.assertTrue(
            build_food_db.est_liquide("Boissons, Boissons gazeuses, Sodas, Sodas au cola")
        )
        self.assertTrue(
            build_food_db.est_liquide("Aliments et boissons à base de végétaux, Boissons, Thés")
        )

    def test_les_categories_solides_et_absentes_ne_sont_pas_liquides(self):
        self.assertFalse(build_food_db.est_liquide(None))
        self.assertFalse(build_food_db.est_liquide(""))
        self.assertFalse(build_food_db.est_liquide("fruits"))
        self.assertFalse(build_food_db.est_liquide("produits laitiers frais et alternatives végétales"))
        self.assertFalse(build_food_db.est_liquide("légumes"))
        self.assertFalse(build_food_db.est_liquide("Snacks, Chocolats, Chocolats au lait"))
        self.assertFalse(
            build_food_db.est_liquide(
                "Aliments et boissons à base de végétaux, Aliments d'origine végétale, Pains"
            )
        )


class EmpreinteVersionTest(unittest.TestCase):
    def test_l_empreinte_sha256_correspond_au_contenu_du_fichier(self):
        with tempfile.TemporaryDirectory() as dossier:
            fichier = Path(dossier) / "base.db"
            fichier.write_bytes(b"contenu de la base")
            self.assertEqual(
                hashlib.sha256(b"contenu de la base").hexdigest(),
                build_food_db.empreinte_sha256(fichier),
            )

    def test_le_fichier_de_version_est_place_a_cote_de_la_base_compressee(self):
        self.assertEqual(
            Path("assets/aliments.db.gz").parent / "aliments.db.version",
            build_food_db.fichier_version(Path("assets/aliments.db.gz")),
        )


class CodesInconnusTest(unittest.TestCase):
    def test_la_liste_exportee_par_l_application_est_lue_sans_doublon(self):
        with tempfile.TemporaryDirectory() as dossier:
            fichier = Path(dossier) / "codes_inconnus.json"
            fichier.write_text(
                json.dumps(
                    [
                        {"code": "96385074", "derniereRencontre": "2027-01-02T18:30:00"},
                        {"code": "3017620422003", "derniereRencontre": "2027-01-02T18:31:00"},
                        {"code": "96385074", "derniereRencontre": "2027-01-03T08:00:00"},
                    ]
                ),
                encoding="utf-8",
            )

            self.assertEqual(
                ["3017620422003", "96385074"],
                build_food_db.lire_codes_inconnus(fichier),
            )

    def test_une_liste_exportee_invalide_est_refusee(self):
        with tempfile.TemporaryDirectory() as dossier:
            fichier = Path(dossier) / "codes_inconnus.json"
            fichier.write_text(json.dumps({"code": "96385074"}), encoding="utf-8")
            with self.assertRaises(ValueError):
                build_food_db.lire_codes_inconnus(fichier)
            fichier.write_text(
                json.dumps([{"derniereRencontre": "2027-01-02T18:30:00"}]),
                encoding="utf-8",
            )
            with self.assertRaises(ValueError):
                build_food_db.lire_codes_inconnus(fichier)

    def test_un_code_est_classe_complet_incomplet_ou_absent(self):
        self.assertEqual(build_food_db.STATUT_ABSENT, build_food_db.statut_code(None))
        complet = {
            "en_france": True,
            "nom": "Produit",
            "kcal": 100.0,
            "proteines": 1.0,
            "glucides": 2.0,
            "lipides": 3.0,
        }
        self.assertEqual(build_food_db.STATUT_COMPLET, build_food_db.statut_code(complet))
        cas_incomplets = [
            {**complet, "en_france": False},
            {**complet, "nom": None},
            {**complet, "nom": "   "},
            {**complet, "kcal": None},
            {**complet, "proteines": None},
            {**complet, "glucides": None},
            {**complet, "lipides": None},
        ]
        for ligne in cas_incomplets:
            self.assertEqual(build_food_db.STATUT_INCOMPLET, build_food_db.statut_code(ligne))

    @unittest.skipUnless(DUCKDB_DISPONIBLE, "duckdb requis pour interroger un export Parquet")
    def test_les_codes_inconnus_sont_verifies_dans_l_export_open_food_facts(self):
        import duckdb

        with tempfile.TemporaryDirectory() as dossier:
            parquet = Path(dossier) / "food.parquet"
            connexion = duckdb.connect()
            try:
                connexion.execute(
                    """
                    CREATE TABLE off AS
                    SELECT '11111111' AS code, 'Marque' AS brands, 'cat' AS categories,
                        [{'lang': 'fr', 'text': 'Produit complet'}] AS product_name,
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ] AS nutriments,
                        ['en:france'] AS countries_tags, 2 AS last_modified_t
                    UNION ALL
                    SELECT '22222222', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Produit hors France'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ],
                        ['en:belgium'], 2
                    UNION ALL
                    SELECT '33333333', 'Marque', 'cat',
                        [{'lang': 'en', 'text': 'English name'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ],
                        ['en:france'], 2
                    UNION ALL
                    SELECT '44444444', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Produit sans lipides'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0}
                        ],
                        ['en:france'], 2
                    UNION ALL
                    SELECT '66666666', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Ancienne version incomplète'}],
                        [{'name': 'energy-kcal', '100g': 100.0}],
                        ['en:france'], 1
                    UNION ALL
                    SELECT '66666666', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Version complète'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ],
                        ['en:france'], 2
                    UNION ALL
                    SELECT '77777777', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Version française complète'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ],
                        ['en:france'], 1
                    UNION ALL
                    SELECT '77777777', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Version belge plus récente'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ],
                        ['en:belgium'], 2
                    UNION ALL
                    SELECT '88888888', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Version française complète'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0},
                            {'name': 'fat', '100g': 3.0}
                        ],
                        ['en:france'], 1
                    UNION ALL
                    SELECT '88888888', 'Marque', 'cat',
                        [{'lang': 'fr', 'text': 'Version française incomplète'}],
                        [
                            {'name': 'energy-kcal', '100g': 100.0},
                            {'name': 'proteins', '100g': 1.0},
                            {'name': 'carbohydrates', '100g': 2.0}
                        ],
                        ['en:france'], 2
                    """
                )
                connexion.execute("COPY off TO ? (FORMAT PARQUET)", [str(parquet)])
            finally:
                connexion.close()

            statuts = build_food_db.verifier_codes_inconnus(
                parquet,
                [
                    "11111111", "22222222", "33333333", "44444444", "55555555",
                    "66666666", "77777777", "88888888",
                ],
            )

            self.assertEqual(
                {
                    "11111111": build_food_db.STATUT_COMPLET,
                    "22222222": build_food_db.STATUT_INCOMPLET,
                    "33333333": build_food_db.STATUT_INCOMPLET,
                    "44444444": build_food_db.STATUT_INCOMPLET,
                    "55555555": build_food_db.STATUT_ABSENT,
                    "66666666": build_food_db.STATUT_COMPLET,
                    "77777777": build_food_db.STATUT_COMPLET,
                    "88888888": build_food_db.STATUT_INCOMPLET,
                },
                statuts,
            )

    def test_une_liste_vide_ne_demande_rien_a_duckdb(self):
        self.assertEqual({}, build_food_db.verifier_codes_inconnus(Path("absent.parquet"), []))


if __name__ == "__main__":
    unittest.main()
