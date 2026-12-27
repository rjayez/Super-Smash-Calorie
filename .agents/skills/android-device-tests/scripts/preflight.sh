#!/usr/bin/env bash
# Vérifie que le téléphone est prêt pour les tests instrumentés.
# Tente aussi de reconnecter un téléphone absent ou hors ligne via adb sans fil.
# Codes de sortie : 0 prêt, 2 adb absent ou téléphone non connecté/prêt,
# 3 écran verrouillé ou en veille, 4 autorisation de débogage refusée.
set -u

info() { printf '%s\n' "$*"; }

if ! command -v adb >/dev/null 2>&1; then
  info "adb est introuvable dans le PATH."
  info "Ajouter le dossier platform-tools du SDK Android au PATH, puis relancer."
  exit 2
fi

online_serials() { adb devices | awk 'NR>1 && $2 == "device" {print $1}'; }
other_serials() { adb devices | awk 'NR>1 && $2 != "" && $2 ~ /^[a-z]+$/ {print $1 " (" $2 ")"}'; }

# Reconnexion automatique si aucun téléphone n'est en ligne.
if [ -z "${ANDROID_SERIAL:-}" ] && [ -z "$(online_serials)" ]; then
  if adb devices | awk 'NR>1 && $2 == "offline" {found=1} END {exit !found}'; then
    info "Téléphone hors ligne : tentative de reconnexion adb..."
    adb reconnect offline >/dev/null 2>&1 || true
    sleep 2
  fi
  if [ -z "$(online_serials)" ]; then
    mapfile -t services < <(adb mdns services 2>/dev/null | awk '$2 == "_adb-tls-connect._tcp." {print $3}')
    if [ "${#services[@]}" -gt 0 ]; then
      info "Téléphone absent : tentative de connexion au débogage sans fil découvert..."
      for svc in "${services[@]}"; do
        [ -n "$svc" ] || continue
        timeout 10 adb connect "$svc" >/dev/null 2>&1 || true
      done
      sleep 2
    fi
  fi
fi

# Choisir le téléphone.
if [ -n "${ANDROID_SERIAL:-}" ]; then
  serial="$ANDROID_SERIAL"
  state=$(adb -s "$serial" get-state 2>/dev/null | tr -d '\r')
  if [ "$state" != "device" ]; then
    if [ "$state" = "unauthorized" ]; then
      info "Téléphone $serial non autorisé : accepter la demande « Autoriser le débogage » sur le téléphone, puis relancer."
      exit 4
    fi
    info "Téléphone $serial non prêt (état : ${state:-absent})."
    info "Vérifier le Wi-Fi et le débogage sans fil, puis reconnecter avec adb connect <IP>:<PORT>."
    exit 2
  fi
else
  mapfile -t online < <(online_serials)
  if [ "${#online[@]}" -eq 0 ]; then
    info "Aucun téléphone connecté en adb."
    others=$(other_serials | tr '\n' ' ')
    if [ -n "$others" ]; then
      info "Appareils visibles mais pas prêts : $others"
      case "$others" in
        *unauthorized*)
          info "Accepter la demande « Autoriser le débogage » sur le téléphone, puis relancer."
          exit 4
          ;;
        *offline*)
          info "Appareil hors ligne : vérifier que le téléphone est déverrouillé, que le Wi-Fi est actif et que le débogage sans fil est toujours activé."
          info "Réessayer adb reconnect offline, puis adb connect <IP>:<PORT>."
          exit 2
          ;;
      esac
    fi
    info "À faire sur le téléphone :"
    info "  1. Même Wi-Fi que le PC, écran allumé et déverrouillé."
    info "  2. Options pour les développeurs > Débogage sans fil activé."
    info "  3. Donner à l'agent l'adresse IP et le port affichés, ou exécuter : adb connect <IP>:<PORT>"
    info "  4. Si le PC n'est pas appairé : associer avec un code, puis adb pair <IP>:<PORT_CODE>."
    exit 2
  fi
  if [ "${#online[@]}" -gt 1 ]; then
    # Un même téléphone peut apparaître deux fois (série mDNS et adresse IP:port).
    # Gradle/UTP se perd alors dans les résultats : on garde une seule connexion.
    first_sn=$(adb -s "${online[0]}" shell getprop ro.serialno 2>/dev/null | tr -d '\r[:space:]')
    same_device=1
    for s in "${online[@]:1}"; do
      sn=$(adb -s "$s" shell getprop ro.serialno 2>/dev/null | tr -d '\r[:space:]')
      if [ -z "$first_sn" ] || [ "$sn" != "$first_sn" ]; then
        same_device=0
        break
      fi
    done
    if [ "$same_device" -ne 1 ]; then
      info "Plusieurs téléphones connectés : définir ANDROID_SERIAL sur l'un d'eux (${online[*]})."
      exit 2
    fi
    keep=""
    for s in "${online[@]}"; do
      case "$s" in
        adb-*_adb-tls-connect._tcp.) keep="$s"; break ;;
      esac
    done
    [ -n "$keep" ] || keep="${online[0]}"
    for s in "${online[@]}"; do
      if [ "$s" != "$keep" ]; then
        info "Même téléphone connecté deux fois : déconnexion du doublon $s."
        adb disconnect "$s" >/dev/null 2>&1 || true
      fi
    done
    sleep 1
    online=("$keep")
  fi
  serial="${online[0]}"
fi

export ANDROID_SERIAL="$serial"
adb_cmd() { adb -s "$serial" "$@"; }

boot=$(adb_cmd shell getprop sys.boot_completed 2>/dev/null | tr -d '\r[:space:]')
if [ "$boot" != "1" ]; then
  info "Le téléphone $serial n'a pas fini de démarrer (sys.boot_completed=${boot:-vide}). Attendre et relancer."
  exit 2
fi

wake=$(adb_cmd shell dumpsys power 2>/dev/null | grep -m1 'mWakefulness=' | sed -E 's/.*mWakefulness=([A-Za-z]+).*/\1/' | tr -d '\r[:space:]')
dreaming=$(adb_cmd shell dumpsys window 2>/dev/null | grep -m1 'mDreamingLockscreen=' | sed -E 's/.*mDreamingLockscreen=([a-z]+).*/\1/' | tr -d '\r[:space:]')
locked=$(adb_cmd shell dumpsys trust 2>/dev/null | grep -m1 'trustState=' | sed -E 's/.*deviceLocked=([0-9]+).*/\1/' | tr -d '\r[:space:]')

problems=()
if [ "$wake" != "Awake" ]; then
  problems+=("Écran en veille ou éteint (mWakefulness=${wake:-inconnu}).")
fi
if [ "$dreaming" = "true" ] || [ "$locked" = "1" ]; then
  problems+=("Écran verrouillé (deviceLocked=${locked:-inconnu}).")
fi

if [ "${#problems[@]}" -gt 0 ]; then
  info "Le téléphone $serial n'est pas prêt pour les tests :"
  for p in "${problems[@]}"; do info "  - $p"; done
  info "À faire : déverrouiller le téléphone avec le code, garder l'écran allumé, puis relancer les tests."
  info "Pour éviter que l'écran se reverrouille : activer « Rester éveillé » (Options pour les développeurs) et brancher le téléphone, ou régler le délai de veille sur 10 minutes."
  exit 3
fi

model=$(adb_cmd shell getprop ro.product.model 2>/dev/null | tr -d '\r')
release=$(adb_cmd shell getprop ro.build.version.release 2>/dev/null | tr -d '\r')
level=$(adb_cmd shell dumpsys battery 2>/dev/null | grep -m1 'level:' | sed -E 's/.*level: ([0-9]+).*/\1/' | tr -d '\r[:space:]')
info "Téléphone prêt : ${model:-?} - Android ${release:-?} (série $serial, batterie ${level:-?} %)."
exit 0
