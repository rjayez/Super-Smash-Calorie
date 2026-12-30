# ADR-0002 : Identité visuelle et ergonomie

- Statut : accepté
- Date : 2026-12-29
- Portée : version 1 (spec #13), prépare la version 2 (#12)

## Contexte

L'application a l'apparence de Material par défaut : `MaterialTheme {}` sans thème, cinq onglets dont un onglet Ajout, des boîtes de dialogue pour la quantité et le créneau, et des écrans Repas, Recettes et Profil vides. La spec #13 fixe les fonctions et le vocabulaire, pas l'apparence ni les gestes du quotidien.

Le propriétaire veut une interface inspirée de Super Smash Bros. Ultimate pour les couleurs, les formes et la typographie, et de Yazio et PlateLens pour l'ergonomie (recherche rapide, portions en raccourcis, ajout en quelques gestes, tableau de bord). Rien ne doit être copié du jeu : ni personnage, ni logo, ni son.

Une interview de design en cinq manches, le 2026-12-29, a tranché les décisions. Ce document garde les décisions durables et leurs raisons. Les valeurs précises (couleurs, tailles, angles, durées) et le détail des écrans vivent dans [le document de design](../design/design-ui.md).

## Décision

### Un thème sombre unique, une couleur dominante par section

- Un seul thème, sombre. Une variante claire pourra s'ajouter plus tard sans changer la structure.
- Chaque onglet a sa couleur dominante, reprise dans ses sous-écrans et ses composants. Les couleurs de données (macros) sont fixes et toujours accompagnées de leur nom.
- Le rouge est réservé au « + » : c'est la seule action rouge de l'application. Il ne sert jamais pour une suppression, une erreur ou un accent.
- L'ambre signale ce qui demande l'attention : le dépassement de l'objectif et toutes les erreurs. Les valeurs inconnues gardent la couleur des textes secondaires.

### Typographie et formes inspirées du jeu, sans le copier

- Typographie : Barlow Condensed ExtraBold Italique (licence OFL) pour les titres et les grands chiffres, en capitales penchées ; Roboto pour le texte courant.
- Formes : parallélogrammes inclinés pour les titres, l'onglet actif et les raccourcis ; cartes à coins arrondis, sans ombre, avec un filet de couleur ; barres de données à bouts coupés en biais ; « + » rond rouge ; icônes pleines teintées.
- Aucun personnage, logo, élément graphique ou son repris du jeu. Aucun vocabulaire de jeu : les textes gardent les termes de la spec et du [glossaire](../../GLOSSARY.md).

### Mouvement discret

- Animations courtes, utiles : fiche montante, barres qui poussent, petit grossissement à la validation du « + » et du bouton « Ajouter ». Vibration légère à l'ajout et à la suppression. Aucun son.
- Le réglage Android « Supprimer les animations » est respecté : tout devient immédiat.

### Navigation et gestes du quotidien

- Quatre onglets en bas (Jour, Repas, Recettes, Profil) et un « + » central rouge à la place de l'onglet Ajout. Chaque carte de créneau du Jour a son « + ». Le scan est dans l'en-tête du Jour.
- L'ajout suit le parcours de Yazio : écran d'ajout plein écran (Aliments, Repas, Recettes), fiche montante depuis le bas, portions et créneau en raccourcis, action principale dans la zone du pouce.
- L'écran d'ajout propose les aliments récents puis fréquents ; il reste ouvert après un ajout et enchaîne les ajouts. Ces ajouts hors spec (#13), avec le bouton « Réessayer », seront écrits dans la spec ou l'issue avant d'être codés.
- Le créneau est présélectionné : par l'heure depuis le « + » central, par la carte depuis son « + », par l'Entrée quand on la modifie. Il reste toujours modifiable.
- Une Entrée se modifie dans une fiche montante : quantité et créneau. Elle se supprime depuis la fiche.
- Toute suppression d'un élément enregistré (Entrée, combinaison, recette, pesée, portion personnelle) demande confirmation. Le bouton de suppression est neutre, jamais rouge. Supprimer une combinaison ou une recette ne change pas les Entrées déjà ajoutées.
- Les portions personnelles s'enregistrent depuis la fiche d'ajout d'un aliment et remplacent les portions par défaut. Les quantités d'un ingrédient ou d'une ligne de combinaison passent par la même fiche.
- Le Jour est un tableau de bord en trois blocs : reste, barres de macros, cartes de créneau. Le reste peut être négatif et s'affiche alors en ambre avec le mot « Dépassement ».
- Le Profil est un seul écran défilant : objectif, profil, poids. La proposition d'ajustement de l'objectif s'affiche dans une popup au lancement ; « Plus tard » la reporte au lancement suivant et laisse une carte et une pastille dans le Profil. L'objectif ne change jamais sans accord.
- Le premier lancement enchaîne la Préparation, « Ton profil » puis « Ton objectif ».
- Aucun bouton photo en version 1. La version 2 ajoutera son point d'entrée dans l'en-tête du Jour et l'écran d'ajout, à côté du scan.
- L'interface fonctionne en portrait et en paysage. En paysage, le contenu s'élargit : le Jour passe en deux colonnes, les listes en grille, les fiches montantes sont centrées et limitées en largeur.

### Documents

- Le [document de design](../design/design-ui.md) est la référence unique des valeurs et des écrans. Le présent ADR fixe les décisions et leurs raisons, sans recopier ces valeurs.
- Une décision qui contredit cet ADR se signale et se discute ; elle ne s'écrase pas en silence.

## Conséquences

- Le `MaterialTheme {}` par défaut et les écrans actuels seront remplacés à l'implémentation : thème Compose, polices Barlow Condensed et Roboto embarquées, navigation à quatre onglets avec « + » central, fiches montantes à la place des boîtes de dialogue.
- Les polices ajoutent leurs fichiers et leurs licences (OFL pour Barlow Condensed, Apache 2.0 pour Roboto) à l'application.
- Le rouge n'étant plus disponible pour les erreurs, l'ambre porte à la fois le dépassement et les erreurs. Le reste négatif reste toujours visible.
- Le mode paysage demande des dispositions dédiées (deux colonnes, grille, largeurs maximales).
- Les ajouts hors spec (récents et fréquents, ajouts enchaînés, bouton « Réessayer ») demandent une mise à jour de la spec #13 ou des issues concernées avant leur code.
- Aucun code n'est changé par cet ADR.

## Vérification

- À l'implémentation : revue visuelle de chaque écran et état listés dans le document de design.
- Tests d'interface limités aux parcours clés de la spec #13 (ajouter un aliment, ajouter une combinaison en un geste).
- Vérifications manuelles : contraste, portrait et paysage, réglage « Supprimer les animations », valeurs inconnues « ? ».
- Relecture croisée : aucune valeur chiffrée recopiée dans cet ADR, aucun personnage, logo ou son Nintendo.

## Références

- Spec : #13
- Issues : #1 à #11, #30
- Document de design : [design-ui.md](../design/design-ui.md)
- Glossaire : [GLOSSARY.md](../../GLOSSARY.md)
- Architecture : [ADR-0001](0001-architecture-hexagonale-legere.md)
- Interview de design du 2026-12-29 (manches 1 à 5)
