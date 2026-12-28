# Super-Smash-Calorie

Ce fichier guide l'agent. Le projet lui-même est décrit dans la documentation, qui reste la seule source de vérité.

## Lire d'abord

- `README.md` : état du projet, périmètre, fonctionnalités, architecture, sources de données.
- `GLOSSARY.md` : vocabulaire du domaine. Utiliser ces termes tels quels, dans le code, les issues et les tests (voir **Langue** pour la forme des identifiants).
- `docs/adr/` : décisions d'architecture. Si un changement contredit un ADR, le signaler au lieu de l'écraser.
- L'issue GitHub concernée (voir **Skills d'agent**). La spec de la version 1 est #13 ; le découpage est dans #1 à #11 ; la version 2 est #12 et #14.

Ne pas recopier ces documents dans le code ou dans un autre fichier. Y renvoyer avec un lien.

## Ce que l'agent doit faire

- Partir d'une issue et rester dans son périmètre.
- Faire le strict nécessaire : pas de refactor, de dépendance ou de fonctionnalité en plus.
- Respecter l'architecture et les règles métier décrites dans les docs. Ne pas les réinterpréter.
- En cas de doute sur une règle métier, demander plutôt que deviner.
- Consigner une décision d'architecture dans un nouvel ADR sous `docs/adr/` et un nouveau terme du domaine dans `GLOSSARY.md`.
- Le projet utilise Graphify pour la carte du code (`graphify-out/`, ignoré par git) : après une évolution conséquente du code, mettre à jour le graphe (voir la section « Carte du code (Graphify) » du `README.md`).
- Ne pas commiter, pousser, déployer ou fermer une issue sans que l'utilisateur le demande, sauf instruction explicite d'une issue.
- Dire ce qui n'a pas été vérifié au lieu d'affirmer que tout marche.

## Commandes

Le code n'est pas encore commencé (point de départ : issue #1). Quand le projet Gradle existe :

- Tests du domaine : `./gradlew :domain:test`
- Tests de l'app : `./gradlew :app:testDebugUnitTest`
- Build de débogage : `./gradlew :app:assembleDebug`

Après un changement, lancer la plus petite vérification qui le couvre (compile, typecheck ou test ciblé), pas toute la suite. Ne pas écrire de test pour un changement trivial de texte ou de style.

## Langue

- Interface, issues, docs, noms de tests : en français, avec accents et termes du glossaire.
- Commentaires : en français.
- Identifiants techniques (`:app` : écrans, ViewModels, navigation, modules Koin, stockage, adaptateurs) : en anglais.
- Termes du domaine (`GLOSSARY.md` et types métier de l'ADR-0001) : en français dans les identifiants du métier (types, fonctions, propriétés, ports), sans accents et sans traduction en anglais. Exemples : `Creneau`, `Entree`, `Pesee`, `Ecart`. Les textes affichés et les noms de tests gardent les accents (« Créneau », « Entrée », « Pesée », « Écart »).

## Skills d'agent

### Suivi des issues

Les issues vivent dans GitHub Issues pour `rjayez/Super-Smash-Calorie`. Voir `docs/agents/issue-tracker.md`.

### Docs du domaine

Contexte unique. Voir `docs/agents/domain.md`.
