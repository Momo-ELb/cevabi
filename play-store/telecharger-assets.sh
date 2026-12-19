#!/usr/bin/env bash
# Doğru Şık — rassemble sur ton ordinateur tout ce qu'il faut glisser dans la Play Console :
# l'AAB signé et son mapping R8 (branche « builds »), l'icône, la bannière, les captures téléphone et tablettes
# (branche « screenshots », prises par les tests), et les textes de la fiche par langue (fastlane/metadata/android).
#   bash play-store/telecharger-assets.sh            # → ~/DogruSik-play/
# Il faut git et GitHub CLI connecté (`gh auth login`), ou simplement git si le dépôt est public.
set -euo pipefail
REPO="https://github.com/Momo-ELb/cevabi.git"
OUT="${DOGRUSIK_PLAY_DIR:-$HOME/DogruSik-play}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$OUT/captures-telephone" "$OUT/captures-tablette-7" "$OUT/captures-tablette-10" "$OUT/fiche"

git clone -q --depth 1 --branch builds "$REPO" "$TMP/builds"
cp "$TMP"/builds/*-release.aab "$OUT/" && cp "$TMP"/builds/*-mapping.txt "$OUT/" 2>/dev/null || true
git clone -q --depth 1 --branch screenshots "$REPO" "$TMP/shots"
# Formats acceptés par Play (côté long ≤ 2 × côté court) : petit téléphone 720×1280, tablettes 1600×2560 / 2560×1600.
i=1; for f in petit-telephone-1-accueil petit-telephone-2-reponse-18s petit-telephone-3-temps-ecoule petit-telephone-4-reponse-D; do cp "$TMP/shots/$f.png" "$OUT/captures-telephone/$i-$f.png"; i=$((i+1)); done
i=1; for f in tablette-portrait-1-accueil tablette-portrait-2-reponse-18s tablette-portrait-3-temps-ecoule; do cp "$TMP/shots/$f.png" "$OUT/captures-tablette-7/$i-$f.png"; i=$((i+1)); done
i=1; for f in tablette-paysage-1-accueil tablette-paysage-2-reponse-18s tablette-paysage-3-temps-ecoule tablette-paysage-sombre-1-accueil; do cp "$TMP/shots/$f.png" "$OUT/captures-tablette-10/$i-$f.png"; i=$((i+1)); done
git clone -q --depth 1 "$REPO" "$TMP/main"
cp "$TMP/main/play-store/icon-512.png" "$TMP/main/play-store/feature-graphic-1024x500.png" "$OUT/"
cp -r "$TMP/main/fastlane/metadata/android/." "$OUT/fiche/"
cp "$TMP/main/play-store/play-console.md" "$OUT/"

echo "Prêt dans $OUT :"
ls -1 "$OUT"
AAB="$(ls "$OUT"/*-release.aab | head -1)"
if keytool -printcert -jarfile "$AAB" >/dev/null 2>&1; then
  echo; echo "AAB signé par :"; keytool -printcert -jarfile "$AAB" | grep -E "Owner|Propriétaire|SHA256"
else
  echo; echo "ATTENTION : l'AAB n'est pas signé (secrets UPLOAD_* absents). Lance d'abord play-store/cle-upload.sh."
fi
