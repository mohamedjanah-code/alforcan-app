# Application téléphone « القرآن الكريم » (Android)

Application Android qui ouvre https://alforcan.com en plein écran, avec l'icône du site.
Identifiant : `com.alforcan.app` (différent de l'application TV `com.alforcan.tv`, les deux peuvent être installées).

## Ce qu'elle fait
- Affiche le site normal (pas le mode télévision), en portrait ou en paysage.
- Touche Retour : quitte d'abord le Mushaf en plein écran, puis revient en arrière, puis ferme l'application.
- La récitation continue si on passe à une autre application (touche Accueil).
- La récitation continue écran éteint : pendant la lecture, une notification « التلاوة مستمرة » s'affiche
  (Android 13 et plus demande une fois l'autorisation des notifications : choisir **Autoriser**).
- Les liens vers d'autres sites (mp3quran.net, WhatsApp…) s'ouvrent dans le téléphone, hors de l'application.
- Sans Internet : page « لا يوجد اتصال بالإنترنت » avec un bouton Réessayer.

## Construire l'APK avec GitHub (le plus simple : un nouveau dépôt)
1. Sur github.com : **New repository**, nom `alforcan-app`, puis **Create repository**.
2. **uploading an existing file** : glisser tout le contenu du dossier `alforcan-phone-android`
   (le dossier `app`, `gradle`, `settings.gradle`, `build.gradle`, etc.), puis **Commit changes**.
3. Le dossier `.github` ne part souvent pas par glisser-déposer. Dans ce cas :
   **Add file > Create new file**, nom `.github/workflows/build-apk.yml`,
   coller le contenu de `workflow-a-coller.txt`, puis **Commit changes**.
4. Onglet **Actions** : attendre la coche verte (quelques minutes).
5. Cliquer sur la construction, en bas **Artifacts > alforcan-apk** : on télécharge un zip qui contient `alforcan.apk`.

À ne pas faire : mettre ce projet dans le dépôt `alforcan-tv`, car le workflow TV prendrait le mauvais projet.

## Installer sur un téléphone Android
1. Copier `alforcan.apk` sur le téléphone (ou le télécharger depuis le site, voir plus bas).
2. L'ouvrir. Android demande d'autoriser l'installation depuis cette source (Chrome, Fichiers…) : **Paramètres > Autoriser**.
3. **Installer**. Play Protect peut avertir que l'application est inconnue : **Installer quand même**.

## Mettre l'APK sur le site (facultatif)
Créer le dossier `app/` dans `site-coran`, y mettre `alforcan.apk`, puis envoyer le site comme d'habitude.
Lien de téléchargement : https://alforcan.com/app/alforcan.apk

## Bon à savoir
- L'APK est signé avec une clé de débogage créée par GitHub à chaque construction.
  Pour installer une nouvelle version plus tard, il faudra peut-être désinstaller l'ancienne d'abord.
  Pour le Play Store, il faudra une vraie clé de signature (à faire plus tard).
- L'icône vient de `site-coran/icon-512.png` (petites tailles dans `app/src/main/res/mipmap-*`).
  Pour la changer : remplacer les fichiers `ic_launcher.png` et `ic_launcher_foreground.png`.
