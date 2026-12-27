# Suivi des issues : GitHub

Les issues et les specs de ce dépôt vivent dans GitHub Issues. Utiliser la CLI `gh` pour toutes les opérations.

## Conventions

- **Créer une issue** : `gh issue create --title "..." --body "..."`. Utiliser un heredoc pour les corps multi-lignes.
- **Lire une issue** : `gh issue view <number> --json number,title,body,labels,comments`.
- **Lister les issues** : `gh issue list --state open --json number,title,body,labels,comments --jq '[.[] | {number, title, body, labels: [.labels[].name], comments: [.comments[].body]}]'` avec les filtres `--label` et `--state` adaptés.
- **Faire d'une issue une sous-issue d'une issue parente** : `gh issue create --parent <parent> ...`, ou `gh issue edit <parent> --add-sub-issue <child>` ensuite (`gh` 2.94+). Avec un `gh` plus ancien : `gh api --method POST repos/<owner>/<repo>/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>` (identifiant de base de données, comme dans **Blocage** ci-dessous). Sans sous-issues, mettre `Part of #<parent>` en haut du corps de l'issue enfant.
- **Blocage** : les **dépendances d'issue natives** de GitHub, la représentation canonique et visible dans l'interface. Ajouter une arête avec `gh issue create --blocked-by <n>,<n> ...` ou `gh issue edit <child> --add-blocked-by <blocker>` (`gh` 2.94+). Avec un `gh` plus ancien : `gh api --method POST repos/<owner>/<repo>/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`, où `<blocker-db-id>` est l'**identifiant de base de données** numérique du bloqueur (`gh api repos/<owner>/<repo>/issues/<n> --jq .id`, _pas_ `#number` ni `node_id`). Quand les dépendances ne sont pas disponibles, revenir à une ligne `Blocked by: #<n>, #<n>` en haut du corps de l'issue enfant. Un ticket est débloqué quand tous ses bloqueurs sont fermés.
- **Compter les bloqueurs ouverts** : `gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by` (bloqueurs ouverts seulement ; 0 signifie qu'on peut commencer). `gh issue view <n> --json blockedBy` liste aussi les bloqueurs fermés, donc filtrer : `--jq '[.blockedBy.nodes[] | select(.state == "OPEN")] | length'`.
- **Commenter une issue** : `gh issue comment <number> --body "..."`
- **Ajouter / retirer des labels** : `gh issue edit <number> --add-label "..."` / `--remove-label "..."`
- **Fermer** : poster l'explication avec `gh issue comment <number> --body "..."`, puis `gh issue close <number>`. Sur une issue déjà fermée, `gh issue close --comment` perd le commentaire et sort quand même avec le code 0.

Déduire le dépôt depuis `git remote -v` ; `gh` le fait automatiquement quand on est dans un clone.

Ne créer des issues que dans le dépôt de l'utilisateur. Ne jamais créer d'issue dans `mattpocock/skills` (le dépôt d'où viennent ces skills) sauf si l'utilisateur en est propriétaire. Dans un fork, `gh` peut choisir par défaut le parent amont ; donc avant le premier `gh issue create` d'une session, vérifier la cible avec `gh repo view --json nameWithOwner` et la confirmer avec l'utilisateur si ce n'est pas son dépôt.

## Les pull requests comme surface de triage

**PRs comme surface de demande : `no`.** _(Mettre `yes` si ce dépôt traite les PR externes comme des demandes de fonctionnalité ; `/triage` lit ce drapeau.)_

Quand c'est à `yes`, les PR passent par les mêmes labels et états que les issues, avec les équivalents `gh pr` :

- **Lire une PR** : `gh pr view <number>`, puis `gh pr view <number> --comments` (hors d'un TTY, `--comments` affiche seulement les commentaires, pas le corps), et `gh pr diff <number>` pour le diff.
- **Lister les PR externes pour le triage** : `gh api --paginate 'repos/{owner}/{repo}/pulls?state=open' --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`.
- **Commenter / labelliser / fermer** : `gh pr comment`, `gh pr edit --add-label`/`--remove-label`, `gh pr close`.

GitHub partage un même espace de numéros entre issues et PR, donc un `#42` seul peut être l'un ou l'autre : résoudre avec `gh pr view 42`, puis se rabattre sur `gh issue view 42`.

## Quand un skill dit « publier dans l'issue tracker »

Créer une issue GitHub.

## Quand un skill dit « récupérer le ticket concerné »

Le lire comme dans **Lire une issue** ci-dessus.

## Opérations de wayfinding

Utilisées par `/wayfinder`. La **carte** est une seule issue dont les issues **enfants** sont des tickets.

- **Carte** : une seule issue labellisée `wayfinder:map`, avec le corps Notes / Decisions-so-far / Fog. `gh issue create --label wayfinder:map`.
- **Ticket enfant** : une issue liée à la carte comme sous-issue GitHub (voir **Faire d'une issue une sous-issue d'une issue parente**). Là où les sous-issues ne sont pas activées, ajouter l'enfant dans la liste de tâches du corps de la carte et mettre `Part of #<map>` en haut du corps de l'issue enfant. Labels : `wayfinder:<type>` (`research`/`prototype`/`grilling`/`task`). Une fois réclamé, le ticket est assigné au développeur qui pilote la carte.
- **Blocage** : voir **Blocage** dans Conventions.
- **Requête de frontière** : lister les sous-issues ouvertes de la carte sans assigné et sans bloqueur ouvert, dans l'ordre de la carte ; la première gagne. `gh api --paginate repos/{owner}/{repo}/issues/<map>/sub_issues --jq '.[] | select(.state == "open" and (.assignees | length) == 0 and .issue_dependencies_summary.blocked_by == 0) | "#\(.number) \(.title)"'`. Sans sous-issues, lire les enfants depuis la liste de tâches de la carte, et retirer ceux qui ont un assigné ou une issue ouverte dans leur ligne `Blocked by`.
- **Réclamer** : `gh issue edit <n> --add-assignee @me`, la première écriture de la session.
- **Résoudre** : `gh issue comment <n> --body "<answer>"`, puis `gh issue close <n>`, puis ajouter un pointeur de contexte (gist + lien) sous le titre `## Decisions so far` de la carte.
