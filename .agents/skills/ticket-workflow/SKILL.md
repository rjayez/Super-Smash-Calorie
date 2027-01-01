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
- Lire le contexte utile : `README.md`, `GLOSSARY.md`, les ADR concernés. Utiliser le vocabulaire du glossaire tel quel, dans le code, les titres et les noms de tests.
- Annoncer le titre du ticket et son périmètre. En cas de doute sur une règle métier, demander plutôt que deviner. Si un changement contredit un ADR, le signaler au lieu de l'écraser.
- Toujours démarrer le ticket sur une branche à jour de `origin/main` : `git fetch origin`, puis créer la branche du ticket depuis `origin/main` (`git switch -c <branche> origin/main`), ou mettre à jour la branche existante par rebase sur `origin/main` (`git rebase origin/main`). Ne jamais partir d'un `main` local non mis à jour.

## 1. Implémenter avec ponytail

- Suivre le skill `ponytail` (niveau par défaut : full) : faire le plus petit changement complet qui satisfait le ticket.
- Chercher d'abord ce qui existe déjà dans le dépôt (helper, motif, dépendance installée) et l'utiliser comme le code voisin. Ne pas ajouter de dépendance, d'abstraction, de refactor ou de fonctionnalité hors périmètre.
- Respecter l'architecture de l'ADR-0001 : `:domain` en Kotlin pur, `:app` en Compose avec Koin, pas de couche de cas d'usage.
- Terminer tout ce que le changement touche : appelants, tests, fixtures. Être paresseux sur la solution, jamais sur le changement.
- Si un raccourci a une limite connue, l'écrire dans un commentaire `shortcut: ...` au-dessus du code concerné.
- Si le ticket exige une décision d'architecture ou un nouveau terme du domaine, créer un ADR sous `docs/adr/` ou ajouter le terme à `GLOSSARY.md` (voir `docs/agents/domain.md`).

## 2. Écrire les tests unitaires

- Écrire des tests unitaires pour chaque fonctionnalité ajoutée ou modifiée. Couvrir chaque branche et chaque condition : succès, erreur typée, cas limites, valeurs inconnues. Un test qui passe sans rien vérifier ne compte pas.
- Cible : au moins **90 % de couverture des conditions** sur le code touché (branches et conditions, pas seulement les lignes). Mesurer avec l'outil de couverture du projet (JaCoCo). Si aucun outil n'est configuré, le signaler dans la PR au lieu d'affirmer une couverture.
- Noms de tests en français, avec les termes du glossaire. Les tests du domaine vivent dans `:domain`, les tests des ViewModels dans `:app` avec de faux dépôts (voir `README.md`).
- Ne pas écrire de test pour un changement trivial de texte ou de style.
- Lancer la plus petite vérification qui couvre le changement, puis la commande adaptée à `AGENTS.md` :
  - `./gradlew :domain:test`
  - `./gradlew :app:testDebugUnitTest`
- En cas d'échec, corriger la cause. Ne pas affaiblir un test ni masquer une erreur pour le faire passer.

## 3. Revue de code indépendante

- Quand les tests passent, lancer un sous-agent dédié avec un contexte neuf. Lui seul fait la revue : c'est ce qui la rend indépendante et sans biais.
- Ne pas lui résumer l'implémentation ni l'orienter. Lui donner seulement le point fixe, le ticket et le skill à utiliser :
  - Point fixe : la base de la branche (en général `main`, ou `git merge-base main HEAD`).
  - Ticket : `#<numéro>`.
  - Consigne : « Utilise le skill `code-review` pour une revue indépendante des changements depuis le point fixe. Rends les constats Standards et Spec, sans modifier le code. »
- Le sous-agent ne modifie pas le code. Lire son rapport, puis traiter chaque constat :
  - corriger les vrais problèmes dans le périmètre du ticket et relancer la vérification ciblée ;
  - pour un constat hors périmètre, expliquer pourquoi dans la PR.
- Si la revue ne peut pas être lancée (pas de sous-agent disponible), le dire au lieu de la simuler.
- Remonter tous les points bloquants et suggestion de la revue à l'agent principal pour qu'il applique les corrections et modifie le code.

## 4. Commit et pull request

- Mettre à jour le graphe Graphify avant de commiter : lancer `graphify update .` après un changement de code. Pour un changement de doc, faire extraire les docs par l'agent. Voir la section « Carte du code (Graphify) » du `README.md`.
- Vérifier que le diff ne contient que le ticket : `git status`, `git diff`. Ne jamais commiter de secret ni de fichier local.
- Commiter sur la branche du ticket, avec un message clair au style du dépôt. Ne stager que les fichiers de ce ticket.
- Pousser la branche, puis ouvrir la PR avec `gh pr create` :
  - titre lisible, en français, qui reprend le sujet du ticket ;
  - corps avec le résumé du changement, `Closes #<numéro>`, les commandes de vérification lancées et leur résultat réel, le résultat de la revue de code et le traitement des constats ;
  - ce qui n'a pas été vérifié.
- Ne pas hésiter à faire des commits atomiques pour les micro-fonctionnalités : un commit par étape cohérente et testée, plutôt qu'un seul commit fourre-tout.
- Toujours commiter et créer la PR à la fin de la réalisation du ticket.
- Ne pas fermer l'issue à la main : `Closes #<numéro>` la fermera au merge.

# 5. Lance l'app en mode Debug pour l'utilisateur
- Déploie la version debug de l'application sur le téléphone via ADB pour que l'utilisateur constate lui-même de la nouvelle feature
- Si le ticket si prête, ouvre directement l'onglet ou la nouvelle fonctionnalité est implémenté

## Réponse finale

Répondre brièvement, dans la langue de l'utilisateur :

- Résumé du ticket en une ligne.
- ce qui a changé ;
- les tests et la couverture réellement observés (chiffre mesuré, ou « non mesurée ») ;
- les constats de la revue et leur traitement ;
- le lien de la PR ;
- ce qui n'a pas été vérifié.
