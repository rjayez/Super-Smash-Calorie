# Glossaire

Vocabulaire du domaine de Super-Smash-Calorie. Les termes viennent de la spec #13 et de l'[ADR-0001](docs/adr/0001-architecture-hexagonale-legere.md). Ils s'utilisent tels quels dans le code, les issues et les specs. Dans les identifiants du domaine, ils s'écrivent en français, sans accents (voir **Langue** dans [AGENTS.md](AGENTS.md)).

## Aliment

Un aliment ou un produit de la base locale. Chaque aliment a :

- un identifiant stable ;
- une **source** : Ciqual ou Open Food Facts ;
- un nom ;
- une marque et un code-barres pour les produits emballés ;
- une catégorie ;
- des valeurs pour 100 g : kcal, protéines, glucides, lipides.

Une valeur nutritionnelle peut être **inconnue** (nulle). Elle s'affiche « ? » et n'est jamais remplacée par 0. Les valeurs sont celles des sources, sans recalcul.

## Créneau

L'un des quatre moments de la journée : petit-déjeuner, déjeuner, dîner, collation. Chaque entrée appartient à un seul créneau. L'écran du jour montre le total et les entrées de chaque créneau.

## Journée

Une date locale du téléphone, de minuit à minuit. Elle regroupe les entrées d'un jour. La version 1 affiche seulement la journée en cours.

## Entrée

Un aliment ou une portion de recette, avec une quantité, enregistré dans un créneau d'une journée. Une entrée fige les valeurs nutritionnelles au moment de l'ajout (instantané) : une mise à jour de la base d'aliments ne change pas les jours passés. Une entrée se modifie et se supprime.

Calcul : kcal et macros = valeur pour 100 g x grammes / 100. Une valeur inconnue n'est pas additionnée.

## Unité

Une quantité d'aliment s'exprime en grammes (g), ou en centilitres (cl) pour un aliment liquide.

- Un aliment est **liquide** ou non selon sa catégorie dans la base d'aliments (boissons, eaux, laits, huiles, etc.).
- 1 cl = 10 g. Les valeurs nutritionnelles restent calculées à partir des valeurs pour 100 g.
- Une entrée garde l'unité choisie à l'ajout. La modification de quantité se fait dans cette même unité.
- Les portions, combinaisons et recettes restent en grammes.

## Portion

Une quantité d'aliment ou de recette proposée à la saisie :

- **portion par défaut** : proposée selon la catégorie d'aliment (ex. 1 bol de pâtes = 250 g), modifiable avant validation ;
- **portion personnelle** : nom et grammes enregistrés par l'utilisateur pour un aliment. Elle remplace la portion par défaut pour cet aliment ;
- pour une **recette**, une portion s'exprime en grammes ou en parts. Une part vaut poids cuit / nombre de parts.

La table des portions par défaut vit dans le module `:domain`.

Une portion personnelle dont l'aliment a disparu de la base livrée est conservée sans effet : elle reste dans la base utilisateur, n'est pas affichée, et redevient active si un aliment de même identifiant revient dans une version ultérieure.

## Combinaison

Un repas sauvegardé composé d'un nom et de lignes (aliment, grammes). Exemple : petit-déjeuner habituel avec pain, beurre et café. L'ajout rapide crée une entrée par ligne dans le créneau choisi. Supprimer une combinaison ne change pas les entrées déjà saisies.

## Recette

Un plat maison : un nom, des ingrédients (aliments avec une quantité en grammes), le poids total du plat cuit et un nombre de parts.

- Valeurs pour 100 g du plat cuit = somme des apports des ingrédients / poids cuit x 100.
- 1 part = poids cuit / nombre de parts.
- Une portion de recette s'ajoute à un créneau en grammes ou en parts.
- Une recette se modifie et se supprime. Supprimer une recette ne change pas les entrées déjà saisies.

## Pesée

Une mesure du poids de l'utilisateur : une date et un poids en kg. Une pesée hebdomadaire est recommandée.

- L'historique des pesées est conservé dans la base utilisateur et affiché, avec la courbe de poids.
- **Tendance** : pente de la droite de régression linéaire des pesées, en kg par semaine, calculée sur les 21 derniers jours (aujourd'hui inclus) à la date passée en paramètre. Avec moins de 3 pesées dans la fenêtre, il n'y a pas de tendance.

## Écart

Le nombre de kcal retiré chaque jour à la dépense pour obtenir l'objectif calorique. Il est stocké dans le profil.

- Écart initial : 250 kcal par jour, soit environ 0,25 kg par semaine.
- Quand une proposition d'ajustement est acceptée, l'écart change de 100 kcal.
- L'écart ne change jamais sans l'accord de l'utilisateur.

## Proposition d'ajustement

Une proposition de modifier l'Écart de 100 kcal, calculée à partir de la **tendance** des 21 derniers jours :

- perte trop lente (tendance supérieure ou égale à 0 kg par semaine) : Écart augmenté de 100 kcal, soit un objectif 100 kcal plus bas ;
- perte trop rapide (tendance inférieure à −0,5 kg par semaine, soit une perte de plus de 0,5 kg par semaine) : Écart diminué de 100 kcal, soit un objectif 100 kcal plus haut ;
- entre les deux, aucune proposition.

Le Plancher s'applique toujours : avec un objectif déjà au Plancher, aucune baisse n'est proposée, et aucune proposition n'est faite si l'objectif ne change pas. Sans tendance, il n'y a pas de proposition. L'utilisateur accepte ou refuse ; après une réponse, aucune nouvelle proposition n'est faite avant la prochaine Pesée ajoutée. L'Écart ne change jamais sans l'accord de l'utilisateur.

## Plancher

La limite basse de l'objectif calorique, pour éviter un objectif trop bas :

- 1 200 kcal par jour pour une femme ;
- 1 500 kcal par jour pour un homme.

Objectif calorique = maximum entre (dépense - écart) et le plancher. Le plancher s'applique aussi aux propositions d'ajustement. C'est une valeur courante de prudence, pas une valeur ANSES.

## Profil

Les données de l'utilisateur qui servent au calcul de l'objectif calorique : sexe, âge (années), taille (cm), poids actuel (kg), niveau d'activité et Écart courant. Un seul Profil est enregistré dans la base utilisateur.

## Niveau d'activité

L'un des cinq coefficients d'activité appliqués au métabolisme de repos : sédentaire (1,2), légère (1,375), modérée (1,55), active (1,725), très active (1,9).

## Métabolisme de repos

Énergie brûlée au repos, selon la formule de Mifflin-St Jeor : homme = 10 × poids + 6,25 × taille − 5 × âge + 5 ; femme = même formule − 161 (poids en kg, taille en cm, âge en années).

## Dépense

Énergie dépensée par jour : métabolisme de repos × coefficient d'activité.

## Objectif calorique

Calories à consommer par jour : maximum entre (dépense − Écart) et le Plancher, arrondi à l'unité.

## Reste

Calories encore disponibles dans la journée : objectif calorique moins calories consommées. Il peut être négatif quand le consommé dépasse l'objectif. Il est inconnu quand le consommé est inconnu. Un reste négatif s'affiche en ambre avec le mot « Dépassement ».

## Objectifs de macros

Quantité quotidienne visée de protéines, lipides et glucides, en grammes, arrondie à l'unité :

- protéines : 1,2 g par kg de poids actuel ;
- lipides : 37,5 % des calories de l'objectif, en grammes (kcal / 9) ;
- glucides : le reste des calories de l'objectif, en grammes (kcal / 4, comme les protéines).

Garde-fou : si les protéines dépassent 20 % des calories ou si les glucides tombent sous 40 %, les protéines sont plafonnées à 20 % de l'objectif, puis lipides et glucides sont recalculés.

## Code-barres inconnu

Un code-barres absent de la base d'aliments livrée, rencontré par un scan ou une saisie manuelle. Chaque code-barres inconnu est enregistré une fois dans la base utilisateur du téléphone avec la date de dernière rencontre, sans appel réseau. L'écran « Produit absent de la base » ne change pas. La liste est exportée dans un fichier JSON du dossier de l'application pour être récupérée lors de la mise à jour de la base livrée, puis vérifiée dans l'export Open Food Facts : complet, incomplet (écarté par le filtre) ou absent.
