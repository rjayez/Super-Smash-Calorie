# ADR-0003 : Version et mise à jour de la base d'aliments livrée

- Statut : accepté
- Date : 2027-01-02
- Portée : version 1 (spec #13), complète l'[ADR-0001](0001-architecture-hexagonale-legere.md)

## Contexte

L'[ADR-0001](0001-architecture-hexagonale-legere.md) prévoit une base d'aliments livrée copiée sur le téléphone au premier lancement. Or l'extrait Open Food Facts est mis à jour à chaque version de l'application : une installation existante doit recevoir la nouvelle base sans perdre ses données utilisateur. Le ticket #78 demande ce mécanisme.

## Décision

- Le script `tools/build_food_db.py` produit, à côté de `aliments.db.gz`, un fichier `aliments.db.version` qui contient l'empreinte SHA-256 de la base SQLite décompressée. Les deux fichiers sont embarqués dans les assets.
- La version installée sur le téléphone est un fichier `aliments.db.version` dans `filesDir`, à côté de `aliments.db`.
- Au démarrage, `DatabasePreparation` compare la version embarquée et la version installée. Elle recopie la base uniquement si le fichier est absent ou si la version diffère.
- La recopie reste atomique : copie dans un fichier temporaire, puis renommage vers `aliments.db`, écriture de la version et passage de la base en lecture seule. En cas d'échec avant le renommage, l'ancienne base reste utilisable et les fichiers temporaires sont supprimés.
- Les identifiants stables (`ciqual:<code>`, `off:<code>`) ne changent pas. Les entrées gardent leur instantané. Une portion personnelle dont l'aliment a disparu de la base reste dans la base utilisateur, sans effet, et redevient active si l'identifiant revient.
- Aucun changement de contenu ni de filtre de l'extrait Open Food Facts.

## Conséquences

- Une mise à jour de l'application avec une nouvelle base affiche l'écran de préparation le temps de la recopie, une fois.
- Un changement de base se détecte sans numéro de version géré à la main.
- Le fichier de version embarqué et la base compressée doivent rester cohérents ; un test de contrat le vérifie.

## Vérification

- Tests unitaires de `DatabasePreparation` : première copie, mise à jour de version, même version, échec de copie, échec de renommage.
- Test de contrat de la base livrée : version embarquée égale à l'empreinte de la base, identifiants stables.
- Test instrumenté `MiseAJourBaseAlimentsInstrumentedTest` : enregistre une entrée, une combinaison, une recette et une portion personnelle via les dépôts Room, remplace la base livrée par l'asset réel, puis vérifie que ces données restent valides. Il vérifie aussi, avec des copies dérivées de l'asset réel, qu'une portion personnelle dont l'aliment a disparu reste stockée, puis redevient active si l'aliment revient (la base de retour est simulée, pas une version livrée). Un cas pilote l'écran du Jour avec le vrai ViewModel et les dépôts Room : la fiche de modification s'ouvre sans portion orpheline, puis la portion réapparaît quand l'aliment revient.
- Tests du script `tools/test_build_food_db.py`.

## Références

- Issue : #78
- Spec : #13
- ADR : [ADR-0001](0001-architecture-hexagonale-legere.md)
