"""Tests unitaires du script d'extraction de la base d'aliments."""

import json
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


if __name__ == "__main__":
    unittest.main()
