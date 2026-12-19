# Smoke test émulateur — Doğru Şık (build 4dd3ee5)

APK release (R8) sur émulateurs Google APIs x86_64. Branche régénérée à chaque push sur main.

| API | Résultat |
|---|---|
| 24 | OK |
| 30 | OK |
| 35 | ECHEC |
| 36 | OK |

## Android API 24

```
[api24] Installation de app-release.apk
[api24] 1. Lancement
[api24]    appli au premier plan
[api24] 2. Choix de la réponse A
[api24] 3. Retour système pendant le compte à rebours (doit être bloqué)
[api24]    retour bloqué, l'appli reste affichée
[api24] 4. Rotation en paysage puis retour en portrait
[api24] 5. Fin du compte à rebours
[api24]    bouton de retour affiché
[api24] 6. Retour à l'accueil
[api24]    accueil affiché
[api24] 8. Monkey : 2500 événements aléatoires
[api24]    Events injected: 2500 sans plantage
[api24] RÉSULTAT : OK
```

<img src="api24/01-accueil.png" width="240" title="01-accueil">
<img src="api24/02-compte-a-rebours.png" width="240" title="02-compte-a-rebours">
<img src="api24/03-paysage.png" width="240" title="03-paysage">
<img src="api24/04-termine.png" width="240" title="04-termine">
<img src="api24/05-retour-accueil.png" width="240" title="05-retour-accueil">
<img src="api24/08-apres-monkey.png" width="240" title="08-apres-monkey">

## Android API 30

```
[api30] Installation de app-release.apk
[api30] 1. Lancement
[api30]    appli au premier plan
[api30] 2. Choix de la réponse A
[api30] 3. Retour système pendant le compte à rebours (doit être bloqué)
[api30]    retour bloqué, l'appli reste affichée
[api30] 4. Rotation en paysage puis retour en portrait
[api30] 5. Fin du compte à rebours
[api30]    bouton de retour affiché
[api30] 6. Retour à l'accueil
[api30]    accueil affiché
[api30] 7. Thème sombre (recréation de l'activité) et réponse D
[api30] 8. Monkey : 2500 événements aléatoires
[api30]    Events injected: 2500 sans plantage
[api30] RÉSULTAT : OK
```

<img src="api30/01-accueil.png" width="240" title="01-accueil">
<img src="api30/02-compte-a-rebours.png" width="240" title="02-compte-a-rebours">
<img src="api30/03-paysage.png" width="240" title="03-paysage">
<img src="api30/04-termine.png" width="240" title="04-termine">
<img src="api30/05-retour-accueil.png" width="240" title="05-retour-accueil">
<img src="api30/06-sombre-accueil.png" width="240" title="06-sombre-accueil">
<img src="api30/07-sombre-reponse-d.png" width="240" title="07-sombre-reponse-d">
<img src="api30/08-apres-monkey.png" width="240" title="08-apres-monkey">

## Android API 35

```
[api35] Installation de app-release.apk
[api35] 1. Lancement
[api35]    appli au premier plan
[api35] 2. Choix de la réponse A
[api35] ÉCHEC : tuile A introuvable
[api35] 3. Retour système pendant le compte à rebours (doit être bloqué)
[api35]    retour bloqué, l'appli reste affichée
[api35] 4. Rotation en paysage puis retour en portrait
[api35] 5. Fin du compte à rebours
[api35] ÉCHEC : le bouton de retour n'apparaît pas après 30 s
[api35] 6. Retour à l'accueil
[api35] ÉCHEC : l'accueil ne réapparaît pas après le retour
[api35] 7. Thème sombre (recréation de l'activité) et réponse D
[api35] ÉCHEC : tuile D introuvable en thème sombre
[api35] 8. Monkey : 2500 événements aléatoires
[api35]    Events injected: 2500 sans plantage
[api35] RÉSULTAT : ÉCHEC
```

<img src="api35/01-accueil.png" width="240" title="01-accueil">
<img src="api35/03-paysage.png" width="240" title="03-paysage">
<img src="api35/04-termine.png" width="240" title="04-termine">
<img src="api35/05-retour-accueil.png" width="240" title="05-retour-accueil">
<img src="api35/06-sombre-accueil.png" width="240" title="06-sombre-accueil">
<img src="api35/08-apres-monkey.png" width="240" title="08-apres-monkey">

## Android API 36

```
[api36] Installation de app-release.apk
[api36] 1. Lancement
[api36]    appli au premier plan
[api36] 2. Choix de la réponse A
[api36] 3. Retour système pendant le compte à rebours (doit être bloqué)
[api36]    retour bloqué, l'appli reste affichée
[api36] 4. Rotation en paysage puis retour en portrait
[api36] 5. Fin du compte à rebours
[api36]    bouton de retour affiché
[api36] 6. Retour à l'accueil
[api36]    accueil affiché
[api36] 7. Thème sombre (recréation de l'activité) et réponse D
[api36] 8. Monkey : 2500 événements aléatoires
[api36]    Events injected: 2500 sans plantage
[api36] RÉSULTAT : OK
```

<img src="api36/01-accueil.png" width="240" title="01-accueil">
<img src="api36/02-compte-a-rebours.png" width="240" title="02-compte-a-rebours">
<img src="api36/03-paysage.png" width="240" title="03-paysage">
<img src="api36/04-termine.png" width="240" title="04-termine">
<img src="api36/05-retour-accueil.png" width="240" title="05-retour-accueil">
<img src="api36/06-sombre-accueil.png" width="240" title="06-sombre-accueil">
<img src="api36/07-sombre-reponse-d.png" width="240" title="07-sombre-reponse-d">
<img src="api36/08-apres-monkey.png" width="240" title="08-apres-monkey">
