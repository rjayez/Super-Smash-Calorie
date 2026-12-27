---
name: ticket-workflow
description: "Dérouler un ticket GitHub de bout en bout : implémentation avec le skill ponytail, tests unitaires avec au moins 90 % de couverture des conditions, revue de code indépendante par un sous-agent avec le skill code-review, puis commit et pull request. Utiliser quand l'utilisateur demande de créer, implémenter, réaliser ou livrer un ticket ou une issue, ou de le mener jusqu'à la PR. Même si l'utilisateur ne cite pas le workflow explicitement, utiliser ce skill dès qu'il confie un ticket à l'agent."
---

# Workflow d'un ticket

Ce workflow mène un ticket GitHub jusqu'à une pull request prête à relire. Chaque étape protège quelque chose : le périmètre du ticket, la preuve que le code fonctionne, le regard neuf d'une revue, puis une trace lisible dans Git.

Appliquer les étapes dans l'ordre. Ne pas passer à l'étape suivante tant que la précédente n'est pas vérifiée. Le dépôt reste la source de vérité : `AGENTS.md`, `README.md`, `GLOSSARY.md`, `docs/adr/` et `docs/agents/issue-tracker.md`.

## 0. Lire le ticket et le contexte

- Récupérer le ticket : `gh issue view <numéro> --json number,title,body,labels,comments`. Si l'utilisateur n'a pas donné de numéro ou si la référence est ambiguë, demander plutôt que deviner.
- S'il n'existe pas encore de ticket et que l'utilisateur demande de le créer, suivre `docs/agents/issue-tracker.md` (`gh issue create`, label `ready-for-agent`), puis continuer avec ce ticket.
- Vérifier les bloqueurs ouverts du ticket (`gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by`). Si un bloqueur est encore ouvert, le signaler avant de commencer.
- Se placer sur une branche dédiée au ticket, créée depuis `main` (`git switch -c <branche> main`). Une branche par ticket évite de mélanger les changements et donne un point fixe clair à la revue.
- Lire le contexte utile : `README.md`, `GLOSSARY.md`, les ADR concernés. Utiliser le vocabulaire du glossaire tel quel, dans le code, les titres et les noms de tests.
- Annoncer le titre du ticket et son périmètre. En cas de doute sur une règle métier, demander plutôt que deviner. Si un changement contredit un ADR, le signaler au lieu de l'écraser.
- Si les règles de langue ou de nommage des docs se contredisent, le signaler à l'utilisateur au lieu de choisir en silence.

## 1. Implémenter avec ponytail

- Suivre le skill `ponytail` (niveau par défaut : full) : faire le plus petit changement complet qui satisfait le ticket.
- Vérifier l'environnement de build avant de coder : JDK, wrapper Gradle, et plateforme Android du `compileSdk` (`sdkmanager --list_installed`). Si la plateforme manque, l'installer avec `sdkmanager` ou le signaler. Le premier build Gradle télécharge les dépendances et peut être long.
- Chercher d'abord ce qui existe déjà dans le dépôt (helper, motif, dépendance installée) et l'utiliser comme le code voisin. Ne pas ajouter de dépendance, d'abstraction, de refactor ou de fonctionnalité hors périmètre.
- Respecter l'architecture de l'ADR-0001 : `:domain` en Kotlin pur, `:app` en Compose avec Koin, pas de couche de cas d'usage.
- Terminer tout ce que le changement touche : appelants, tests, fixtures. Être paresseux sur la solution, jamais sur le changement.
- Si un raccourci a une limite connue, l'écrire dans un commentaire `shortcut: ...` au-dessus du code concerné.
- Si le ticket exige une décision d'architecture ou un nouveau terme du domaine, créer un ADR sous `docs/adr/` ou ajouter le terme à `GLOSSARY.md` (voir `docs/agents/domain.md`).

## 2. Écrire les tests unitaires

- Écrire des tests unitaires pour chaque fonctionnalité ajoutée ou modifiée. Couvrir chaque branche et chaque condition : succès, erreur typée, cas limites, valeurs inconnues. Un test qui passe sans rien vérifier ne compte pas : vérifier qu'il échoue quand on retire le code testé (par exemple le câblage Koin).
- Cible : au moins **90 % de couverture des conditions** sur le code touché (branches et conditions, pas seulement les lignes). Mesurer avec l'outil de couverture du projet (JaCoCo). Si le dépôt n'a pas encore d'outil de couverture et que le ticket ajoute du code avec des conditions, configurer JaCoCo dans le module concerné (rapport et vérification à 90 % sur les branches). Ne pas l'ajouter pour un ticket de configuration ou de mise en place sans logique. Sinon, signaler que la couverture n'a pas pu être mesurée au lieu d'affirmer un chiffre.
- Si le code touché n'a aucune condition (configuration, mise en page, enum), écrire « sans objet » dans la PR et la réponse finale. Ne pas inventer de code ou de type hors périmètre pour atteindre le seuil.
- Noms de tests en français, avec les termes du glossaire. Les tests du domaine vivent dans `:domain`, les tests des ViewModels dans `:app` avec de faux dépôts (voir `README.md`).
- Ne pas écrire de test pour un changement trivial de texte ou de style.
- Lancer la plus petite commande qui couvre le changement (voir `AGENTS.md`) :
  - `./gradlew :domain:test` pour le domaine ;
  - `./gradlew :app:testDebugUnitTest` pour l'app ;
  - `./gradlew :app:assembleDebug` si le ticket touche l'app ou le build ;
  - `./gradlew :domain:jacocoTestReport` pour lire la couverture.
- Si un critère d'acceptation demande une vérification sur téléphone ou émulateur et qu'aucun n'est disponible, le dire dans la PR et dans la réponse finale.
- En cas d'échec, corriger la cause. Ne pas affaiblir un test ni masquer une erreur pour le faire passer.

## 3. Revue de code indépendante

- Quand les tests passent, lancer un sous-agent dédié avec un contexte neuf. Lui seul fait la revue : c'est ce qui la rend indépendante et sans biais.
- Ne pas lui résumer l'implémentation ni l'orienter. Lui donner seulement le point fixe, le ticket et le skill à utiliser :
  - Point fixe : `main` (ou `git merge-base main HEAD` si la branche ne part pas de `main`).
  - Ticket : `#<numéro>`.
  - Consigne : « Utilise le skill `code-review` pour une revue indépendante des changements depuis le point fixe. Rends les constats Standards et Spec, sans modifier le code. »
  - Si les changements ne sont pas encore commités, lui demander d'inclure les fichiers non suivis (`git ls-files --others --exclude-standard`).
- Le sous-agent ne modifie pas le code. S'il ne peut pas lancer les sous-agents prévus par `code-review`, il fait les deux axes Standards et Spec lui-même et le signale.
- Lire son rapport, puis traiter chaque constat :
  - corriger les vrais problèmes dans le périmètre du ticket, y compris retirer ce qui est hors périmètre, et relancer la vérification ciblée ;
  - si une correction change beaucoup le diff, relancer une revue ciblée sur les corrections ;
  - pour un constat que tu ne corriges pas, expliquer pourquoi dans la PR.
- Si la revue ne peut pas être lancée (pas de sous-agent disponible), le dire au lieu de la simuler.

## 4. Commit et pull request

Si l'utilisateur n'a demandé que l'implémentation, s'arrêter avant cette étape et le dire.

- Vérifier que le diff ne contient que le ticket : `git status`, `git diff`. Ne jamais commiter de secret ni de fichier local.
- Commiter sur la branche du ticket, avec un message clair au style du dépôt. Ne stager que les fichiers de ce ticket.
- Pousser la branche, puis ouvrir la PR avec `gh pr create` :
  - titre lisible, en français, qui reprend le sujet du ticket ;
  - corps avec le résumé du changement, `Closes #<numéro>`, les commandes de vérification lancées et leur résultat réel, la couverture réelle (chiffre mesuré ou « sans objet »), le résultat de la revue de code et le traitement des constats ;
  - les critères d'acceptation non vérifiés.
- Ne pas fermer l'issue à la main : `Closes #<numéro>` la fermera au merge.

## Réponse finale

Répondre brièvement, dans la langue de l'utilisateur :

- ce qui a changé ;
- les tests et la couverture réellement observés (chiffre mesuré, « sans objet » ou « non mesurée ») ;
- les constats de la revue et leur traitement ;
- le lien de la PR ;
- ce qui n'a pas été vérifié.
