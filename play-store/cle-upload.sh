#!/usr/bin/env bash
# Doğru Şık — clé d'importation Google Play, secrets GitHub et AAB signé, en une commande.
#
# À lancer sur ton ordinateur (Linux, macOS, ou Git Bash sous Windows) :
#   bash play-store/cle-upload.sh                      # nouvelle clé (après « réinitialisation de la clé d'importation »)
#   bash play-store/cle-upload.sh /chemin/cle-2018.jks # réutiliser la clé d'importation de 2018 si tu l'as encore
#
# Il faut : keytool (JDK, ou celui d'Android Studio, trouvé tout seul) et GitHub CLI connecté (`gh auth login`).
# Le script :
#   1. réutilise la clé donnée en argument (ou ~/DogruSik-cle-upload/dogru-sik-upload.p12 si elle existe), sinon
#      en crée une avec le mot de passe que tu tapes (il n'est écrit nulle part) et exporte son certificat
#      upload_certificate.pem : c'est ce fichier que demande la Play Console pour réinitialiser la clé d'importation
#      (Configuration › Intégrité de l'application › Signature des applications › Demander la réinitialisation) ;
#   2. enregistre les 4 secrets UPLOAD_* dans Momo-ELb/cevabi ;
#   3. relance le build de main, attend la fin et télécharge l'AAB signé à côté de la clé.
# Ensuite : glisser l'AAB dans la Play Console (voir play-store/play-console.md).
# Garde la clé et son mot de passe dans ton gestionnaire de mots de passe, jamais dans le dépôt.
set -euo pipefail

REPO="Momo-ELb/cevabi"
DIR="${DOGRUSIK_KEY_DIR:-$HOME/DogruSik-cle-upload}"
KS="${1:-$DIR/dogru-sik-upload.p12}"
ALIAS="${UPLOAD_KEY_ALIAS:-upload}"

say() { printf '\n\033[1m%s\033[0m\n' "$*"; }
die() { printf '\n\033[31mErreur : %s\033[0m\n' "$*" >&2; exit 1; }

# keytool : dans le PATH, sinon celui d'Android Studio.
KEYTOOL="$(command -v keytool || true)"
if [ -z "$KEYTOOL" ]; then
  for k in "/c/Program Files/Android/Android Studio/jbr/bin/keytool.exe" \
           "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/keytool" \
           "$HOME/android-studio/jbr/bin/keytool" "/opt/android-studio/jbr/bin/keytool" \
           "/snap/android-studio/current/jbr/bin/keytool"; do
    [ -x "$k" ] && KEYTOOL="$k" && break
  done
fi
[ -n "$KEYTOOL" ] || die "keytool introuvable : installe un JDK ou Android Studio."

if [ -z "${DOGRUSIK_SKIP_GH:-}" ]; then
  command -v gh >/dev/null || die "GitHub CLI (gh) introuvable : https://cli.github.com puis « gh auth login »."
  gh auth status >/dev/null 2>&1 || die "GitHub CLI n'est pas connecté : lance « gh auth login »."
fi

mkdir -p "$DIR"

# 1. Clé d'importation
if [ -f "$KS" ]; then
  say "1/3 — Clé existante : $KS"
  read -rsp "Mot de passe du keystore : " UPLOAD_PW; echo
  export UPLOAD_PW
  # Alias : celui donné (UPLOAD_KEY_ALIAS), sinon le seul alias du keystore.
  if ! "$KEYTOOL" -list -keystore "$KS" -storepass:env UPLOAD_PW -alias "$ALIAS" >/dev/null 2>&1; then
    ALIAS="$("$KEYTOOL" -list -keystore "$KS" -storepass:env UPLOAD_PW 2>/dev/null \
      | grep -E "PrivateKeyEntry|clé privée" | head -1 | cut -d, -f1)"
    [ -n "$ALIAS" ] || die "mot de passe refusé, ou aucune clé privée dans $KS (donne l'alias via UPLOAD_KEY_ALIAS=…)."
  fi
  echo "Alias : $ALIAS"
  "$KEYTOOL" -list -v -keystore "$KS" -storepass:env UPLOAD_PW -alias "$ALIAS" 2>/dev/null | grep -E "Propriétaire|Owner|SHA256:" || true
  echo "Pour la clé de 2018, l'empreinte attendue est SHA-256 B5:8A:BB:2B:48:A9:58:B4:E6:7C:B2:D7:93:B4:2F:6E:F4:C9:6B:F7:BF:A1:17:B3:16:4B:33:12:A8:11:76:FA."
else
  say "1/3 — Création d'une nouvelle clé d'importation : $KS"
  echo "Choisis un mot de passe solide (12 caractères ou plus) et garde-le dans ton gestionnaire de mots de passe."
  while :; do
    read -rsp "Mot de passe : " UPLOAD_PW; echo
    read -rsp "Encore une fois : " UPLOAD_PW2; echo
    [ "$UPLOAD_PW" = "$UPLOAD_PW2" ] && [ ${#UPLOAD_PW} -ge 12 ] && break
    echo "Les deux ne correspondent pas, ou moins de 12 caractères. Recommence."
  done
  unset UPLOAD_PW2
  export UPLOAD_PW
  "$KEYTOOL" -genkeypair -storetype PKCS12 -keystore "$KS" -alias "$ALIAS" \
    -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Mohamed Lb, O=DestroyTP, C=BE" \
    -storepass:env UPLOAD_PW -keypass:env UPLOAD_PW >/dev/null
  chmod 600 "$KS" 2>/dev/null || true
  "$KEYTOOL" -export -rfc -keystore "$KS" -alias "$ALIAS" -storepass:env UPLOAD_PW -file "$DIR/upload_certificate.pem" >/dev/null
  echo "Clé créée : $KS"
  echo "Certificat à envoyer à Google : $DIR/upload_certificate.pem"
  echo "  Play Console › Doğru Şık › Configuration › Intégrité de l'application › Signature des applications"
  echo "  › Demander la réinitialisation de la clé d'importation › joindre upload_certificate.pem."
  echo "  Google confirme par e-mail (jusqu'à 48 h) : l'AAB signé avec cette clé est accepté à partir de là."
fi

if [ -n "${DOGRUSIK_SKIP_GH:-}" ]; then
  unset UPLOAD_PW
  exit 0
fi

# 2. Secrets GitHub (lus sur l'entrée standard : rien ne passe dans la ligne de commande)
say "2/3 — Secrets GitHub de $REPO"
base64 < "$KS" | tr -d '\n\r' | gh secret set UPLOAD_KEYSTORE_BASE64 -R "$REPO"
printf '%s' "$UPLOAD_PW" | gh secret set UPLOAD_STORE_PASSWORD -R "$REPO"
printf '%s' "$UPLOAD_PW" | gh secret set UPLOAD_KEY_PASSWORD -R "$REPO"
printf '%s' "$ALIAS"     | gh secret set UPLOAD_KEY_ALIAS -R "$REPO"
unset UPLOAD_PW
gh secret list -R "$REPO" | grep UPLOAD_ || true

# 3. Build de main avec la clé, puis téléchargement de l'AAB signé
say "3/3 — Build de main (environ 10 minutes)"
BEFORE="$(gh run list -R "$REPO" -w build.yml -b main -L 1 --json databaseId -q '.[0].databaseId' 2>/dev/null || true)"
gh workflow run build.yml -R "$REPO" --ref main
RUN=""
for _ in $(seq 1 30); do
  sleep 5
  RUN="$(gh run list -R "$REPO" -w build.yml -b main -L 1 --json databaseId -q '.[0].databaseId')"
  [ -n "$RUN" ] && [ "$RUN" != "$BEFORE" ] && break
done
[ -n "$RUN" ] && [ "$RUN" != "$BEFORE" ] || die "le build n'a pas démarré : regarde l'onglet Actions du dépôt."
gh run watch "$RUN" -R "$REPO" --exit-status --interval 30 || die "le build a échoué : https://github.com/$REPO/actions/runs/$RUN"
gh run download "$RUN" -R "$REPO" -n dogru-sik-build -D "$DIR/build" || die "artefact dogru-sik-build introuvable."
AAB="$(ls "$DIR"/build/out/*-release.aab 2>/dev/null | head -1)"
[ -n "$AAB" ] || die "pas d'AAB dans l'artefact."
"$KEYTOOL" -printcert -jarfile "$AAB" 2>/dev/null | grep -E "Propriétaire|Owner|SHA256:" || true

say "Terminé"
echo "AAB signé : $AAB"
echo "Glisse-le dans la Play Console : Tester et publier › Production › Créer une version › Importer."
echo "La suite (fiche, déclarations, captures) : play-store/play-console.md"
