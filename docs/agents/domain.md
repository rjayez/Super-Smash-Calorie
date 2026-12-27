# Docs du domaine

Comment les skills d'ingénierie consomment la documentation du domaine de ce dépôt quand ils explorent le code.

## Avant d'explorer, lire

- **`GLOSSARY.md`** à la racine du dépôt, ou
- **`GLOSSARY-MAP.md`** à la racine du dépôt s'il existe : il pointe vers un `GLOSSARY.md` par contexte. Lire chacun de ceux qui concernent le sujet.
- **`docs/adr/`** : lire les ADR qui touchent la zone à modifier. Dans les dépôts multi-contextes, vérifier aussi `src/<context>/docs/adr/` pour les décisions propres au contexte.

Si l'un de ces fichiers n'existe pas, **continuer sans rien signaler**. Ne pas signaler son absence et ne pas proposer de le créer. Le skill `/domain-modeling` (atteint par `/grill-with-docs` et `/improve-codebase-architecture`) les crée au fur et à mesure, quand des termes ou des décisions sont réellement tranchés.

## Structure des fichiers

Dépôt à contexte unique (la plupart des dépôts) :

```
/
├── GLOSSARY.md
├── docs/adr/
│   ├── 0001-event-sourced-orders.md
│   └── 0002-postgres-for-write-model.md
└── src/
```

Dépôt multi-contextes (présence de `GLOSSARY-MAP.md` à la racine) :

```
/
├── GLOSSARY-MAP.md
├── docs/adr/                          ← décisions à l'échelle du système
└── src/
    ├── ordering/
    │   ├── GLOSSARY.md
    │   └── docs/adr/                  ← décisions propres au contexte
    └── billing/
        ├── GLOSSARY.md
        └── docs/adr/
```

## Utiliser le vocabulaire du glossaire

Quand une sortie nomme un concept du domaine (dans un titre d'issue, une proposition de refactor, une hypothèse, un nom de test), utiliser le terme tel que défini dans `GLOSSARY.md`. Ne pas dériver vers des synonymes que le glossaire évite explicitement. Dans les identifiants du domaine (types, fonctions, propriétés, ports), garder le terme français du glossaire sans accents ; les identifiants techniques de `:app` et les autres identifiants du code restent en anglais, et les commentaires sont en français (voir `AGENTS.md`).

Si le concept nécessaire n'est pas encore dans le glossaire, c'est un signal : soit c'est un langage que le projet n'utilise pas (reconsidérer), soit il y a un vrai manque (le noter pour `/domain-modeling`).

## Signaler les conflits avec les ADR

Si une sortie contredit un ADR existant, le signaler explicitement au lieu de l'écraser discrètement :

> _Contredit l'ADR-0007 (commandes event-sourced), mais cela vaut la peine de le rouvrir parce que…_
