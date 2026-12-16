# Mises à jour automatiques — SirNiya_TV

## Principe

L'application est hébergée sur **GitHub**. À chaque lancement, après l'écran de
démarrage, elle lit le fichier **`version.json`** du dépôt et le compare à la
version installée.

- Si la version GitHub est **plus récente** → dialogue **« Mise à jour
  disponible »** avec **Installer la mise à jour**, **Plus tard** et
  **Ignorer cette version**.
- Si la version installée est **à jour ou plus récente** → aucun message.

Il n'y a **aucune section « Mises à jour »** dans l'interface Ajustes : tout est
automatique.

## Fichiers sur GitHub

Le dépôt doit contenir :

| Élément | Rôle |
|---|---|
| `version.json` | Décrit la dernière version publiée |
| Release `latest` avec l'asset `SirNiya_TV.apk` | Fichier APK téléchargé par l'application |

L'URL de téléchargement est **stable** :

```text
https://github.com/MABROUR02/SirNiya_TV/releases/latest/download/SirNiya_TV.apk
```

Elle ne change jamais : seule la release `latest` est remplacée à chaque
publication. Le dépôt doit être **public**, car l'application ne s'authentifie
pas auprès de GitHub.

## Mettre à jour l'application (workflow normal)

1. Incrémenter `versionCode` et `versionName` dans
   `app/build.gradle.kts`, puis compiler :

   ```powershell
   powershell -ExecutionPolicy Bypass -File "C:\Users\tudel\SirNiya_TV\build_apk.ps1"
   ```

2. Déposer le nouvel APK dans la release GitHub **`latest`**, sous le nom exact
   **`SirNiya_TV.apk`** (remplacer l'ancien).

3. Modifier **uniquement** `version.json` sur GitHub :

   ```json
   {
     "versionCode": 11,
     "versionName": "0.5.2",
     "apkUrl": "https://github.com/MABROUR02/SirNiya_TV/releases/latest/download/SirNiya_TV.apk",
     "changelog": "• Nouveautés de la version 0.5.2",
     "mandatory": false
   }
   ```

   `apkUrl` reste identique d'une version à l'autre. Seuls `versionCode`,
   `versionName` et éventuellement `changelog` changent.

4. Au prochain démarrage sur n'importe quel appareil, la comparaison détecte la
   nouvelle version et propose l'installation.

> `versionCode` doit **toujours augmenter** (11, 12, 13…). C'est lui qui est
> comparé, pas le texte de `versionName`.

## Publication automatique (optionnelle)

Le script `publish_github.ps1` fait les étapes 2 et 3 en une commande :

```powershell
$env:GITHUB_TOKEN = "ghp_..."
powershell -ExecutionPolicy Bypass -File "C:\Users\tudel\SirNiya_TV\publish_github.ps1" -Repo "compte/SirNiya_TV"
```

Il :

1. lit la version de l'APK ;
2. crée (ou réutilise) la release `latest` et y dépose `SirNiya_TV.apk` ;
3. met à jour `version.json` à la racine du dépôt ;
4. affiche l'URL brute du manifeste.

Le token GitHub doit avoir le droit **Contents: Read and write**. Cette
permission couvre aussi la création des releases et l'envoi de l'APK ; il
n'existe pas de permission « Releases » séparée.

## URL du manifeste dans l'application

L'adresse est fixée dans `UpdateManager.kt` :

```kotlin
const val VERSION_URL =
    "https://raw.githubusercontent.com/MABROUR02/SirNiya_TV/main/version.json"
```

Tant que cette valeur contient `OWNER/REPO`, la vérification est ignorée. Après
avoir renseigné le compte et le dépôt réels, **recompiler l'APK** pour que
l'adresse soit intégrée.

## Format de `version.json`

| Champ | Obligatoire | Rôle |
|---|---|---|
| `versionCode` | oui | Numéro entier comparé à la version installée |
| `versionName` | oui | Texte affiché (ex. `0.5.2`) |
| `apkUrl` | oui | URL de l'APK (stable : release `latest`) |
| `changelog` | non | Nouveautés affichées dans le dialogue |
| `mandatory` | non | `true` = pas de « Plus tard » ni « Ignorer » |
| `sizeBytes` | non | Taille affichée dans le dialogue |
| `sha256` | non | Vérification d'intégrité après téléchargement |

## Remarques

- L'APK doit être signé avec la **même clé** que la version installée, sinon
  Android refuse la mise à jour. Les builds `debug` de ce PC utilisent la même
  clé de débogage.
- Pour une diffusion large, utilisez une signature `release` et conservez la
  même clé pour toutes les versions.
- Une version « ignorée » ne réapparaît plus aux démarrages suivants ; la
  vérification reprend dès qu'un `versionCode` supérieur est publié.
- Le serveur local `serve_updates.ps1` reste disponible pour les tests hors
  ligne, mais n'utilise plus l'URL par défaut.
- **Anciens Android (box Mi Box S sous Android 6, TV sous Android 8…)** : leur
  magasin de certificats est trop ancien pour GitHub (`Trust anchor for
  certification path not found`). L'application embarque donc un magasin de CA
  moderne dans `app/src/main/res/raw/cacert.pem` (bundle Mozilla, via
  <https://curl.se/ca/cacert.pem>), utilisé uniquement par le client de mise à
  jour. Pour rafraîchir ce fichier, remplacer `cacert.pem` par la dernière
  version publiée sur curl.se puis recompiler. Les appareils antérieurs à la
  v0.6.6 doivent installer cette version **une seule fois manuellement** ;
  ensuite les mises à jour se proposent normalement.
- Le fichier `cacert.pem` peut être vérifié en clair : chaque certificat est
  encadré par `-----BEGIN CERTIFICATE-----`. Le code lit les blocs lui-même
  (le parseur PEM d'Android 6 ignore ceux précédés de commentaires).
