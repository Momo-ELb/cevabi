# Doğru Şık — remise en ligne sur Google Play

Compte développeur « Mohamed Lb » (mohamed.elbejjati.dev@gmail.com). Package `tp.destroy.neo.cevab`, fiche
« Cevabı Tablet » (supprimée par Google le 20/07/2021) à renommer **Doğru Şık**. Version à envoyer : 3.0 (versionCode 3).

Ce que Claude ne peut pas faire à ta place : la clé d'importation (1), le compte de service (2) et les déclarations
de la Play Console (3). Le reste (AAB, fiche en 8 langues, visuels, envoi) est automatisé.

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

## 2. Compte de service Google Play (une fois pour toutes les apps)

Même compte que pour Albumo (`docs/play-upload.md` dans albumo) : projet Google Cloud avec l'API
**Google Play Android Developer** activée, compte de service `play-publisher`, clé JSON, invité dans la Play
Console › Utilisateurs et autorisations avec, sur tout le compte ou sur Doğru Şık : **Publier des versions en
production**, **Gérer les versions de test**, **Modifier la fiche Play Store**. Puis dans Momo-ELb/cevabi ›
Settings › Secrets and variables › Actions : secret `PLAY_SERVICE_ACCOUNT_JSON` = contenu du fichier JSON.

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

## 4. Envoi (par Claude, ou toi : Actions › « Envoi sur Google Play » › Run workflow)

Le workflow `.github/workflows/play-upload.yml` prend l'AAB signé et son mapping R8 sur la branche `builds`
(publiée à chaque build de `main`), puis dépose avec `fastlane supply` :

- la version sur la piste choisie (`internal` pour essayer, `production` pour publier), statut `completed`
  (en ligne dès la fin de l'examen de Google) ou `draft` ;
- les notes de version `fastlane/metadata/android/<langue>/changelogs/3.txt` ;
- la fiche des 8 langues (`title.txt`, `short_description.txt`, `full_description.txt`, générés depuis `listing.md`) ;
- les visuels : icône 512 et bannière 1024 × 500 de ce dossier, captures téléphone (720 × 1280) et tablettes
  7" / 10" (1600 × 2560, 2560 × 1600) prises par les tests Roborazzi (branche `screenshots`, en turc).

Ordre conseillé : d'abord `validate_only` coché (essai à blanc), puis piste `internal`, puis `production`.
Un `versionCode` déjà envoyé est refusé : incrémenter `versionCode` / `versionName` dans `app/build.gradle.kts`.

## 5. Après l'envoi

La version apparaît « En cours d'examen » ; comme la publication gérée est désactivée, elle passe en ligne seule
(quelques jours pour une app qui revient après suppression). Les visuels pourront être remplacés plus tard par
ceux du canvas Claude Design (même workflow, case « images »).
