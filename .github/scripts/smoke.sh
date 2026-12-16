#!/usr/bin/env bash
# Smoke test sur émulateur de l'APK release (minifié par R8, comme l'AAB envoyé sur Google Play).
# Parcours complet, rotation, thème sombre, puis monkey. Échoue au moindre plantage ou ANR.
# Usage : smoke.sh <api-level>   (APK attendu dans release-apk/app-release.apk)
set -u
API="${1:?niveau API manquant}"
PKG=tp.destroy.neo.cevab
APK="${APK:-release-apk/app-release.apk}"
OUT="smoke-out/api$API"
mkdir -p "$OUT"
FAIL=0

log()  { echo "[api$API] $*" | tee -a "$OUT/steps.txt"; }
ko()   { log "ÉCHEC : $*"; FAIL=1; }
shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null || true; }
dump() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb exec-out cat /sdcard/ui.xml 2>/dev/null; }
# Activité au premier plan (la sortie de dumpsys varie selon la version d'Android).
focused() {
  adb shell dumpsys activity activities 2>/dev/null | grep -E "mResumedActivity|topResumedActivity|ResumedActivity:" | grep -q "$PKG" \
  || adb shell dumpsys window 2>/dev/null | grep -E "mCurrentFocus|mFocusedApp" | grep -q "$PKG"
}

# Touche la tuile dont la description d'accessibilité correspond (ex. « Answer A »).
tap_desc() {
  local xml b
  xml=$(dump)
  b=$(echo "$xml" | tr '>' '\n' | grep -E "content-desc=\"$1\"" | head -1 \
      | grep -oE 'bounds="\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]"')
  if [ -z "$b" ]; then echo "$xml" > "$OUT/ui-introuvable.xml"; return 1; fi
  # shellcheck disable=SC2046  # découpage voulu : x1 y1 x2 y2
  set -- $(echo "$b" | grep -oE '[0-9]+')
  adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

log "Installation de $(basename "$APK")"
adb install -r "$APK" > "$OUT/install.txt" 2>&1 || { ko "installation impossible"; cat "$OUT/install.txt"; exit 1; }
adb logcat -c || true
# Bulle système « Viewing full screen / Got it » (affichée une seule fois par Android au premier plein écran) :
# on la marque comme déjà vue, sinon elle intercepte les touches simulées.
adb shell settings put secure immersive_mode_confirmations confirmed || true

log "1. Lancement"
adb shell am start -W -n "$PKG/.MainActivity" > "$OUT/start.txt" 2>&1
sleep 4; shot 01-accueil
focused && log "   appli au premier plan" || ko "l'appli n'est pas au premier plan après le lancement"

log "2. Choix de la réponse A"
if tap_desc "[^\"]* A"; then
  T0=$(date +%s); sleep 2; shot 02-compte-a-rebours
else
  ko "tuile A introuvable"; T0=$(date +%s)
fi

log "3. Retour système pendant le compte à rebours (doit être bloqué)"
adb shell input keyevent 4; sleep 1
focused && log "   retour bloqué, l'appli reste affichée" || ko "le retour a fermé l'appli pendant le compte à rebours"

log "4. Rotation en paysage puis retour en portrait"
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1; sleep 3; shot 03-paysage
adb shell settings put system user_rotation 0; sleep 3
focused || ko "l'appli a disparu après la rotation"

log "5. Fin du compte à rebours"
REST=$(( 33 - ($(date +%s) - T0) )); [ "$REST" -gt 0 ] && sleep "$REST"
shot 04-termine
dump > "$OUT/ui-termine.xml"
grep -qE '(text|content-desc)="(Back|Dönmek|Retour|Terug|Time is up|Süre doldu|Temps écoulé|De tijd is om)"' "$OUT/ui-termine.xml" \
  && log "   bouton de retour affiché" || ko "le bouton de retour n'apparaît pas après 30 s"

log "6. Retour à l'accueil"
adb shell input keyevent 4; sleep 2; shot 05-retour-accueil
dump | grep -qE 'content-desc="[^"]* A"' && log "   accueil affiché" || ko "l'accueil ne réapparaît pas après le retour"

if [ "$API" -ge 29 ]; then
  log "7. Thème sombre (recréation de l'activité) et réponse D"
  adb shell cmd uimode night yes; sleep 4; shot 06-sombre-accueil
  if tap_desc "[^\"]* D"; then sleep 2; shot 07-sombre-reponse-d; else ko "tuile D introuvable en thème sombre"; fi
  adb shell cmd uimode night no; sleep 3
  focused || ko "l'appli a disparu après le changement de thème"
fi

log "8. Monkey : 2500 événements aléatoires"
adb shell monkey -p "$PKG" --pct-syskeys 0 --pct-appswitch 0 --throttle 80 -s 42 -v 2500 > "$OUT/monkey.txt" 2>&1
if grep -qE "// CRASH|// NOT RESPONDING|Monkey aborted" "$OUT/monkey.txt"; then
  ko "monkey a provoqué un plantage ou un ANR"
else
  log "   $(grep -oE 'Events injected: [0-9]+' "$OUT/monkey.txt" | tail -1) sans plantage"
fi
sleep 2; shot 08-apres-monkey

adb logcat -d > "$OUT/logcat.txt" 2>/dev/null || true
grep -nE "FATAL EXCEPTION|ANR in $PKG" -A 30 "$OUT/logcat.txt" > "$OUT/crash.txt" || true
if [ -s "$OUT/crash.txt" ]; then ko "plantage dans le logcat (voir crash.txt)"; head -60 "$OUT/crash.txt"; else rm -f "$OUT/crash.txt"; fi

if [ "$FAIL" -eq 0 ]; then log "RÉSULTAT : OK"; echo OK > "$OUT/result"; else log "RÉSULTAT : ÉCHEC"; echo ECHEC > "$OUT/result"; fi
exit "$FAIL"
