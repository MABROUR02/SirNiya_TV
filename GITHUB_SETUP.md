# Mettre SirNiya_TV sur GitHub (une seule fois)

Cette étape sert à héberger l'APK et le fichier `version.json`. Ensuite, chaque
nouvelle version ne demande que deux choses : déposer le nouvel APK et modifier
`version.json`.

## 1. Créer le dépôt

1. Ouvrir <https://github.com> et se connecter (ou créer un compte).
2. Cliquer sur **+** en haut à droite → **New repository**.
3. Nom : `SirNiya_TV` (ou autre, à retenir).
4. Visibilité : **Public** (obligatoire : l'application télécharge l'APK sans
   compte GitHub).
5. Cocher **Add a README file**, puis **Create repository**.

Le dépôt s'appelle alors `MABROUR02/SirNiya_TV` (remplacer `compte` par le nom
d'utilisateur GitHub).

## 2. Créer un token GitHub

Le token permet au script de déposer l'APK et de modifier `version.json`.

### Option recommandée : token « fine-grained »

1. GitHub → **Settings** → **Developer settings** →
   **Personal access tokens** → **Fine-grained tokens** → **Generate new token**.
2. **Token name** : `SirNiya_TV publish`.
3. **Expiration** : 90 jours (ou plus).
4. **Repository access** : **Only select repositories** → choisir
   `SirNiya_TV`.
5. **Permissions** → **Repository permissions** :
   - **Contents** : **Read and write**

   > Il n'existe pas de permission « Releases » séparée : **Contents**
   > couvre la création des releases et l'envoi de l'APK.
6. **Generate token** puis copier la valeur (`github_pat_...`).

### Option simple : token classique

**Settings** → **Developer settings** → **Personal access tokens (classic)** →
**Generate new token (classic)** → cocher la portée **`repo`** → générer et
copier (`ghp_...`).

## 3. Donner le token au script

Deux possibilités :

- **Recommandé** : enregistrer le token dans le fichier
  `C:\Users\tudel\SirNiya_TV\github_token.txt` (une seule ligne, sans espace).
  Ce fichier est ignoré par Git et peut être supprimé après la publication.
- Ou définir la variable d'environnement :

  ```powershell
  $env:GITHUB_TOKEN = "github_pat_..."
  ```

## 4. Configurer et publier

```powershell
powershell -ExecutionPolicy Bypass -File "C:\Users\tudel\SirNiya_TV\configure_github.ps1" -Repo "MABROUR02/SirNiya_TV" -Publish
```

Le script :

1. inscrit l'adresse GitHub dans l'application ;
2. recompile l'APK ;
3. crée la release `latest` et y dépose `SirNiya_TV.apk` ;
4. publie `version.json` à la racine du dépôt.

## 5. Vérifier

- `https://github.com/MABROUR02/SirNiya_TV/releases/latest` doit proposer
  `SirNiya_TV.apk`.
- `https://raw.githubusercontent.com/MABROUR02/SirNiya_TV/main/version.json` doit
  afficher la version publiée.

## Ensuite, à chaque nouvelle version

1. Augmenter `versionCode` et `versionName` dans `app/build.gradle.kts`.
2. Compiler avec `build_apk.ps1`.
3. Remplacer `SirNiya_TV.apk` dans la release `latest`.
4. Modifier uniquement `versionCode` et `versionName` dans `version.json`.

Ou tout automatiser avec :

```powershell
powershell -ExecutionPolicy Bypass -File "C:\Users\tudel\SirNiya_TV\configure_github.ps1" -Repo "MABROUR02/SirNiya_TV" -Publish
```

> Le dépôt doit rester **public**. L'APK doit être signé avec la même clé que
> l'application déjà installée sur les appareils.
