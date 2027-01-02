# ADR-0004 : Enregistrement des codes-barres inconnus et vérification lors de la mise à jour de la base

- Statut : accepté
- Date : 2027-01-02
- Portée : version 1 (spec #13), complète l'[ADR-0001](0001-architecture-hexagonale-legere.md) et l'[ADR-0003](0003-version-base-aliments-livree.md)

## Contexte

Un code-barres absent de la base d'aliments livrée (scan ou saisie manuelle) laisse aujourd'hui l'écran « Produit absent de la base » sans aucune trace. Sans liste, il est impossible de vérifier, lors de la mise à jour de l'extrait Open Food Facts, si ces produits sont entrés dans l'extrait ou s'ils restent écartés par le filtre. L'application doit rester sans permission réseau.

## Décision

- `:domain` définit le type `CodeInconnu` (code et date de dernière rencontre) et le port `DepotCodesInconnus` (`enregistrer`, `codes`). `AddViewModel` enregistre chaque code introuvable, issu d'un scan ou d'une saisie manuelle, avec la date lue via l'horloge passée en paramètre. Le domaine ne lit jamais l'horloge.
- La base utilisateur Room gagne la table `code_inconnu` (migration 7 → 8), clé primaire `code` : un même code n'a qu'une ligne, la date de dernière rencontre est remplacée.
- L'adaptateur `RoomCodesInconnusRepository` réécrit, après chaque enregistrement, le fichier JSON `codes_inconnus.json` dans le dossier externe propre à l'application (`getExternalFilesDir`, sans permission). La liste complète est récupérée depuis le téléphone par `adb pull`. Si le stockage externe propre à l'application est indisponible, le fichier tombe dans `filesDir`, accessible seulement avec un APK de débogage (`adb exec-out run-as`).
- L'écran « Produit absent de la base » reste inchangé pour l'utilisateur.
- `tools/build_food_db.py` accepte `--codes-inconnus <fichier.json>` et classe chaque code dans l'export Open Food Facts courant : complet (présent avec toutes ses valeurs), incomplet (présent mais écarté par le filtre) ou absent. La ligne retenue est la dernière ligne vendue en France, comme pour la construction de la base. Le filtre et les identifiants ne changent pas.
- Aucun appel réseau n'est ajouté dans l'application.

## Conséquences

- La vérification lors de la mise à jour de la base se fait hors application, à partir du fichier JSON exporté.
- Une écriture ratée du fichier JSON ne perd pas le code : il reste dans la base utilisateur et le fichier est réécrit à la rencontre suivante.
- Le format du fichier JSON est partagé entre l'application et le script Python.
- Un code-barres inconnu reste dans la base utilisateur après la mise à jour ; il n'est pas supprimé si le produit devient présent.

## Vérification

- Tests unitaires de `AddViewModel` : scan et saisie manuelle d'un code inconnu, code trouvé non enregistré, même code rencontré deux fois.
- Tests unitaires de `RoomCodesInconnusRepository` : unicité du code, mise à jour de la date, contenu du fichier d'export, échec d'écriture sans perte.
- Test de migration instrumenté de `JournalDatabase` (version 7 → 8) et test unitaire de `AppModules`.
- Tests du script `tools/test_build_food_db.py` : lecture de la liste exportée, classement complet / incomplet / absent, requête DuckDB sur un export synthétique.
- Vérification manuelle décrite dans le `README.md` (section « Mise à jour de la base embarquée »).

## Références

- Issue : #68
- Spec : #13
- ADR : [ADR-0001](0001-architecture-hexagonale-legere.md), [ADR-0003](0003-version-base-aliments-livree.md)
