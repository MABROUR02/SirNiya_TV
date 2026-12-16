# SirNiya_TV (Android : TV, tablette, téléphone)

Application IPTV multi-serveurs : Xtream Codes, Stalker (portail + MAC), M3U.

## Ouvrir le projet
1. Android Studio (Ladybug 2024.2 ou plus récent) → File > Open → dossier `SirNiya_TV`
2. Laisser Gradle se synchroniser (JDK 17)
3. Run sur émulateur : téléphone, tablette, ou « Android TV (1080p) »

## Structure
- `domain/model`    : modèles (ServerProfile, Channel, VodItem, EpgEntry, PlayableRef, MediaCard...)
- `domain/provider` : IptvProvider (contrat commun) + BaseProvider + Xtream/Stalker/M3U (à implémenter)
- `data`            : ServerRepository (stockage chiffré), SampleData (démo)
- `ui`              : thème, navigation, accueil en carrousel, serveurs, lecteur

## État
- [x] Structure, modèles, thème, navigation, accueil en carrousel
- [x] Formulaire serveurs (Xtream / Stalker / M3U) + test de connexion
- [x] XtreamProvider, M3uProvider
- [x] StalkerProvider (handshake, profil, chaînes, films, séries, EPG, create_link)
- [x] Lecteur Media3 (plein écran, D-pad, nouvelle tentative, liens résolus à chaque lecture)

## Étapes suivantes
1. Écrans Direct / Sports (« Deporte en directo ») / Films / Séries / EPG
2. Favoris, « Reprendre », changement de chaîne (haut/bas) dans le lecteur
