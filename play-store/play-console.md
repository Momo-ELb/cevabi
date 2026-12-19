# Doğru Şık — remise en ligne sur Google Play

Compte développeur « Mohamed Lb » (mohamed.elbejjati.dev@gmail.com). Package `tp.destroy.neo.cevab`, fiche
« Cevabı Tablet » (supprimée par Google le 20/07/2021) à renommer **Doğru Şık**. Version à envoyer : 3.1 (versionCode 4) ; la 3.0 (3) a été envoyée pour examen le 16/12/2026.

La mise en ligne se fait dans la Play Console, dans Chrome (avec l'extension Claude). Avant : la clé d'importation (1),
qui ne peut venir que de toi. Tout le reste est prêt : `bash play-store/telecharger-assets.sh` rassemble l'AAB signé,
le mapping, l'icône, la bannière, les captures et les textes de la fiche dans `~/DogruSik-play/`.

## 1. Clé d'importation (une fois)

L'AAB doit être signé avec la clé d'importation de 2018 (`CN=Mohamed Lb, O=DestroyTP`, SHA-256
`B5:8A:BB:2B:48:A9:58:B4:E6:7C:B2:D7:93:B4:2F:6E:F4:C9:6B:F7:BF:A1:17:B3:16:4B:33:12:A8:11:76:FA`).

- **Tu l'as encore** (fichier `.jks` ou `.p12` de 2018) : `bash play-store/cle-upload.sh /chemin/vers/la-cle.jks`.
- **Tu ne l'as plus** : `bash play-store/cle-upload.sh` crée une nouvelle clé et `upload_certificate.pem`. Dans la
  Play Console › Doğru Şık › Configuration › Intégrité de l'application › Signature des applications ›
  *Demander la réinitialisation de la clé d'importation* › joindre ce `.pem`. Google confirme par e-mail
  (jusqu'à 48 h) ; l'AAB signé avec la nouvelle clé est accepté à partir de là.

Dans les deux cas le script enregistre les secrets `UPLOAD_*` du dépôt, relance le build de `main` et vérifie
que l'AAB produit est signé. Garde la clé et son mot de passe dans ton gestionnaire de mots de passe.

## 2. Fichiers à envoyer

`bash play-store/telecharger-assets.sh` (sur ton ordinateur) → `~/DogruSik-play/` :

- `dogru-sik-<version>-release.aab` : signé avec la clé d'importation par le build de `main` (branche `builds`) ;
  `dogru-sik-<version>-mapping.txt` : mapping R8, à joindre dans la version (« Désobfuscation » › importer).
- `icon-512.png`, `feature-graphic-1024x500.png`.
- `captures-telephone/` (4 captures 720 × 1280), `captures-tablette-7/` (1600 × 2560), `captures-tablette-10/`
  (2560 × 1600) : écrans réels pris par les tests Roborazzi, en turc. Play exige au moins 2 captures téléphone.
- `fiche/<langue>/title.txt`, `short_description.txt`, `full_description.txt`, `changelogs/<versionCode>.txt` pour tr-TR
  (langue par défaut), en-US, fr-FR, nl-NL, es-ES, it-IT, ru-RU, ar.

## 3. Déclarations dans la Play Console (à la main, ~15 minutes)

Play Console › Doğru Şık › Règles › Contenu de l'application. Réponses :

| Déclaration | Réponse |
|---|---|
| Règles de confidentialité | https://claude.ai/artifact/X8HCXv16nCmu94Z69sk6MC (page publique, tr / en / fr / nl) |
| Accès à l'application | Toutes les fonctionnalités sont accessibles sans restriction |
| Annonces | Non, l'app ne contient pas d'annonces |
| Classification du contenu | Questionnaire : catégorie « Utilitaire, productivité, communication ou autre », aucun contenu sensible → Tout public |
| Public cible et contenu | 18 ans et plus (pas conçue pour les enfants ; évite les règles « Familles ») |
| Applis d'actualités | Non |
| Sécurité des données | Aucune donnée collectée, aucune donnée partagée (l'app n'a pas Internet) |
| Applis gouvernementales | Non |
| Fonctionnalités financières | Aucune |
| Applis de santé | Aucune fonctionnalité de santé |
| Identifiant publicitaire | Non |

Fiche : catégorie **Éducation** (ou Outils), adresse e-mail de contact mohamed.elbejjati.dev@gmail.com,
pays : tous, gratuite.

## 4. Dans la Play Console (Chrome)

1. **Fiche principale** (Grandir › Présence sur le Store › Fiche principale) : titre « Doğru Şık », descriptions
   depuis `fiche/tr-TR/`, icône, bannière, captures téléphone puis tablettes 7" et 10". Enregistrer.
2. **Traductions** (Gérer les traductions › Ajouter) : en-US, fr-FR, nl-NL, es-ES, it-IT, ru-RU, ar, avec les
   textes de `fiche/<langue>/`. Les visuels de la langue par défaut servent aux autres.
3. **Paramètres de la fiche** : catégorie Éducation (ou Outils), e-mail mohamed.elbejjati.dev@gmail.com.
4. **Version** (Tester et publier › Production › Créer une version) : importer l'AAB, puis le mapping ; notes de
   version par langue depuis `fiche/<langue>/changelogs/<versionCode>.txt` (balises `<tr-TR>…</tr-TR>`, etc.) ; pays : tous.
   Si la Console refuse l'AAB « signé avec une mauvaise clé », c'est l'étape 1 qui n'est pas terminée.
5. **Vérifier et publier** : la Console liste ce qui manque encore (déclarations de l'étape 3).

## 5. Après l'envoi

La version apparaît « En cours d'examen » ; comme la publication gérée est désactivée, elle passe en ligne seule
(quelques jours pour une app qui revient après suppression). Les visuels pourront être remplacés plus tard par
ceux du canvas Claude Design.

## État au 19/12/2026

3.1 (4) envoyée pour examen le 19/12/2026 avec la fiche en 8 langues (fr-FR par défaut, plus tr-TR, en-US, nl-NL, es-ES,
it-IT, ru-RU, ar, textes de `fastlane/metadata/android/`) et les notes `changelogs/4.txt`. L'examen de la 3.0 (3) a été
relancé avec elle (choix de Mohamed). Smoke test : l'échec sur Android 15 vient du « Pixel Launcher isn't responding »
de l'émulateur, qui recouvre l'app (capture `api35/01-accueil.png` de la branche `smoke`), pas de Doğru Şık.
