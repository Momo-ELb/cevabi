#!/usr/bin/env bash
# Tests E2E instrumentés sur l'émulateur déjà démarré par android-emulator-runner.
# Un seul script (le runner exécute chaque ligne de « script: » dans un shell séparé) : le code de sortie
# de Gradle est conservé après la récupération du logcat.
# Usage : e2e.sh <api-level>
set -u
API="${1:?niveau API manquant}"
OUT="app/build/outputs/e2e-logs"
mkdir -p "$OUT"

# Bulle système « Viewing full screen » : marquée comme déjà vue, sinon elle intercepte les touches.
adb shell settings put secure immersive_mode_confirmations confirmed || true
adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb logcat -c || true

status=0
./gradlew --no-daemon connectedDebugAndroidTest || status=$?

adb logcat -d > "$OUT/logcat-api$API.txt" 2>/dev/null || true
# Lignes du lanceur de tests (début / fin / échec de chaque test) et plantages éventuels, lisibles dans le journal.
echo "::group::TestRunner (logcat)"
grep -aE "TestRunner|FATAL EXCEPTION|Process crashed" "$OUT/logcat-api$API.txt" | cut -c1-400 | head -200 || true
echo "::endgroup::"
echo "::group::Fichiers de résultats"
ls -R app/build/outputs/androidTest-results app/build/reports/androidTests 2>/dev/null | head -60 || true
echo "::endgroup::"
exit "$status"
