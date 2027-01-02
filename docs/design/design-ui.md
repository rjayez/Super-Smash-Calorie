# Design UI — Super-Smash-Calorie

Référence de l'interface de la version 1 : principes, jetons, composants, écrans et états. Ce document applique les décisions de l'[ADR-0002 : Identité visuelle et ergonomie](../adr/0002-identite-visuelle-et-ergonomie.md). Le périmètre et les règles métier restent dans la spec #13 et les issues #1 à #11. Les termes du domaine viennent du [glossaire](../../GLOSSARY.md).

L'inspiration vient de Super Smash Bros. Ultimate (couleurs, formes, typographie) et de Yazio et PlateLens (ergonomie). Rien n'est copié du jeu : aucun personnage, logo, icône ni son.

Les valeurs chiffrées de ce document sont la référence pour le thème Compose. L'ADR fixe le pourquoi.

## 1. Principes

1. **Une couleur dominante par écran.** Chaque écran prend l'accent de sa section : cyan pour le Jour et l'ajout, vert pour Repas, orange pour Recettes, violet pour Profil. L'écran d'ajout suit son onglet actif.
2. **Le rouge est une action, jamais une décoration.** Seul le « + » est rouge. Jamais une erreur, une suppression, un accent.
3. **Le pouce d'abord.** Les actions principales sont en bas, dans la zone du pouce. Les fiches montent du bas. Le retour est en haut à gauche.
4. **Un coup d'œil suffit.** Le reste est le plus gros chiffre de l'application. La hiérarchie est stable d'un écran à l'autre.
5. **Rien de caché.** Le reste négatif reste visible, en ambre. Une valeur inconnue s'affiche « ? » et n'est jamais comptée.
6. **Le mouvement sert l'action.** 150 à 250 ms, rien de décoratif. Le réglage « Supprimer les animations » rend tout immédiat.
7. **Les mots de la spec.** « Créneau », « Entrée », « Pesée », « Écart ». Aucun vocabulaire de jeu.
8. **Lisible et accessible.** Cibles tactiles d'au moins 48 dp, contraste texte/fond vérifié, libellés TalkBack en français pour chaque icône d'action.

## 2. Jetons

### 2.1 Couleurs de base

| Rôle | Valeur | Emploi |
|---|---|---|
| Fond | `#101217` | Fond de tous les écrans. |
| Surface | `#1A1D25` | Cartes, fiches montantes, boîtes, champs. |
| Surface haute | `#252A35` | Raccourcis non sélectionnés, bandeau de message, piste des barres, bouton désactivé. |
| Bordure | `#353C4A` | Contour des champs et des boutons secondaires, séparateurs. |
| Texte | `#F5F7FB` | Textes principaux. |
| Texte secondaire | `#A9B2C3` | Dates, sources, unités, textes d'aide. |
| Texte « ? » et désactivé | `#8C95A6` | Valeurs inconnues, onglet inactif, bouton désactivé. |
| Rouge action | `#DC2F3C` | Le « + » seulement, avec signe `#FFFFFF`. |
| Texte sur accent | `#101217` | Texte et icônes posés sur une couleur de section. |
| Voile | `#101217` à 60 % | Fond derrière une fiche montante ou une boîte. |

### 2.2 Couleurs de section

| Section | Accent | Emploi |
|---|---|---|
| Jour et ajout | `#38BDF8` cyan | Jour, écran d'ajout sur l'onglet Aliments, scan, créneaux. |
| Repas | `#3DDC97` vert | Onglet Repas, combinaisons, onglet Repas de l'ajout et ses éditeurs. |
| Recettes | `#FB923C` orange | Onglet Recettes, recettes, onglet Recettes de l'ajout et ses éditeurs. |
| Profil | `#A78BFA` violet | Profil, poids, proposition d'ajustement, onboarding, préparation. |

Règles :

- Un écran a un seul accent : celui de sa section.
- L'écran d'ajout suit son onglet actif : Aliments cyan, Repas vert, Recettes orange.
- La préparation et l'onboarding (« Ton profil », « Ton objectif ») prennent le violet.
- L'onglet inactif est en `#8C95A6`.
- Les cartes de créneau sont neutres : surface, filet et accents cyan.

### 2.3 Couleurs de données

| Donnée | Couleur |
|---|---|
| Protéines | `#4F8CFF` bleu |
| Glucides | `#FDE047` jaune |
| Lipides | `#FF6FA8` rose |
| Dépassement et erreurs | `#FFB020` ambre |

Règles :

- Une macro est toujours accompagnée de son nom (« Protéines », « Glucides », « Lipides »).
- L'ambre signale le dépassement de l'objectif et toutes les erreurs. Le rouge n'est jamais une erreur.
- Une valeur inconnue s'affiche « ? » en `#8C95A6` et n'entre pas dans les totaux.

### 2.4 Typographie

Familles :

- **Barlow Condensed** ExtraBold Italique (SIL OFL 1.1) : titres, bandeaux, onglets actifs, titres de cartes, grands chiffres. Toujours en capitales penchées.
- **Roboto** : texte courant, champs, listes, boutons, messages.

| Rôle | Famille | Taille | Emploi |
|---|---|---|---|
| Reste du Jour | Barlow | 64 sp | Le reste en kcal. |
| Grand chiffre | Barlow | 48 sp | Objectif de « Ton objectif », carte « Objectif ». |
| Titre d'écran | Barlow | 30 sp | Bandeaux de titre. |
| Chiffre de carte | Barlow | 24 sp | Total d'un créneau, kcal d'une carte. |
| Titre de carte | Barlow | 20 sp | Nom d'un créneau, titre d'une section. |
| Corps | Roboto | 16 sp | Noms d'aliments, champs, boutons, texte courant. |
| Secondaire | Roboto | 14 sp | Dates, sources, unités, aide, bandeau. |
| Légende | Roboto | 12 sp | Mention Ciqual, pourcentages secondaires. |

Les textes visibles réutilisent les chaînes françaises existantes (`strings.xml`) quand elles existent. Tutoiement, termes du glossaire, aucun vocabulaire de jeu.

### 2.5 Formes, tailles et espacements

- **Angle** : 12° pour tous les parallélogrammes (bandeau de titre, onglet actif, raccourcis, bascule, cadre du scan).
- **Cartes** : coins 12 dp, sans ombre, filet de 2 dp sur le bord gauche dans l'accent de la section, rembourrage 16 dp.
- **Écran** : marge 16 dp. Espacements sur une grille de 4 dp : 4, 8, 12, 16, 24, 32 dp.
- **Champs** : coins 12 dp, fond surface, hauteur 52 dp, contour 1 dp `#353C4A`. Focus : contour 2 dp accent. Erreur : contour 2 dp ambre. Clavier numérique pour les nombres ; virgule décimale française.
- **Boutons** : coins 12 dp, hauteur 52 dp, largeur pleine dans la zone du pouce.
  - Principal : fond accent de l'écran, texte `#101217`.
  - Secondaire : fond transparent, contour 1 dp `#353C4A`, texte `#F5F7FB`.
  - Texte : sans contour, texte accent ou secondaire.
  - Désactivé : fond `#252A35`, texte `#8C95A6`, sans animation.
- **Raccourcis penchés** : hauteur 40 dp, contour 1 dp, fond `#252A35`, texte `#A9B2C3`. Sélectionné : fond accent, texte `#101217`.
- **Barres** : jauge calorique 12 dp, barres de macros 10 dp, bouts coupés à 12°, piste `#252A35`.
- **« + »** : central rond de 56 dp, rouge, signe blanc épais. Sur une carte de créneau : rond de 32 dp, rouge (cible tactile 48 dp).
- **Icônes** : Material Symbols pleines, 24 dp, teintées avec la couleur du texte ou de l'accent.
- **Fiche montante** : fond surface, coins supérieurs 16 dp, sans ombre, voile `#101217` à 60 %. En paysage : centrée, largeur maximale 560 dp.
- **Boîtes et popup** : fond surface, coins 16 dp, largeur maximale 560 dp, centrées.
- **Bandeau de message** : fond `#252A35`, coins 8 dp, rembourrage 12 × 16 dp, texte 14 sp, action dans l'accent.
- **Cibles tactiles** : au moins 48 dp, même quand l'élément visuel est plus petit.

### 2.6 Mouvement

- Durée : 150 à 250 ms, avec une courbe qui part et finit doucement.
- Fiche montante : elle monte du bas.
- Jauge et barres de macros : elles poussent jusqu'à leur nouvelle valeur.
- Validation : le « + » et le bouton « Ajouter » grossissent de 1 à 1,08 puis reviennent à 1.
- Ajout et suppression : vibration légère.
- Aucun son.
- Réglage Android « Supprimer les animations » actif : aucune animation, aucun grossissement ; les changements sont immédiats.

## 3. Composants

### 3.1 Bandeau de titre

- Titre en Barlow, capitales penchées, sur un parallélogramme incliné à 12° : fond accent, texte `#101217`.
- Jour : « Aujourd'hui », la date en Roboto 14 sp `#A9B2C3` juste à côté, et l'icône scan à droite. Repas : « Repas ». Recettes : « Recettes ». Profil : « Profil ».
- Écran secondaire : flèche retour à gauche (cible 48 dp), puis titre.
- L'icône scan du Jour ouvre le scanner.

### 3.2 Barre d'onglets

- Fixée en bas, fond surface, filet supérieur 1 dp `#353C4A`, hauteur 64 dp plus la zone système.
- Cinq positions : Jour, Repas, « + » central, Recettes, Profil.
- Onglet actif : plaque parallélogramme 12° dans l'accent, icône et libellé en `#101217`. Inactif : icône et libellé en `#8C95A6`.
- « + » central : rond rouge 56 dp, signe blanc épais. Il ouvre l'écran d'ajout.
- Pastille violette `#A78BFA` sur l'icône Profil quand une proposition d'ajustement attend après « Plus tard ».
- Masquée sur la préparation, l'onboarding, l'écran d'ajout, le scan et les éditeurs plein écran.

### 3.3 Carte

- Surface, coins 12 dp, filet 2 dp à gauche dans l'accent (ou cyan pour les créneaux du Jour), rembourrage 16 dp.
- État appuyé : fond `#252A35` le temps de l'appui.
- Une carte peut être dépliée ou repliée (créneaux du Jour).

### 3.4 Boutons

- Principal : voir 2.5. Emplois : « Ajouter », « Enregistrer », « Continuer », « Voir mon Jour », « Ajouter une pesée », « Nouvelle combinaison », « Nouvelle recette », « Accepter », « Réessayer », « Annuler » dans une confirmation, « Valider » pour une saisie de code.
- Secondaire (contour clair) : « Annuler » hors confirmation, « Refuser », « Supprimer », « Modifier », « Saisir le code », « Ajouter un aliment », « Ajouter un ingrédient », « Supprimer la combinaison », « Supprimer la recette ».
- Texte : « Plus tard », « Enregistrer ma portion », « Voir le Jour » dans le bandeau, actions discrètes.
- Disposition : en bas de l'écran ou de la fiche, dans la zone du pouce. Deux boutons de même taille sont sur une même ligne (« Accepter » et « Refuser »).
- Aucun bouton rouge autre que le « + ».

### 3.5 Champs

- Libellé au-dessus, en Roboto 14 sp `#A9B2C3`.
- Champ : fond surface, contour 1 dp, texte 16 sp.
- Erreur : contour 2 dp ambre, message sous le champ en 14 sp ambre avec une petite icône d'alerte. L'erreur reste sous le champ concerné.
- Types : texte, nombre entier (âge, parts, grammes), nombre décimal (poids en kg, une décimale), code-barres (chiffres), date (ouvre le sélecteur Material 3 en français, thème sombre).
- Le sélecteur de date d'une pesée : aujourd'hui par défaut, dates passées permises, dates futures grisées et refusées.

### 3.6 Raccourcis penchés

- Utilisés pour : les portions, le créneau, la bascule « En parts / En grammes », le choix d'activité.
- Un seul choix à la fois par groupe. Le choix courant est présélectionné.
- Portion : « 1 bol · 250 g ». Créneau : « Petit-déjeuner ». Activité : 5 raccourcis pleine largeur empilés (Sédentaire, Légère, Modérée, Active, Très active).
- Pour les recettes : bascule « En parts » / « En grammes » ; les raccourcis changent avec l'unité.

### 3.7 Fiche montante

- Monte du bas de l'écran, sur un voile. En paysage : centrée, largeur maximale 560 dp.
- Elle se ferme par le retour ou un toucher à côté, sans enregistrer.
- Elle défile quand le clavier réduit la place. Le bouton principal reste ancré en bas de la fiche, au-dessus du clavier.
- Contenu type : nom de l'aliment ou de la recette (Barlow 20 sp), raccourcis de portion, champ quantité, aperçu kcal et macros, raccourcis de créneau (quand il y en a), bouton principal, bouton secondaire « Supprimer » s'il s'agit d'une Entrée.

### 3.8 Bandeau de message

- Message court et action éventuelle. Position : au-dessus de la barre d'onglets, ou à 16 dp du bas sur un écran plein.
- Après un ajout : « Ajouté au Déjeuner · Voir le Jour » pendant 4 secondes. L'action « Voir le Jour » ramène à l'onglet Jour.
- Après une suppression : message de confirmation pendant 3 secondes, sans action.

### 3.9 Boîtes de confirmation

- Centrées, fond surface, coins 16 dp. Titre en Barlow 20 sp (« Supprimer cette entrée ? », « Supprimer cette combinaison ? », « Supprimer cette recette ? », « Supprimer cette pesée ? », « Supprimer cette portion ? »), nom de l'élément en Roboto 16 sp.
- Pour une combinaison ou une recette, phrase en plus : « Les entrées déjà ajoutées au jour ne changent pas. »
- Boutons : « Annuler » principal (accent de l'écran), « Supprimer » secondaire à contour clair avec icône corbeille, jamais rouge. Même taille.
- Fermée par « Annuler », le retour ou un toucher à côté : rien n'est supprimé.

### 3.10 Popup de proposition d'ajustement

- Centrée, accent violet. S'affiche au lancement de l'application, une fois par lancement, tant que la proposition attend une réponse.
- Contenu : cause (« Ta perte est plus lente que prévu » ou « Ta perte est plus rapide que prévu »), nouvel écart (« 100 kcal de moins par jour » ou « 100 kcal de plus par jour »), l'objectif actuel → le nouvel objectif en Barlow 24 sp, et les boutons « Accepter » (principal violet), « Refuser » (secondaire) et « Plus tard » (texte).
- « Plus tard », le retour ou un toucher à côté ferment la popup sans décider. La proposition reste en attente : la popup revient au lancement suivant ; en attendant, une carte violette s'affiche en haut du Profil et une pastille violette sur l'onglet Profil. La carte reprend le contenu et les boutons « Accepter » et « Refuser », de même taille.
- « Accepter » ou « Refuser » ferment la popup et la carte, et retirent la pastille.
- Refus : l'objectif ne change pas et aucune nouvelle proposition n'apparaît avant la prochaine pesée ajoutée. Acceptation : l'écart change de 100 kcal et l'objectif est recalculé avec le plancher (règle du domaine). Jamais de changement sans accord.

### 3.11 Jauge et barres de macros

- Jauge : piste surface haute, remplissage cyan sur consommé / objectif, plafonné à 100 %. État de dépassement : remplissage ambre.
- Chaque barre de macro : nom coloré, « consommé / objectif g » et pourcentage. Remplissage dans la couleur de la macro, plafonné à 100 % ; le pourcentage peut dépasser 100 %. Valeur inconnue : « ? », non comptée.
- Barres épaisses à bouts coupés en biais ; elles poussent à l'ouverture et après un changement.

### 3.12 Courbe de poids

- Fenêtre de 21 jours. Ligne et points violets sur la surface de la carte. Dates en légende et kg en texte secondaire.
- Avec au moins 3 pesées : chiffre de tendance en kg par semaine.
- Avec 1 ou 2 pesées : les points, sans chiffre, et le texte « Au moins 3 pesées sur 21 jours pour voir la tendance ».
- Sans pesée : seulement « Ajouter une pesée ».

### 3.13 Lignes de liste

- Résultat d'aliment : nom en 16 sp, source en 14 sp `#A9B2C3` (et la marque pour un produit Open Food Facts), kcal pour 100 g à droite. Toucher : ouvre la fiche.
- Entrée du Jour : nom ; en secondaire quantité et macros (ou « ? ») ; kcal à droite. Toucher : ouvre la fiche de modification.
- Pesée : date (« 29 déc. 2026 ») et poids (« 72,4 kg »). Toucher : ouvre la fiche de la pesée.
- Ligne d'éditeur (combinaison, recette) : aliment, grammes, kcal, corbeille neutre à droite (cible 48 dp).

### 3.14 Pastille

- Rond violet `#A78BFA` de 8 dp sur l'icône de l'onglet Profil. Visible seulement quand une proposition attend une réponse après « Plus tard ».

## 4. Écrans et états

### 4.1 Préparation

- Premier lancement seulement. Fond sombre, accent violet.
- Nom de l'app en Barlow capitales penchées, barre de progression penchée (violet sur surface haute), texte « Préparation de la base d'aliments… ».
- Échec : message existant « La préparation a échoué. Relance l'application. » en ambre et bouton « Réessayer » (principal violet).
- Succès : onboarding au premier lancement, puis Jour.

### 4.2 Onboarding

**« Ton profil »**

- Plein écran, accent violet, sans barre d'onglets. Titre « Ton profil ».
- Sexe : « Femme » et « Homme », deux raccourcis penchés côte à côte, un seul choix.
- Champs : âge (ans), taille (cm), poids (kg, une décimale), au clavier numérique.
- Activité : 5 raccourcis visibles (Sédentaire, Légère, Modérée, Active, Très active), un seul choix.
- Bornes : âge 18 à 100, taille 100 à 250 cm, poids 30 à 300 kg. Champs obligatoires. Erreur en ambre sous le champ ; validation au toucher de « Continuer » ou à la sortie du champ.
- « Continuer » principal en bas.
- Le poids saisi crée la première pesée, datée du jour.

**« Ton objectif »**

- Plein écran, accent violet. Titre « Ton objectif ».
- Objectif en très gros chiffre Barlow (48 sp) avec « kcal par jour » ; dessous : dépense, écart de −250 kcal, plancher appliqué ou non, objectifs des 3 macros avec leurs couleurs et noms.
- « Voir mon Jour » principal en bas. Flèche retour : revient à « Ton profil » prérempli pour corriger.

### 4.3 Jour

- Accent cyan. Bandeau : « Aujourd'hui » penché, date grise (« lundi 29 décembre »), scan à droite.
- **Bloc 1** :
  - Libellé « Reste », nombre en Barlow 64 sp, unité « kcal ».
  - Dessous : « Consommé X kcal · Objectif Y kcal ».
  - Jauge.
  - Dépassement : reste négatif affiché en ambre avec le signe « − », mot « Dépassement » en Barlow 20 sp ambre, jauge ambre.
  - Valeurs inconnues : « ? », jamais comptées.
- **Bloc 2** : 3 barres de macros (Protéines, Glucides, Lipides) dans l'ordre des macros, avec consommé, objectif et pourcentage.
- **Bloc 3** : 4 cartes de créneau, dans l'ordre du domaine : Petit-déjeuner, Déjeuner, Dîner, Collation.
  - Chaque carte : nom du créneau, total kcal, bouton « + » rond rouge ; dépliée par défaut.
  - Dépliée : la liste des Entrées ; en bas, le total des 3 macros du créneau. Si aucune Entrée : « Aucune entrée » et le « + ».
  - Un toucher sur l'en-tête replie ou déplie la carte. Le repli n'est pas mémorisé : à la réouverture, toutes les cartes sont dépliées.
  - Le « + » de la carte ouvre l'écran d'ajout avec le créneau de la carte présélectionné. Le « + » central ouvre l'écran d'ajout avec le créneau de l'heure présélectionné.
  - Toucher une Entrée : ouvre la fiche de modification.
- Bas de l'écran : mention Ciqual « Anses. 2025. Ciqual French food composition table » en Roboto 12 sp `#A9B2C3` centrée.
- Jour vide : reste = objectif, consommé 0, cartes vides.

### 4.4 Écran d'ajout

- Plein écran, sans barre d'onglets. Flèche retour en haut à gauche : ramène au Jour.
- En-tête : champ de recherche « Rechercher un aliment », focalisé avec le clavier ouvert à l'ouverture en portrait, sans focus ni clavier en paysage ; icône scan à droite du champ. Sur l'onglet Aliments seulement.
- Sous l'en-tête : 3 onglets penchés, Aliments, Repas, Recettes. L'accent de l'écran suit l'onglet actif (cyan, vert, orange).
- Changer d'onglet efface la recherche. Les onglets Repas et Recettes ferment le clavier et montrent les mêmes cartes, le même tri, les mêmes actions et les mêmes états vides que les onglets Repas et Recettes de la barre du bas : carte → fiche avec le créneau présélectionné (règle de 4.5) ; « Nouvelle combinaison » ou « Nouvelle recette » et crayon → éditeur ; retour à l'écran d'ajout après enregistrement.
- Onglet Aliments, champ vide :
  - « Récents » : les 5 derniers aliments distincts ajoutés.
  - « Fréquents » : les 5 aliments les plus ajoutés sur 30 jours, hors aliments déjà dans Récents.
  - Chaque ligne : nom, source, kcal pour 100 g.
  - Sans historique : un état vide centré dans la zone libre sous le champ. De haut en bas : un badge penché à 12° (fond surface, contour 2 dp cyan) avec l'icône scan cyan ; le titre « Ajoute un aliment » en Barlow 24 sp capitales penchées, couleur texte ; la phrase « Cherche un aliment ou scanne un code-barres » en Roboto 14 sp `#A9B2C3` ; un bouton secondaire « Scanner un code-barres » avec l'icône scan, largeur pleine, qui ouvre le scanner (même parcours que l'icône du champ). Clavier ouvert en portrait, l'état vide se centre dans la place au-dessus du clavier et reste lisible en entier. En paysage, la hauteur libre sous le champ est plus courte que le bloc : le bloc défile sous le champ, clavier fermé comme clavier ouvert, pour que chaque élément reste atteignable.
- Recherche en cours : résultats triés (Ciqual avant Open Food Facts, puis pertinence), ligne nom, source, marque si produit, kcal pour 100 g. Aucun résultat : « Aucun aliment trouvé ».
- Toucher un aliment : fiche d'ajout d'aliment.
- Après « Ajouter » : la fiche se ferme, la recherche s'efface, on reste sur l'écran d'ajout. Bandeau « Ajouté au Déjeuner · Voir le Jour » (4 s), créneau conservé pour l'ajout suivant.
- Après la fermeture de la fiche (ajout ou annulation), le champ reprend le focus et le clavier en portrait, comme à l'ouverture.
- Le créneau choisi dans une fiche reste celui des fiches suivantes de la session, jusqu'à ce que tu le changes.

### 4.5 Fiches d'ajout et de modification

**Fiche d'ajout d'aliment**

- Montante. Titre : nom de l'aliment.
- Raccourcis de portion : ceux de la catégorie, ou la portion personnelle si elle existe (« Mon bol de pâtes · 280 g »). Un toucher remplit le champ des grammes.
- Champ grammes (clavier numérique), prérempli avec la portion présélectionnée.
- Aperçu recalculé à chaque frappe : kcal et 3 macros (couleurs et noms ; « ? » si inconnu).
- Sous le champ : « Enregistrer ma portion » (bouton texte discret).
- Créneau : 4 raccourcis penchés. Présélection :
  - depuis le « + » central : selon l'heure (5h–11h Petit-déjeuner, 11h–15h Déjeuner, 15h–18h30 Collation, 18h30–5h Dîner ; à 18h30 pile : Dîner) ;
  - depuis le « + » d'une carte : le créneau de la carte ;
  - sinon : le dernier créneau choisi dans la session.
  Toujours modifiable.
- Erreur de quantité : ambre sous le champ ; rien n'est ajouté.
- « Ajouter » principal (accent de l'écran) ancré en bas. Vibration légère et grossissement à la validation.

**Enregistrer une portion personnelle**

- Boîte : nom (champ texte, prérempli avec le nom de la portion par défaut, ex. « Mon bol de pâtes »), grammes en cours rappelés, « Enregistrer » principal, « Annuler » secondaire.
- La portion personnelle remplace les raccourcis par défaut de cet aliment et devient le raccourci présélectionné aux ajouts suivants.
- Un crayon sur le raccourci personnel (cible 48 dp) ouvre la même boîte pour renommer ou changer les grammes ; la boîte contient aussi « Supprimer » (secondaire neutre) avec confirmation.
- Absent de la fiche de modification d'une Entrée et des fiches de ligne d'éditeur.

**Fiche de modification d'une Entrée**

- Montante. Titre : nom de l'aliment (ou de la recette).
- Mêmes raccourcis de portion, mêmes grammes préremplis, même aperçu.
- Créneau : 4 raccourcis avec le créneau de l'Entrée présélectionné ; modifiable.
- « Enregistrer » principal : enregistre la quantité et le créneau ; l'Entrée change de carte si le créneau change.
- Bouton secondaire « Supprimer » (contour clair, icône corbeille), jamais rouge : ouvre la confirmation.
- Pas de « Enregistrer ma portion ».

**Fiche d'une ligne de combinaison ou d'ingrédient de recette**

- Même fiche que l'ajout d'aliment (raccourcis de portion, portion personnelle comprise, grammes, aperçu), sans créneau ni onglets.
- « Ajouter » principal (vert pour une combinaison, orange pour une recette) : met la ligne dans la liste de l'éditeur.
- Pour une ligne existante : « Enregistrer » principal, même fiche.
- Une corbeille neutre sur chaque ligne de l'éditeur retire la ligne sans confirmation.

**Recherche simplifiée (éditeurs)**

- Plein écran : flèche retour, champ de recherche actif, résultats ; pas d'onglets, pas de créneau.
- Toucher un résultat : fiche de ligne.

### 4.6 Scan

- Points d'entrée : icône scan de l'en-tête du Jour ; icône à droite du champ de l'écran d'ajout.
- Scanner plein écran : aperçu caméra, cadre de visée penché à 12° en cyan centré, croix de fermeture en haut à gauche, bouton « Saisir le code » en bas.
- Depuis le Jour, l'écran d'ajout s'ouvre derrière le scanner ; depuis l'écran d'ajout, le scanner s'ouvre par-dessus.
- Saisie manuelle : écran « Saisir le code », champ numérique, « Valider » principal ; même suite qu'un scan.
- Produit trouvé : la fiche d'ajout monte avec le produit, le créneau présélectionné (règle de 4.5) et les raccourcis de portion.
- Produit absent : « Produit absent de la base », texte « L'app ne cherche pas en ligne », « Réessayer » principal cyan et « Saisir le code » secondaire. Aucun appel réseau.
- Accès caméra refusé : message qui explique, « Saisir le code » et un lien vers les réglages Android. La saisie manuelle reste possible.
- Fermer le scanner : revient à l'écran d'en dessous (Jour ou Ajout).

### 4.7 Repas

- Accent vert. Bandeau : « Repas ».
- Liste des combinaisons en cartes : nom, nombre d'aliments, kcal totales, filet vert. Tri : dernière utilisation d'abord, puis ordre alphabétique. Un crayon (cible 48 dp) par carte ouvre l'éditeur.
- Toucher une carte : fiche montante de la combinaison : lignes (aliment, grammes, kcal), créneau présélectionné (règle de 4.5), « Ajouter » principal vert. Un geste ajoute une Entrée par ligne dans le créneau choisi.
- Bouton « Nouvelle combinaison » principal vert en bas. État vide : « Aucune combinaison » et le bouton.
- **Éditeur** (plein écran, sans barre d'onglets) :
  - Flèche retour, titre « Nouvelle combinaison » ou « Modifier la combinaison ».
  - Champ Nom.
  - Lignes : aliment, grammes, kcal ; toucher une ligne ouvre la fiche de ligne ; corbeille neutre à droite.
  - Bouton secondaire « Ajouter un aliment » → recherche simplifiée.
  - Total kcal et macros (couleurs et noms) recalculé.
  - « Enregistrer » principal vert en bas. Erreurs : nom vide, aucune ligne, quantité invalide, en ambre sous le champ concerné.
  - En édition seulement : « Supprimer la combinaison » secondaire neutre en bas du contenu → confirmation. Supprimer ne change pas les Entrées déjà ajoutées.
  - Après « Enregistrer » : retour à l'écran d'origine (onglet Repas ou écran d'ajout), liste à jour.
  - Après suppression : retour à l'écran d'origine, bandeau 3 s.

### 4.8 Recettes

- Accent orange. Bandeau : « Recettes ».
- Liste des recettes en cartes : nom, kcal pour 100 g, poids cuit (g), nombre de parts, filet orange. Même tri et mêmes actions que Repas (« Nouvelle recette », crayon). État vide : « Aucune recette » et le bouton.
- **Fiche montante d'une recette** :
  - Titre : nom de la recette.
  - Bascule penchée « En parts / En grammes » (orange sélectionné).
  - En parts : raccourcis « ½ part », « 1 part », « 2 parts » ; 1 part présélectionnée ; le champ affiche un nombre de parts.
  - En grammes : raccourcis « 100 g », « 150 g », « 200 g » ; le champ est prérempli avec le poids d'une part.
  - Aperçu kcal et macros recalculé ; créneau présélectionné (règle de 4.5) ; « Ajouter » principal orange.
- **Éditeur** (plein écran) :
  - Flèche retour, titre « Nouvelle recette » ou « Modifier la recette ».
  - Champ Nom.
  - Ingrédients : aliment, grammes, kcal ; toucher une ligne ouvre la fiche de ligne ; corbeille neutre.
  - Bouton secondaire « Ajouter un ingrédient » → recherche simplifiée.
  - Champs « Poids cuit (g) » et « Nombre de parts » (entier).
  - Aperçu calculé : valeurs pour 100 g et pour 1 part (kcal et macros).
  - « Enregistrer » principal orange en bas ; erreurs en ambre (nom, aucun ingrédient, poids cuit, nombre de parts).
  - En édition : « Supprimer la recette » secondaire neutre en bas → confirmation ; ne change pas les Entrées déjà ajoutées.
  - Retour à l'écran d'origine après enregistrement ou suppression, liste à jour.

### 4.9 Profil

- Accent violet. Bandeau : « Profil ». Un seul écran défilant, sans sous-onglets. Ordre :
1. **Proposition en attente** (seulement après « Plus tard », voir 3.10) : carte violette avec cause, nouvel écart, objectif actuel → nouvel objectif, « Accepter » et « Refuser » de même taille.
2. **Carte « Objectif »** : titre ; objectif en Barlow 48 sp (« 2 120 kcal par jour ») ; dépense ; écart (« −250 kcal par jour ») ; plancher (appliqué ou non, avec sa valeur) ; objectifs des 3 macros (couleurs, noms). Se met à jour après une pesée ou une acceptation.
3. **Carte « Mon profil »** : sexe, âge, taille, poids actuel, activité ; bouton secondaire « Modifier » → formulaire « Ton profil » prérempli (même écran que 4.2, avec flèche retour et « Enregistrer »). Modifier le poids crée ou remplace la pesée du jour. Retour au Profil.
4. **Carte « Poids »** : courbe 21 jours (3.12), tendance (kg par semaine) ou message d'attente, bouton « Ajouter une pesée » (principal violet), historique du plus récent au plus ancien (lignes date + poids, toucher → fiche de la pesée).
- **Fiche « Ajouter une pesée » / modification** :
  - Montante. Titre « Ajouter une pesée ».
  - Champ poids (kg, une décimale, clavier numérique).
  - Champ date : ouvre le sélecteur Material 3 en français ; aujourd'hui par défaut ; dates passées permises ; dates futures grisées et refusées.
  - « Enregistrer » principal violet. Erreurs (poids obligatoire ou hors bornes de 30 à 300 kg, date future) en ambre.
  - En modification : bouton secondaire « Supprimer » neutre → confirmation.
- La pesée la plus récente devient le poids actuel ; les objectifs sont recalculés. Sans pesée : la carte « Poids » montre seulement « Ajouter une pesée ».

### 4.10 Suppressions

| Élément | Depuis | Boîte | Après |
|---|---|---|---|
| Entrée | Fiche de modification | « Supprimer cette entrée ? » et le nom | Bandeau 3 s, Jour à jour |
| Combinaison | Bas de l'éditeur | « Supprimer cette combinaison ? », le nom, « Les entrées déjà ajoutées au jour ne changent pas. » | Bandeau 3 s, retour à l'écran d'origine |
| Recette | Bas de l'éditeur | « Supprimer cette recette ? », le nom, « Les entrées déjà ajoutées au jour ne changent pas. » | Bandeau 3 s, retour à l'écran d'origine |
| Pesée | Fiche de la pesée | « Supprimer cette pesée ? » et la date | Bandeau 3 s, objectifs recalculés |
| Portion personnelle | Crayon du raccourci | « Supprimer cette portion ? » et le nom | Bandeau 3 s, raccourcis par défaut revenus |

- Jamais de suppression immédiate d'un élément enregistré. « Annuler » est le bouton principal ; « Supprimer » est secondaire, à contour clair, jamais rouge.
- Retour ou toucher à côté : rien n'est supprimé.

### 4.11 Paysage

- La barre d'onglets et le « + » central restent en bas.
- Barre d'onglets compacte : icônes seules, sans libellé visible, hauteur 48 dp plus la zone système, « + » central 48 dp. Le nom de chaque onglet reste lu par TalkBack.
- Jour : deux colonnes. À gauche : reste, consommé / objectif, jauge et 3 barres de macros. À droite : les 4 cartes de créneau. Chaque colonne défile si besoin.
- Repas et Recettes : cartes en grille de deux colonnes.
- Écran d'ajout, formulaires, Profil, onboarding : une colonne centrée, largeur maximale 600 dp.
- Fiches montantes : centrées, largeur maximale 560 dp, montent du bas.
- Scanner : plein écran, cadre de visée centré.
- Popup et boîtes de confirmation : centrées, largeur maximale 560 dp.
- Le contenu s'élargit mais garde les mêmes marges et les mêmes composants.

## 5. Contrôle

- Aucun rouge en dehors du « + ».
- Chaque écran a un seul accent (sauf l'écran d'ajout, qui suit son onglet).
- Toute valeur inconnue affiche « ? » et n'est pas comptée.
- Toute suppression d'un élément enregistré demande confirmation, avec un bouton neutre jamais rouge.
- À l'implémentation : une prévisualisation Compose par écran et par état de ce document.
