"""Tests unitaires du script d'extraction de la base d'aliments."""

import hashlib
import json
import tempfile
import unittest
from pathlib import Path

import build_food_db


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


if __name__ == "__main__":
    unittest.main()
