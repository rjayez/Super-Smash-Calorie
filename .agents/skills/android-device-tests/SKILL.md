---
name: android-device-tests
description: Lancer, déboguer et fiabiliser les tests instrumentés Android (Compose, Room) sur un vrai téléphone connecté en adb sans fil, en particulier via connectedDebugAndroidTest. Utiliser ce skill dès que l'utilisateur demande de lancer les tests instrumentés ou les tests sur le téléphone, de lancer connectedDebugAndroidTest, de dire ce qui passe ou échoue sur l'appareil, ou quand un test Compose échoue avec « No compose hierarchies found », que le téléphone se verrouille ou se met en veille, ou que adb perd la connexion ou le téléphone.
---

# Tests instrumentés sur téléphone

Les tests instrumentés d'un vrai téléphone échouent souvent pour une raison d'environnement, pas de code : écran verrouillé ou en veille, adb sans fil déconnecté, port changé après un redémarrage, écran qui s'éteint pendant la construction ou le passage. Ces échecs ressemblent à des échecs de test (« No compose hierarchies found in the app ») et font perdre du temps.

Ce skill rend le passage fiable : vérifier l'appareil avant de lancer, garder l'écran allumé pendant le passage, lire le rapport XML, et distinguer un problème d'environnement d'un vrai échec de test.

## Procédure

### 1. Vérifier le téléphone avant tout

Lancer la vérification :

```bash
bash .agents/skills/android-device-tests/scripts/preflight.sh
```

Codes de sortie : `0` prêt, `2` absent ou adb non prêt, `3` écran verrouillé ou en veille, `4` autorisation de débogage refusée.

Si le code n'est pas `0` :

- Ne pas lancer Gradle : le résultat serait un faux échec.
- Dire en quelques lignes à l'utilisateur ce qui bloque et ce qu'il doit faire, en reprenant les instructions de la section « Instructions à donner à l'utilisateur ».
- Attendre que l'utilisateur confirme. Ne pas essayer de saisir son code de verrouillage ni de contourner le verrouillage.

### 2. Lancer les tests avec le script

```bash
bash .agents/skills/android-device-tests/scripts/run-connected-tests.sh
```

Le script appelle `preflight.sh` (qui tente de reconnecter un téléphone hors ligne avec `adb reconnect offline`, puis avec `adb connect` sur le service découvert par `adb mdns services`), réveille l'écran si possible, refait la vérification, déconnecte un doublon du même téléphone vu à la fois en mDNS et en IP:port, allonge temporairement le délai de veille à 30 minutes, envoie une touche Maj inoffensive toutes les 15 s pendant tout le passage pour relancer le compte à rebours de veille (certains téléphones ignorent le nouveau délai tant qu'aucune activité utilisateur n'a eu lieu), lance `./gradlew :app:connectedDebugAndroidTest --console=plain`, arrête le maintien en vie, restaure le délai de veille d'origine à la fin, puis résume le rapport XML.

Règles d'exécution :

- Lancer le script en arrière-plan ou avec un délai large : un passage dure environ 2 minutes, plus la compilation.
- Ne pas couper le passage au bout de 30 secondes. Attendre la fin réelle ou le fichier de sortie.
- Ne pas filtrer la sortie avec `head` ou `tail` : il faut le code de sortie et le résumé.
- Passer les arguments Gradle en plus si besoin (par exemple `-Pandroid.testInstrumentationRunnerArguments.class=...`).
- `--no-keep-awake` désactive la modification temporaire du délai de veille.

### 3. Lire et rapporter le résultat

Le script affiche un résumé par test et le chemin du rapport. Le rapport XML est dans :

`app/build/outputs/androidTest-results/connected/debug/TEST-*.xml`

Le journal complet de Gradle est dans le fichier `connected-tests-*.log` affiché par le script (dossier temporaire du système).

Rapporter :

- le nombre de tests passés, échoués et ignorés par classe ;
- pour chaque échec, le message exact et le fichier de test avec la ligne ;
- ce qui n'a pas été vérifié.

Ne pas dire qu'un test passe sans l'avoir vu dans le rapport XML.

### 4. Trier l'échec avant de modifier le code

| Symptôme | Cause probable | Action |
|---|---|---|
| `No compose hierarchies found in the app` | Écran verrouillé ou en veille, ou dialogue système qui masque l'app | Vérifier l'état du téléphone avec `preflight.sh`, demander à l'utilisateur de déverrouiller, relancer. Ne pas modifier le code pour ça. |
| `Assert failed: The component is not displayed!` avec un texte introuvable | Attente du test différente du texte réel | Lire la chaîne dans `app/src/main/res/values/strings.xml`. Corriger l'attente du test si l'interface est correcte. |
| `device offline`, `Connection refused`, appareil disparu | Débogage sans fil coupé, port changé, Wi-Fi en veille | Relancer `preflight.sh`, qui tente `adb reconnect offline` et `adb connect` via mDNS. S'il reste hors ligne, demander à l'utilisateur de déverrouiller le téléphone et rouvrir Débogage sans fil (voir « Dépannage adb »). |
| `Failed to receive the UTP test results` alors que le résumé XML est entièrement vert | Résultat Gradle non récupéré, souvent parce que le téléphone est connecté deux fois (mDNS et IP:port) | `preflight.sh` déconnecte le doublon. Le script considère le passage réussi si le rapport XML ne montre aucun échec. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Signature ou version différente restée sur le téléphone | Demander avant de désinstaller l'app ou l'app de test. |
| `INSTALL_FAILED_USER_RESTRICTED` | Installation par USB/débogage bloquée par le téléphone | Demander à l'utilisateur d'autoriser l'installation via USB/débogage sans fil. |
| Test unitaire ou domain en échec | Vrai échec de code | Le corriger, puis relancer seulement ce test. |

Après une correction de test : recompiler avec `./gradlew :app:compileDebugAndroidTestKotlin`, puis relancer le passage complet sur le téléphone.

## Réglage du téléphone une fois pour toutes

À faire une seule fois sur le téléphone, puis vérifier de temps en temps :

1. **Rester éveillé** : Options pour les développeurs > « Rester éveillé » activé. L'écran reste allumé tant que le téléphone charge ; le brancher sur secteur ou USB pendant les tests.
2. **Délai de veille long** : Écran > Mise en veille après > 10 minutes (ou 30 minutes). Le script prolonge aussi le délai pendant le passage et le remet après.
3. **Wi-Fi actif pendant la veille** : Paramètres > Wi-Fi > Préférences Wi-Fi > « Wi-Fi activé pendant la veille » (le libellé peut varier : « Rester connecté au Wi-Fi en mode veille »). Activé, le débogage sans fil ne tombe plus quand l'écran s'éteint.
4. **Débogage sans fil** : Options pour les développeurs > « Débogage sans fil » activé.
5. **Port adb après un redémarrage** : le port change à chaque redémarrage (et parfois quand le débogage sans fil est désactivé). Sur le PC, `adb mdns services` donne l'adresse et le port actuels du service `_adb-tls-connect._tcp.`, puis `adb connect <IP>:<PORT>`. Sinon, ouvrir « Débogage sans fil » sur le téléphone : l'adresse IP et le port sont affichés. Si `adb devices` affiche `unauthorized`, accepter la demande « Autoriser le débogage » sur le téléphone.

## Instructions à donner à l'utilisateur

Quand le téléphone n'est pas prêt, envoyer une version courte et actionnable de cette liste :

1. Déverrouiller le téléphone avec son code et laisser l'écran allumé.
2. Garder le même Wi-Fi que le PC et le débogage sans fil activé (Options pour les développeurs > Débogage sans fil).
3. Éviter le verrouillage pendant les tests :
   - activer « Rester éveillé » dans Options pour les développeurs et brancher le téléphone (secteur ou USB), ou
   - mettre le délai de veille à 10 minutes ou plus. Le script de test prolonge aussi le délai à 30 minutes pendant le passage et rétablit la valeur d'origine après.
4. Accepter la demande « Autoriser le débogage » si elle apparaît.
5. Ne pas toucher au téléphone pendant le passage : les tests Compose pilotent l'écran et un verrouillage ou un appui peut casser le test. Le script envoie lui-même une touche inoffensive pour maintenir l'écran allumé.
6. Si le téléphone se déconnecte (hors ligne ou disparu), le déverrouiller, vérifier que le Wi-Fi est actif et que Débogage sans fil est toujours coché. Le script tente de se reconnecter seul ; sinon rouvrir Débogage sans fil et redonner l'adresse IP et le port.
7. Si le téléphone a redémarré ou si le débogage sans fil a été désactivé : rouvrir Débogage sans fil, noter l'adresse IP et le port affichés, et les donner à l'agent (le port change).

## Dépannage adb

- **Vérifier la connexion** : `adb devices -l` doit afficher une ligne terminée par `device`. `offline` ou `unauthorized` ne sont pas prêts.
- **Téléphone absent** : vérifier le Wi-Fi, puis `adb mdns services` pour retrouver le service `_adb-tls-connect._tcp`. Reconnecter avec `adb connect <IP>:<PORT>`.
- **Appairage perdu** (ordinateur inconnu, réinitialisation du débogage sans fil) : sur le téléphone, « Associer l'appareil avec un code », puis `adb pair <IP>:<PORT_CODE>` et enfin `adb connect <IP>:<PORT>`. Le code d'appairage est distinct du port de connexion.
- **Plusieurs téléphones** : définir `ANDROID_SERIAL=<numéro>` pour toute la session.
- **adb introuvable ou version différente** : utiliser le `adb` de `platform-tools` du SDK Android (`$ANDROID_HOME/platform-tools` ou `C:\Users\<nom>\AppData\Local\Android\Sdk\platform-tools`), pas un autre `adb` installé à part.
- **Redémarrer le serveur adb** en dernier recours : `adb kill-server` puis `adb start-server`. Cela coupe les connexions sans fil existantes : il faut ensuite reconnecter avec `adb connect <IP>:<PORT>` et parfois réappairer.
- **Éviter les veilles USB/écran** : « Rester éveillé » dans les options pour les développeurs, téléphone branché, délai de veille long. Le script gère le cas du délai de veille sans modifier les réglages persistants.
- **Windows / Git Bash** : utiliser les chemins avec `/`, pas de `\`. Les noms de fichiers de rapport contiennent des espaces (`TEST-Fairphone 6 - 17-_app-.xml`) : toujours mettre les chemins entre guillemets.
- **Autorisation de débogage refusée** : `adb devices` affiche `unauthorized`. L'utilisateur doit accepter la boîte de dialogue sur le téléphone, puis `adb reconnect`.

## Limites

- adb ne peut pas saisir un code PIN, un schéma ou un mot de passe. Si le téléphone est verrouillé par un code, seul l'utilisateur peut le déverrouiller.
- `wm dismiss-keyguard` ne retire le verrouillage que s'il n'y a pas de code. Le script l'utilise seulement pour réveiller un écran déjà autorisé.
- Le script `run-connected-tests.sh` modifie le délai de veille (`screen_off_timeout`) pendant le passage et le rétablit à la fin. Si le processus est tué brutalement avant la restauration, remettre la valeur d'origine ou 120000 avec `adb shell settings put system screen_off_timeout <ms>`.
- Les scripts sont écrits pour Git Bash (Linux/macOS/Windows) et demandent `bash`, `adb` et `python` (ou `python3`).
