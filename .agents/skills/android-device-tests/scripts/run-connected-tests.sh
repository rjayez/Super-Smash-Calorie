#!/usr/bin/env bash
# Lance les tests instrumentés sur le téléphone connecté, garde l'écran allumé
# le temps du passage, puis résume le rapport XML.
#
# Usage : run-connected-tests.sh [--no-keep-awake] [arguments Gradle...]
set -u

script_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
repo_root=$(cd "$script_dir/../../../.." && pwd)

keep_awake=1
gradle_args=()
for arg in "$@"; do
  case "$arg" in
    --no-keep-awake) keep_awake=0 ;;
    *) gradle_args+=("$arg") ;;
  esac
done

if ! command -v adb >/dev/null 2>&1; then
  echo "adb est introuvable dans le PATH."
  exit 2
fi

discover_serial() {
  if [ -n "${ANDROID_SERIAL:-}" ]; then
    printf '%s\n' "$ANDROID_SERIAL"
  else
    adb devices | awk 'NR>1 && $2 == "device" {print $1; exit}'
  fi
}

# Première vérification (et reconnexion éventuelle via preflight.sh).
preflight_out=$(bash "$script_dir/preflight.sh" 2>&1)
preflight_status=$?

# Si le téléphone est seulement en veille, tenter de le réveiller et revérifier.
if [ "$preflight_status" -eq 3 ]; then
  serial=$(discover_serial)
  if [ -n "$serial" ]; then
    adb -s "$serial" shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1 || true
    adb -s "$serial" shell wm dismiss-keyguard >/dev/null 2>&1 || true
    sleep 1
    preflight_out=$(bash "$script_dir/preflight.sh" 2>&1)
    preflight_status=$?
  fi
fi

echo "$preflight_out"
if [ "$preflight_status" -ne 0 ]; then
  exit "$preflight_status"
fi

serial=$(discover_serial)
if [ -z "$serial" ]; then
  echo "Aucun téléphone en ligne après la vérification."
  exit 2
fi

orig_timeout=""
keepalive_pid=""

restore_timeout() {
  if [ -n "$orig_timeout" ]; then
    adb -s "$serial" shell settings put system screen_off_timeout "$orig_timeout" >/dev/null 2>&1 || true
    echo "Délai de veille restauré à ${orig_timeout} ms."
  fi
}

stop_keepalive() {
  if [ -n "$keepalive_pid" ]; then
    kill "$keepalive_pid" 2>/dev/null || true
    wait "$keepalive_pid" 2>/dev/null || true
    keepalive_pid=""
  fi
}

cleanup() {
  stop_keepalive
  restore_timeout
}
trap cleanup EXIT
trap 'exit 130' INT TERM

if [ "$keep_awake" -eq 1 ]; then
  orig_timeout=$(adb -s "$serial" shell settings get system screen_off_timeout 2>/dev/null | tr -d '\r\n')
  case "$orig_timeout" in
    ''|*[!0-9]*) orig_timeout="" ;;
  esac
  if [ -n "$orig_timeout" ]; then
    adb -s "$serial" shell settings put system screen_off_timeout 1800000 >/dev/null 2>&1 || true
    echo "Délai de veille réglé à 1800000 ms pour le passage (valeur d'origine : ${orig_timeout} ms)."
  else
    echo "Délai de veille d'origine illisible : il ne sera pas modifié."
  fi

  # Certains téléphones ignorent le nouveau délai tant qu'aucune activité
  # utilisateur n'a eu lieu : un petit appui de touche inoffensif (Maj) toutes
  # les 15 s relance le compte à rebours de veille pendant toute l'installation
  # et le passage des tests. Les tests Compose ne sont pas perturbés.
  (
    while true; do
      adb -s "$serial" shell "input keyevent KEYCODE_SHIFT_LEFT" >/dev/null 2>&1 || true
      sleep 15
    done
  ) &
  keepalive_pid=$!
  echo "Écran maintenu allumé pendant le passage."
fi

timestamp=$(date +%Y%m%d-%H%M%S)
log="${TMPDIR:-/tmp}/connected-tests-${timestamp}.log"

cd "$repo_root" || exit 2
echo "Lancement de ./gradlew :app:connectedDebugAndroidTest --console=plain ..."
./gradlew :app:connectedDebugAndroidTest --console=plain ${gradle_args[@]+"${gradle_args[@]}"} >"$log" 2>&1
gradle_status=$?

echo "Journal Gradle : $log"
if [ "$gradle_status" -ne 0 ]; then
  echo "Gradle a échoué (code $gradle_status). Fin du journal :"
  tail -n 25 "$log"
fi

# Arrêter le maintien en vie avant de rendre la main.
stop_keepalive

python_cmd=""
if command -v python >/dev/null 2>&1; then
  python_cmd="python"
elif command -v python3 >/dev/null 2>&1; then
  python_cmd="python3"
fi

summary_status=0
if [ -n "$python_cmd" ]; then
  "$python_cmd" "$script_dir/summarize-results.py" "$repo_root/app/build/outputs/androidTest-results/connected/debug"
  summary_status=$?
else
  echo "python introuvable : lire le rapport XML dans app/build/outputs/androidTest-results/connected/debug."
  summary_status=2
fi

if [ "$gradle_status" -ne 0 ]; then
  if [ "$summary_status" -eq 0 ] && grep -q "Failed to receive the UTP test results" "$log"; then
    echo "Gradle n'a pas pu récupérer les résultats (UTP), mais le rapport XML montre que tous les tests passent : passage considéré comme réussi."
    exit 0
  fi
  exit "$gradle_status"
fi
exit "$summary_status"
