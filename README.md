# Doğru Şık

App Android publiée en 2018 sur Google Play sous le nom « Cevabı Tablet » (`tp.destroy.neo.cevab`), rebaptisée **Doğru Şık** (« la bonne réponse ») et réécrite en décembre 2026 pour
repasser les règles actuelles du Play Store. On touche A, B, C ou D : la lettre s'affiche en plein écran
à sa couleur, un anneau compte 30 secondes pendant lesquelles on ne peut pas revenir, puis le bouton
**Dönmek** ramène au choix.

- Maquettes : canvas Claude Design « Doğru Şık — écrans de l'app » (téléphone et tablette, portrait et paysage ; icône retenue : « Anneau »)
- Politique de confidentialité (publique, tr / en / fr / nl) : https://claude.ai/artifact/X8HCXv16nCmu94Z69sk6MC — URL à coller dans la Play Console

## Ce qui change par rapport à 2018

| | 2018 (v2.0, « Cevabı Tablet ») | 2026 (v3.0, « Doğru Şık ») |
|---|---|---|
| compileSdk / targetSdk / minSdk | 26 / 26 / 15 | 37.1 / **36** / 24 |
| versionCode / versionName | 2 / 2.0 | **3 / 3.0** |
| Interface | XML + support library 26, 5 activités | **Jetpack Compose + Material 3**, une activité |
| Formats | tablette paysage surtout | **responsive** : téléphone et tablette, portrait et paysage, fenêtres redimensionnables |
| Écran réponse | lettre rose sur mosaïque, texte « 30 saniye bekleyin » | plein écran à la couleur de la lettre, **anneau de compte à rebours**, vibration à la fin |
| Thème | clair seulement | clair et **sombre** (suit le système) |
| Icône | livre + chapeau + laurier (PNG) | **« Anneau »** vectoriel adaptatif + version monochrome (thèmes Android 13+) |
| Retour | `onBackPressed()` vidé | `BackHandler` compatible retour prédictif : bloqué 30 s, puis retour au choix |
| Rotation | compteur remis à zéro | l'échéance est sauvegardée, le compte continue |
| Nom | Cevabı Tablet | **Doğru Şık** (même package : la fiche et les installations existantes sont conservées) |
| Langues | turc | turc (défaut), anglais, français, néerlandais, espagnol, italien, russe, arabe (de droite à gauche) ; langue par application (Android 13+) |
| Poids | 6,4 Mo de PNG de fond | aucune image matricielle dans l'interface |
| Permissions / réseau / pub | aucune | aucune |

## Mise en page responsive

`HomeScreen` et `AnswerScreen` choisissent leur disposition d'après la taille réelle de la fenêtre
(`BoxWithConstraints`), donc aussi en multi-fenêtre et sur pliable :

| Fenêtre | Accueil | Réponse |
|---|---|---|
| Portrait (téléphone, tablette, pliable) | en-tête, titre, grille 2 × 2 | anneau centré, statut, bouton en bas |
| Paysage, hauteur < 480 dp (téléphone couché) | titre sur une ligne, 4 tuiles côte à côte | anneau à gauche, statut et bouton à droite |
| Paysage large (tablette) | en-tête, titre, 4 grandes tuiles | idem, en plus grand |

Les grandes lettres sont dimensionnées d'après la taille de leur tuile ou de l'anneau, pas d'après
l'échelle de police du système, pour ne jamais déborder.

## Tests

Tests d'interface automatisés sur JVM (Compose UI Test + Robolectric), lancés à chaque build par GitHub Actions.
Ils touchent l'écran comme un utilisateur (l'équivalent Android de Playwright, qui ne pilote que des pages web) :

- `CevabiFlowTest` : accueil, choix d'une lettre, compte à rebours seconde par seconde, retour système ignoré
  pendant l'attente, « Dönmek » et retour système après 30 s, nouveau choix, état conservé après rotation.
  L'horloge est simulée (`TimeSource`) : les 30 s passent instantanément.
- `ScreenFormatTest` : dans 8 formats (petit téléphone, téléphone portrait/paysage, pliable ouvert, tablette
  portrait/paysage, thème sombre), vérifie la grille 2 × 2 ou la ligne de 4 tuiles, que tout tient dans l'écran,
  et prend des captures avec Roborazzi (`app/build/outputs/roborazzi/`, artefact `dogru-sik-tests`).
- `LocaleTest` : textes en français, anglais, néerlandais, espagnol, italien, russe et arabe, repli sur le turc pour
  une autre langue ; en arabe, la grille et la ligne de tuiles sont en miroir (de droite à gauche).
- `SecurityTest` : le manifeste fusionné ne demande aucune permission, n'expose que l'activité du lanceur,
  ne déclare ni service, ni receiver, ni provider, sauvegarde désactivée, RTL pris en charge.

En local : `./gradlew testDebugUnitTest` (tests) ou `./gradlew recordRoborazziDebug` (tests + captures).

### Tests E2E sur émulateur (`.github/workflows/e2e.yml`)

`app/src/androidTest/DogruSikE2ETest` tourne sur de vrais émulateurs (Android 14 et 16) avec la vraie activité
et la vraie horloge : accueil, choix, retour bloqué, les 30 s réellement attendues, « Dönmek » puis retour système,
rotation sans remise à zéro, langue par application en arabe (textes et grille en miroir). Les textes attendus
sont lus dans les ressources : les tests passent quelle que soit la langue de l'émulateur.
En local, émulateur ou téléphone branché : `./gradlew connectedDebugAndroidTest`.

Le smoke test (`.github/workflows/smoke.yml`) continue de tester l'APK release (R8) sur Android 7, 11, 15 et 16.

### Sécurité (`.github/workflows/security.yml`)

- CodeQL (requêtes `security-extended`, Kotlin/Java) à chaque push, PR et chaque lundi ; résultats dans l'onglet
  Security › Code scanning du dépôt.
- Graphe des dépendances Gradle (classpath d'exécution release : ce que l'APK embarque, pas les outils de build)
  envoyé à GitHub (« Dependency graph » à activer dans Settings › Code security) :
  Dependabot alerte sur toute bibliothèque vulnérable et propose
  les mises à jour chaque lundi (`.github/dependabot.yml`, bibliothèques et actions).
- Revue des dépendances sur chaque PR : refusée si une dépendance ajoutée a une vulnérabilité connue (gravité
  moyenne ou plus).
- gitleaks : aucun secret (clé, mot de passe, jeton) dans l'historique git.
- `SecurityTest` (ci-dessus) verrouille le manifeste.

## Compiler

Outils : AGP 9.5.3 (Kotlin intégré, Kotlin 2.4.21 : CodeQL ne lit pas encore Kotlin 2.5), Gradle 9.9, JDK 21, Compose BOM 2026.12, compileSdk 37.1.

**GitHub Actions** (`.github/workflows/build.yml`) : à chaque push sur `main`, lint + APK debug + AAB release
(artefact `dogru-sik-build`). Un tag `v*` publie en plus une Release GitHub avec l'APK de test et l'AAB.

**Android Studio** : *File ▸ Open* ce dossier, puis *Build ▸ Generate Signed App Bundle*.

### Clé d'upload (obligatoire pour la Play Console)

La Play Console attend un AAB signé avec la clé d'upload de 2018 :
`CN=Mohamed Lb, O=DestroyTP`, SHA-256 `B5:8A:BB:2B:48:A9:58:B4:E6:7C:B2:D7:93:B4:2F:6E:F4:C9:6B:F7:BF:A1:17:B3:16:4B:33:12:A8:11:76:FA`.

- En local : copier `keystore.properties.example` en `keystore.properties` (ignoré par git) et le remplir.
- Sur GitHub : secrets du dépôt `UPLOAD_KEYSTORE_BASE64` (`base64 -w0 upload-key.jks`), `UPLOAD_STORE_PASSWORD`,
  `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD`. L'AAB de la Release est alors directement envoyable.
- Clé perdue : Play Console ▸ *Signature d'application ▸ Clé d'importation ▸ Demander la réinitialisation*.

## Remise en ligne sur Google Play

Marche à suivre complète dans `play-store/play-console.md` : clé d'importation (`play-store/cle-upload.sh`),
fichiers à envoyer (`play-store/telecharger-assets.sh` : AAB signé + mapping, icône, bannière, captures, fiche
8 langues), déclarations, puis mise en ligne dans la Play Console.

## État dans la Play Console (relevé le 12/12/2026)

- App « Cevabı Tablet », **supprimée par Google le 20/07/2021** faute d'avoir rempli *Audience cible et contenu*.
  Une mise à jour conforme la rétablit.
- 8 déclarations en retard dans *Contenu de l'application* : sécurité des données, fonctionnalités financières,
  applis de santé, règles de confidentialité, accès à l'application, cible et contenu, identifiant publicitaire,
  applis gouvernementales.
- Avant l'envoi : renommer la fiche en **Doğru Şık**, nouvelle icône 512 px et bannière
  (`play-store/`), au moins 2 captures téléphone (et tablette 7"/10" si tu veux apparaître comme compatible tablette).

Les noms internes du code (`CevabiApp`, `Theme.Cevabi`, package `tp.destroy.neo.cevab`) n'apparaissent pas à l'écran et restent inchangés.

## Structure

```
app/src/main/java/tp/destroy/neo/cevab/
  MainActivity.kt          edge-to-edge + Compose
  ui/CevabiApp.kt          accueil ⇄ réponse, état sauvegardé
  ui/HomeScreen.kt         accueil responsive (3 dispositions)
  ui/AnswerScreen.kt       écran réponse, compte à rebours, retour bloqué, plein écran
  ui/Components.kt         tuile, anneau, en-tête, pastille
  ui/Answer.kt             les 4 réponses et leurs couleurs (contraste ≥ 4,5:1)
  ui/theme/Theme.kt        couleurs clair/sombre, Poppins
app/src/main/res/
  drawable/                icône « Anneau » (avant-plan, monochrome, marque), petites icônes
  font/                    Poppins (SIL OFL 1.1, voir licenses/)
  values*/                 textes tr / en / fr / nl / es / it / ru / ar
  xml/locales_config.xml   langues proposées dans Réglages › Langues de l'application
play-store/                icône 512, bannière 1024×500, textes de la fiche (8 langues), guide Play Console, script de clé
fastlane/metadata/android/ fiche et notes de version par langue (un fichier par champ, à coller dans la Console)
```
