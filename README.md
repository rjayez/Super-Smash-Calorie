# Super-Smash-Calorie

Application Android personnelle pour suivre ses calories et ses macronutriments au quotidien. Elle fonctionne entièrement hors ligne et garde toutes les données sur le téléphone : aucun compte, aucun serveur, aucun appel réseau.

## État du projet

- Spécification de la version 1 : issue #13.
- Décisions d'architecture : [ADR-0001](docs/adr/0001-architecture-hexagonale-legere.md).
- Fonctionnalités de la version 1 découpées en issues #1 à #11.
- Version 2, reconnaissance photo : issue #12 et spec #14.
- Le code de l'application n'est pas encore commencé. L'issue #1 est le point de départ.

## Fonctionnalités de la version 1

- **Écran du jour** : calories consommées, objectif, reste (parfois négatif), barres de macros, détail par repas (petit-déjeuner, déjeuner, dîner, collation). Une journée va de minuit à minuit.
- **Ajout d'un aliment** : recherche par nom (Ciqual d'abord, produits de marque ensuite) ou scan du code-barres. Quantité en grammes, portions par défaut par catégorie et portions personnelles.
- **Repas sauvegardés** :
  - combinaisons d'aliments avec leurs quantités ;
  - recettes maison : ingrédients, poids cuit, portion en grammes ou en parts.
  - Les deux s'ajoutent à un créneau en un geste.
- **Objectif calorique** : formule de Mifflin-St Jeor multipliée par un coefficient d'activité, écart initial de -250 kcal par jour, plancher de prudence (1 200 kcal pour une femme, 1 500 kcal pour un homme).
- **Objectifs de macros** : protéines à 1,2 g par kg de poids actuel, lipides à 37,5 % des calories, glucides le reste. Garde-fou : les protéines sont plafonnées à 20 % quand les glucides tomberaient sous 40 %.
- **Suivi du poids** : pesées, tendance sur 3 semaines. L'app propose un ajustement de l'objectif de +/-100 kcal que l'utilisateur accepte ou refuse.

## Version 2 : reconnaissance photo

L'utilisateur prend une assiette en photo. L'app propose une liste d'aliments avec des quantités estimées. Tout se corrige avant d'enregistrer : rien n'est ajouté sans validation.

Le choix entre une API cloud (clé personnelle) et un modèle sur le téléphone se fera au début de la version 2, après un essai sur 20 assiettes réelles. La photo sera le seul usage pouvant demander le réseau. Voir l'issue #12 et la spec #14.

## Sources de données

- **Ciqual 2025 (ANSES)** : 3 484 aliments, licence ouverte Etalab 2.0. Mention obligatoire affichée dans l'app : « Anses. 2025. Ciqual French food composition table ».
- **Open Food Facts** : produits vendus en France qui ont énergie, protéines, glucides, lipides et un nom en français. Extrait embarqué dans l'APK, mis à jour à chaque version de l'app. Taille attendue de l'APK : 50 à 100 Mo.
- Les valeurs inconnues restent inconnues : elles s'affichent « ? » et ne sont jamais comptées comme 0.

## Mise à jour de la base embarquée

Avant chaque version :

1. Récupérer les codes-barres inconnus enregistrés sur le téléphone, sans permission réseau : `adb pull /sdcard/Android/data/fr.rjayez.supersmashcalorie/files/codes_inconnus.json`.
2. Relancer `python tools/build_food_db.py --codes-inconnus codes_inconnus.json` (dépendances : `tools/requirements.txt`, plusieurs Go de cache ; l'option est facultative s'il n'y a pas de codes). Le script remplace `app/src/main/assets/aliments.db.gz` et `aliments.db.version`, affiche les nombres d'aliments Ciqual et Open Food Facts retenus, puis classe chaque code inconnu en complet, incomplet (écarté par le filtre) ou absent.
3. Lancer les tests de contrat de la base : `./gradlew :domain:test` (dont `BaseAlimentsContratTest`).
4. Vérifier la taille de l'APK (ordre de grandeur attendu : 50 à 100 Mo).

L'enregistrement des codes-barres inconnus est décrit dans l'[ADR-0004](docs/adr/0004-codes-barres-inconnus.md).

## Architecture

Architecture hexagonale légère, sans couche de cas d'usage. Détails dans [ADR-0001](docs/adr/0001-architecture-hexagonale-legere.md).

- **`:domain`** : module Kotlin pur, sans Android ni Koin. Il contient les types du métier, les calculs, les validations, la recherche, les portions par défaut, et les ports (dépôts Aliments, Journal, Profil, Poids, CodesInconnus ; ScannerCodeBarres et ReconnaissancePhoto).
- **`:app`** : Kotlin + Jetpack Compose, `minSdk 26`. Organisé par fonctionnalité. Deux bases : la base d'aliments livrée en lecture seule (copiée au premier lancement) et la base utilisateur en Room. Koin et les adaptateurs vivent ici.
- **Tests** : tests unitaires JUnit sur `:domain`, faux dépôts, faux scanner et fausse proposition. Les ViewModels se construisent à la main dans les tests. Un test de câblage vérifie les modules Koin.

## Carte du code (Graphify)

Le dépôt utilise [Graphify](https://github.com/Graphify-Labs/graphify) (moteur open source, Apache 2.0) pour donner à l'agent une carte du code. Le skill est dans `.agents/skills/graphify/`. Les fichiers générés vont dans `graphify-out/`, ignoré par git. `.graphifyignore` retire les skills tiers du graphe.

- Installation : `python -m pip install --user graphifyy` (Python 3.11 à 3.14). Sur Windows, ajouter `%APPDATA%\Python\Python312\Scripts` au `PATH` de l'utilisateur, puis ouvrir un nouveau terminal.
- Construire le graphe complet, code et docs : demander `/graphify .` à l'agent. Sans backend LLM, les docs ne sont pas extraites.
- Reconstruire le graphe du code seul : `graphify extract . --code-only`, puis `graphify cluster-only . --no-label` pour produire `GRAPH_REPORT.md` et `graph.html`.
- Mise à jour incrémentale : `graphify update .` suffit après un changement de code ; un changement de doc demande de l'extraire via l'agent.

## Hors périmètre de la version 1

Photo, compte, cloud, partage, Play Store, sauvegarde exportable, autres langues, micronutriments, consultation des jours passés.

## Installation

L'application sera livrée sous forme d'un APK installé à la main sur le téléphone. Le Play Store n'est pas prévu.
