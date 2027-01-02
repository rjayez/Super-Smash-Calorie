#!/usr/bin/env python3
"""Construit la base d'aliments embarquée dans l'APK.

Télécharge Ciqual 2025 (ANSES) et l'export Parquet Open Food Facts, filtre les
produits vendus en France avec un nom en français et les quatre valeurs pour
100 g, puis écrit une base SQLite compacte.
"""

from __future__ import annotations

import argparse
import gzip
import hashlib
import json
import os
import re
import shutil
import sqlite3
import sys
import unicodedata
import urllib.request
from pathlib import Path

RACINE = Path(__file__).resolve().parent
CIQUAL_URL = "https://ciqual.anses.fr/assets/cms-files/aa2f9d380409ae5a/Table_Ciqual_2025_FR_2025_11_03.xlsx"
CIQUAL_FICHIER = "Table_Ciqual_2025_FR_2025_11_03.xlsx"
OFF_URL = "https://huggingface.co/datasets/openfoodfacts/product-database/resolve/main/food.parquet?download=true"
OFF_FICHIER = "food.parquet"
REFERENCE_NORMALISATION = RACINE / "normalisation_reference.json"
SORTIE_DEFAUT = RACINE.parent / "app" / "src" / "main" / "assets" / "aliments.db.gz"

# Statuts de vérification d'un code-barres inconnu dans l'export Open Food Facts.
STATUT_COMPLET = "complet"
STATUT_INCOMPLET = "incomplet"
STATUT_ABSENT = "absent"

# Un segment de catégorie qui commence par un de ces mots désigne un liquide.
CATEGORIE_LIQUIDE = re.compile(
    r"^(boissons?|eaux?|laits?|jus|sodas?|thes?|cafes?|infusions?|tisanes?|vins?|bieres?|cidre|champagnes?|alcools?|spiritueux|liqueurs?|huiles?)\b"
)

CREATION_TABLE = """
CREATE TABLE aliment (
    id TEXT PRIMARY KEY NOT NULL,
    source TEXT NOT NULL,
    nom TEXT NOT NULL,
    nom_normalise TEXT NOT NULL,
    marque TEXT,
    code_barres TEXT,
    categorie TEXT,
    kcal REAL,
    proteines REAL,
    glucides REAL,
    lipides REAL,
    liquide INTEGER NOT NULL DEFAULT 0
)
"""

INSERTION = """
INSERT INTO aliment (
    id, source, nom, nom_normalise, marque, code_barres, categorie,
    kcal, proteines, glucides, lipides, liquide
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
"""


def normaliser(texte: str) -> str:
    """Minuscules, sans accents, sans ligatures, espaces réduits."""
    sans_accents = "".join(
        c for c in unicodedata.normalize("NFD", texte) if unicodedata.category(c) != "Mn"
    )
    minuscules = sans_accents.lower().replace("œ", "oe").replace("æ", "ae")
    return " ".join(minuscules.split())


def est_liquide(categorie: str | None) -> bool:
    """Un aliment est liquide si un segment de sa catégorie commence par un mot de liquide."""
    if not categorie:
        return False
    return any(CATEGORIE_LIQUIDE.match(normaliser(segment)) for segment in categorie.split(","))


def verifier_normalisation() -> None:
    """Vérifie la copie Python de la normalisation contre le fichier de référence."""
    paires = json.loads(REFERENCE_NORMALISATION.read_text(encoding="utf-8"))
    for paire in paires:
        obtenu = normaliser(paire["entree"])
        if obtenu != paire["normalise"]:
            raise AssertionError(
                f"Normalisation divergente pour {paire['entree']!r} : {obtenu!r} != {paire['normalise']!r}"
            )


def valeur_ciqual(valeur: object) -> float | None:
    """Une valeur absente (« - »), « traces » ou bornée (« < 0,5 ») reste inconnue."""
    if valeur is None:
        return None
    if isinstance(valeur, (int, float)):
        return float(valeur)
    texte = str(valeur).strip()
    if not texte or texte == "-" or texte.lower() == "traces" or texte.startswith("<"):
        return None
    try:
        return float(texte.replace(",", "."))
    except ValueError:
        return None


def _texte(valeur: object) -> str | None:
    if valeur is None:
        return None
    texte = str(valeur).strip()
    return texte if texte and texte != "-" else None


def lire_ciqual(chemin: Path) -> list[tuple]:
    import openpyxl

    classeur = openpyxl.load_workbook(chemin, read_only=True, data_only=True)
    feuille = classeur[classeur.sheetnames[0]]
    lignes = feuille.iter_rows(values_only=True)
    entetes = [re.sub(r"\s+", " ", str(e or "")).strip() for e in next(lignes)]

    def colonne(prefixe: str) -> int:
        for index, entete in enumerate(entetes):
            if entete.startswith(prefixe):
                return index
        raise ValueError(f"Colonne Ciqual introuvable : {prefixe}")

    i_code = colonne("alim_code")
    i_nom = colonne("alim_nom_fr")
    i_groupe = colonne("alim_grp_nom_fr")
    i_sous_groupe = colonne("alim_ssgrp_nom_fr")
    i_kcal = colonne("Energie, Règlement UE N° 1169 2011 (kcal 100 g)")
    i_proteines = colonne("Protéines, N x facteur de Jones (g 100 g)")
    i_glucides = colonne("Glucides (g 100 g)")
    i_lipides = colonne("Lipides (g 100 g)")

    aliments = []
    for ligne in lignes:
        code = _texte(ligne[i_code])
        nom = _texte(ligne[i_nom])
        if code is None or nom is None:
            continue
        categorie = _texte(ligne[i_sous_groupe]) or _texte(ligne[i_groupe])
        aliments.append(
            (
                f"ciqual:{code}",
                "CIQUAL",
                nom,
                normaliser(nom),
                None,
                None,
                categorie,
                valeur_ciqual(ligne[i_kcal]),
                valeur_ciqual(ligne[i_proteines]),
                valeur_ciqual(ligne[i_glucides]),
                valeur_ciqual(ligne[i_lipides]),
                int(est_liquide(categorie)),
            )
        )
    classeur.close()
    return aliments


def lire_open_food_facts(chemin: Path):
    """Produit les lignes Open Food Facts retenues, une par code-barres."""
    import duckdb

    requete = """
    SELECT * EXCLUDE (rang) FROM (
        SELECT
            trim(code) AS code,
            trim(coalesce(brands, '')) AS marque,
            trim(coalesce(categories, '')) AS categorie,
            list_extract(
                list_filter(product_name, lambda x: x.lang = 'fr' AND trim(coalesce(x.text, '')) <> ''),
                1
            ).text AS nom,
            list_extract(list_filter(nutriments, lambda x: x.name = 'energy-kcal'), 1)."100g" AS kcal,
            list_extract(list_filter(nutriments, lambda x: x.name = 'proteins'), 1)."100g" AS proteines,
            list_extract(list_filter(nutriments, lambda x: x.name = 'carbohydrates'), 1)."100g" AS glucides,
            list_extract(list_filter(nutriments, lambda x: x.name = 'fat'), 1)."100g" AS lipides,
            row_number() OVER (PARTITION BY trim(code) ORDER BY last_modified_t DESC) AS rang
        FROM read_parquet(?)
        WHERE list_contains(countries_tags, 'en:france')
    )
    WHERE rang = 1
      AND code <> ''
      AND nom IS NOT NULL
      AND trim(nom) <> ''
      AND kcal IS NOT NULL
      AND proteines IS NOT NULL
      AND glucides IS NOT NULL
      AND lipides IS NOT NULL
    ORDER BY code
    """
    connexion = duckdb.connect()
    curseur = connexion.execute(requete, [str(chemin)])
    while True:
        lot = curseur.fetchmany(10_000)
        if not lot:
            break
        for code, marque, categorie, nom, kcal, proteines, glucides, lipides in lot:
            nom = nom.strip()
            yield (
                f"off:{code}",
                "OPEN_FOOD_FACTS",
                nom,
                normaliser(nom),
                marque or None,
                code,
                categorie or None,
                float(kcal),
                float(proteines),
                float(glucides),
                float(lipides),
                int(est_liquide(categorie)),
            )
    connexion.close()


def lire_codes_inconnus(chemin: Path) -> list[str]:
    """Lit la liste JSON exportée par l'application et renvoie les codes uniques triés."""
    donnees = json.loads(chemin.read_text(encoding="utf-8"))
    if not isinstance(donnees, list):
        raise ValueError(f"Liste de codes inconnus invalide dans {chemin}")
    codes: set[str] = set()
    for entree in donnees:
        code = entree.get("code") if isinstance(entree, dict) else None
        if not isinstance(code, str) or not code.strip():
            raise ValueError(f"Code-barres manquant dans {chemin}")
        codes.add(code.strip())
    return sorted(codes)


# même filtre que lire_open_food_facts : vendu en France, nom en français, quatre valeurs non nulles.
def statut_code(ligne: dict | None) -> str:
    """Classe un code-barres inconnu d'après la dernière ligne Open Food Facts de son code."""
    if ligne is None:
        return STATUT_ABSENT
    if not ligne.get("en_france"):
        return STATUT_INCOMPLET
    if not (ligne.get("nom") or "").strip():
        return STATUT_INCOMPLET
    if any(ligne.get(nutriment) is None for nutriment in ("kcal", "proteines", "glucides", "lipides")):
        return STATUT_INCOMPLET
    return STATUT_COMPLET


def lire_statuts_open_food_facts(chemin: Path, codes: list[str]) -> dict[str, dict]:
    """Dernière ligne Open Food Facts de chaque code demandé, sans le filtre d'embarquement."""
    if not codes:
        return {}
    import duckdb

    marques = ", ".join("?" for _ in codes)
    requete = f"""
    SELECT code, en_france, nom, kcal, proteines, glucides, lipides FROM (
        SELECT
            trim(code) AS code,
            list_contains(countries_tags, 'en:france') AS en_france,
            list_extract(
                list_filter(product_name, lambda x: x.lang = 'fr' AND trim(coalesce(x.text, '')) <> ''),
                1
            ).text AS nom,
            list_extract(list_filter(nutriments, lambda x: x.name = 'energy-kcal'), 1)."100g" AS kcal,
            list_extract(list_filter(nutriments, lambda x: x.name = 'proteins'), 1)."100g" AS proteines,
            list_extract(list_filter(nutriments, lambda x: x.name = 'carbohydrates'), 1)."100g" AS glucides,
            list_extract(list_filter(nutriments, lambda x: x.name = 'fat'), 1)."100g" AS lipides,
            row_number() OVER (
                PARTITION BY trim(code)
                ORDER BY NOT list_contains(countries_tags, 'en:france'), last_modified_t DESC
            ) AS rang
        FROM read_parquet(?)
        WHERE trim(code) IN ({marques})
    )
    WHERE rang = 1
    """
    connexion = duckdb.connect()
    try:
        curseur = connexion.execute(requete, [str(chemin), *codes])
        lignes: dict[str, dict] = {}
        while True:
            lot = curseur.fetchmany(10_000)
            if not lot:
                break
            for code, en_france, nom, kcal, proteines, glucides, lipides in lot:
                lignes[code] = {
                    "en_france": en_france,
                    "nom": nom,
                    "kcal": kcal,
                    "proteines": proteines,
                    "glucides": glucides,
                    "lipides": lipides,
                }
        return lignes
    finally:
        connexion.close()


def verifier_codes_inconnus(chemin_off: Path, codes: list[str]) -> dict[str, str]:
    """Classe chaque code-barres inconnu : complet, incomplet (écarté par le filtre) ou absent."""
    lignes = lire_statuts_open_food_facts(chemin_off, codes)
    return {code: statut_code(lignes.get(code)) for code in codes}


def afficher_verification_codes_inconnus(statuts: dict[str, str]) -> None:
    """Affiche le bilan des codes inconnus pour la préparation d'une version."""
    groupes = {STATUT_COMPLET: [], STATUT_INCOMPLET: [], STATUT_ABSENT: []}
    for code, statut in sorted(statuts.items()):
        groupes[statut].append(code)
    print(f"Codes inconnus complets dans l'export Open Food Facts : {len(groupes[STATUT_COMPLET])}")
    print(
        "Codes inconnus présents mais incomplets ou écartés par le filtre : "
        f"{len(groupes[STATUT_INCOMPLET])}"
    )
    for code in groupes[STATUT_INCOMPLET]:
        print(f"  - {code} : {STATUT_INCOMPLET}")
    print(
        "Codes inconnus toujours absents de l'export Open Food Facts : "
        f"{len(groupes[STATUT_ABSENT])}"
    )
    for code in groupes[STATUT_ABSENT]:
        print(f"  - {code} : {STATUT_ABSENT}")


def telecharger(url: str, destination: Path) -> None:
    if destination.exists() and destination.stat().st_size > 0:
        print(f"Source déjà présente : {destination}")
        return
    destination.parent.mkdir(parents=True, exist_ok=True)
    temporaire = destination.with_suffix(destination.suffix + ".part")
    print(f"Téléchargement de {url} vers {destination}")
    requete = urllib.request.Request(url, headers={"User-Agent": "Super-Smash-Calorie/1.0"})
    with urllib.request.urlopen(requete) as reponse, temporaire.open("wb") as sortie:
        total = int(reponse.headers.get("Content-Length") or 0)
        recu = 0
        prochain_palier = 100 * 1024 * 1024
        while True:
            bloc = reponse.read(1024 * 1024)
            if not bloc:
                break
            sortie.write(bloc)
            recu += len(bloc)
            if recu >= prochain_palier:
                pourcentage = f" ({recu * 100 // total} %)" if total else ""
                print(f"  {recu // (1024 * 1024)} Mo{pourcentage}")
                prochain_palier += 100 * 1024 * 1024
    os.replace(temporaire, destination)


def empreinte_sha256(chemin: Path) -> str:
    """Empreinte SHA-256 d'un fichier, en hexadécimal minuscule."""
    empreinte = hashlib.sha256()
    with chemin.open("rb") as fichier:
        for bloc in iter(lambda: fichier.read(1024 * 1024), b""):
            empreinte.update(bloc)
    return empreinte.hexdigest()


def fichier_version(sortie: Path) -> Path:
    """Fichier de version embarqué à côté de la base compressée."""
    return sortie.with_name(sortie.stem + ".version")


def construire_base(chemin_ciqual: Path, chemin_off: Path, sortie: Path) -> tuple[int, int]:
    sortie.parent.mkdir(parents=True, exist_ok=True)
    base_temporaire = sortie.parent / (sortie.name + ".sqlite.tmp")
    archive_temporaire = sortie.parent / (sortie.name + ".part")
    version = fichier_version(sortie)
    version_temporaire = version.with_name(version.name + ".part")
    for chemin in (base_temporaire, archive_temporaire, version_temporaire):
        if chemin.exists():
            chemin.unlink()
    base = sqlite3.connect(base_temporaire)
    base.execute("PRAGMA page_size = 8192")
    base.execute("PRAGMA journal_mode = OFF")
    base.execute("PRAGMA synchronous = OFF")
    base.execute(CREATION_TABLE)

    aliments_ciqual = lire_ciqual(chemin_ciqual)
    base.executemany(INSERTION, aliments_ciqual)

    nombre_off = 0
    lot: list[tuple] = []
    for aliment in lire_open_food_facts(chemin_off):
        lot.append(aliment)
        if len(lot) >= 10_000:
            base.executemany(INSERTION, lot)
            nombre_off += len(lot)
            lot.clear()
    if lot:
        base.executemany(INSERTION, lot)
        nombre_off += len(lot)

    base.execute(
        "CREATE INDEX idx_aliment_code_barres ON aliment(code_barres) WHERE code_barres IS NOT NULL"
    )
    base.commit()
    base.execute("VACUUM")
    base.close()
    empreinte = empreinte_sha256(base_temporaire)

    # La base compressée tient sous la limite de 100 Mo de GitHub ; AAPT la décompresse au packaging de l'APK sous le nom aliments.db.
    try:
        with base_temporaire.open("rb") as source, archive_temporaire.open("wb") as brut:
            with gzip.GzipFile(
                filename="aliments.db", mode="wb", fileobj=brut, compresslevel=9, mtime=0
            ) as archive:
                shutil.copyfileobj(source, archive)
        os.replace(archive_temporaire, sortie)
        version_temporaire.write_text(empreinte, encoding="ascii")
        os.replace(version_temporaire, version)
    finally:
        base_temporaire.unlink(missing_ok=True)
        archive_temporaire.unlink(missing_ok=True)
        version_temporaire.unlink(missing_ok=True)
    return len(aliments_ciqual), nombre_off


def main() -> int:
    parser = argparse.ArgumentParser(description="Construit la base d'aliments embarquée.")
    parser.add_argument(
        "--cache-dir",
        type=Path,
        default=RACINE / ".cache",
        help="Dossier des sources téléchargées (plusieurs Go).",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=SORTIE_DEFAUT,
        help="Chemin de la base SQLite compressée produite.",
    )
    parser.add_argument(
        "--codes-inconnus",
        type=Path,
        help="Liste JSON des codes-barres inconnus exportée depuis le téléphone, à vérifier dans l'export Open Food Facts.",
    )
    arguments = parser.parse_args()

    verifier_normalisation()
    chemin_ciqual = arguments.cache_dir / CIQUAL_FICHIER
    chemin_off = arguments.cache_dir / OFF_FICHIER
    telecharger(CIQUAL_URL, chemin_ciqual)
    telecharger(OFF_URL, chemin_off)

    nombre_ciqual, nombre_off = construire_base(chemin_ciqual, chemin_off, arguments.output)
    print(f"Aliments Ciqual retenus : {nombre_ciqual}")
    print(f"Produits Open Food Facts retenus : {nombre_off}")
    print(f"Base écrite : {arguments.output}")
    print(f"Version écrite : {fichier_version(arguments.output)}")
    if arguments.codes_inconnus:
        codes = lire_codes_inconnus(arguments.codes_inconnus)
        afficher_verification_codes_inconnus(verifier_codes_inconnus(chemin_off, codes))
    return 0


if __name__ == "__main__":
    sys.exit(main())
