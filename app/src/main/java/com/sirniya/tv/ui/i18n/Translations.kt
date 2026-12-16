package com.sirniya.tv.ui.i18n

/*
 * Table de traduction : clé = texte français d'origine, valeur = traduction.
 * Les jetons %s / %d sont remplacés par tf(...).
 */

/**
 * Traductions françaises propres. La clé reste le texte source français ; on
 * écrase ici les libellés qui étaient en espagnol côté source (ex. "Ajustes",
 * "En directo ahora") pour que le mode FR soit correctement francophone.
 */
internal val FR: Map<String, String> = mapOf(
    "Inicio" to "Accueil",
    "Deporte en directo" to "Sport en direct",
    "Televisión" to "Télévision",
    "Próximamente" to "Bientôt",
    "A la carte" to "A la carte",
    "Favoris" to "Favoris",
    "Ajustes" to "Réglages",
    "Deporte" to "Sports",
    "Próx." to "Bientôt",
    "Exit" to "Quitter",
    "En directo ahora" to "En direct maintenant",
    "En directo" to "En direct",
    "Películas" to "Films",
    "Series" to "Séries",
    "Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes." to
        "Mode démonstration : ajoutez un serveur dans les réglages pour afficher vos chaînes.",
)

internal val EN: Map<String, String> = mapOf(
    // Reprise de lecture
    "Continuer à regarder" to "Continue watching",
    "Reprendre" to "Resume",
    "reste %d min" to "%d min left",
    "Effacer" to "Clear",
    // Mises à jour
    "Mettre à jour l'application" to "Update app",
    "Mettre à jour liste Serveur" to "Update server list",
    "%d serveur(s) ajouté(s) depuis la liste en ligne." to "%d server(s) added from the online list.",
    "Échec de la mise à jour de la liste : %s" to "Server list update failed: %s",
    "SirNiya_TV est déjà à jour." to "SirNiya_TV is already up to date.",
    "Impossible de vérifier les mises à jour. Réessayez plus tard." to
        "Unable to check for updates. Try again later.",
    "Impossible de vérifier les mises à jour. Vérifiez la connexion Internet." to
        "Unable to check for updates. Check your Internet connection.",
    // Navigation
    "Inicio" to "Home",
    "Deporte en directo" to "Live Sports",
    "Televisión" to "Television",
    "Próximamente" to "Upcoming",
    "A la carte" to "On demand",
    // Pagination
    "‹ Page précédente" to "‹ Previous page",
    "Page suivante ›" to "Next page ›",
    "Page %d / %d" to "Page %d / %d",
    "%d titre(s)" to "%d title(s)",
    "Favoris" to "Favorites",
    "Ajustes" to "Settings",
    "Deporte" to "Sports",
    "Próx." to "Soon",
    "Exit" to "Exit",

    // MainShell
    "Quitter SirNiya_TV ?" to "Quit SirNiya_TV?",
    "L'application va se fermer." to "The app will close.",
    "Quitter" to "Quit",
    "Annuler" to "Cancel",

    // Ajustes
    "Serveur, catalogue et application" to "Server, catalog and app",
    "Serveur actif" to "Active server",
    "Aucun serveur — mode démonstration" to "No server — demo mode",
    "Gérer les serveurs" to "Manage servers",
    "Actualiser" to "Refresh",
    "Catalogue" to "Catalog",
    "Bouquets" to "Bouquets",
    "Chaînes" to "Channels",
    "OK : regarder · ↑/↓ : chaînes · Retour : fermer" to "OK: watch · ↑/↓: channels · Back: close",
    "RETOUR : bouquets · OK : liste des chaînes" to "BACK: bouquets · OK: channel list",
    "Chaînes" to "Channels",
    "Películas" to "Films",
    "Series" to "Series",
    "Événements sportifs" to "Sports events",
    "Application" to "Application",
    "Lecteur IPTV · Xtream, Stalker, M3U" to "IPTV player · Xtream, Stalker, M3U",
    "Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes." to
        "Demo mode: add a server in Settings to show your channels.",
    "Quitter l'application" to "Quit the app",
    "Langue" to "Language",
    "Thème" to "Theme",
    "Langue de l'application" to "App language",

    // Inicio
    "Aucun programme en direct pour le moment." to "No live programme at the moment.",
    "En directo ahora" to "Live now",
    "Tout voir" to "See all",
    "Mode démonstration" to "Demo mode",
    "DÉMO" to "DEMO",

    // Favoris
    "%d élément(s) enregistré(s)" to "%d saved item(s)",
    "Aucun favori pour l'instant.\nAppuyez sur ★ dans Televisión ou A la carte." to
        "No favorites yet.\nTap ★ in Television or On demand.",
    "Chaînes en direct" to "Live channels",
    "Retirer des favoris" to "Remove from favorites",

    // Deporte
    "Aucun match détecté dans les chaînes." to "No match detected in the channels.",
    "%d affiche(s) · appuyez pour regarder" to "%d match(es) · tap to watch",
    "Les matchs apparaissent ici dès qu'une chaîne\ncontient « Équipe A vs Équipe B »." to
        "Matches appear here as soon as a channel\ncontains “Team A vs Team B”.",

    // Televisión
    "Toutes les chaînes" to "All channels",
    "%d chaîne(s)" to "%d channel(s)",
    "Aucune chaîne dans ce bouquet." to "No channel in this bouquet.",

    // Próximamente
    "Programme TV" to "TV guide",
    "Aucun guide des programmes disponible." to "No programme guide available.",
    "En directo" to "Live",
    "À venir" to "Upcoming",

    // A la carte
    "Films et séries du catalogue (chargés par catégorie)" to
        "Movies and series from the catalog (loaded by category)",
    "Aucun film dans cette catégorie." to "No movie in this category.",
    "Aucune série dans cette catégorie." to "No series in this category.",

    // Movie detail
    "FILM" to "MOVIE",
    "Chargement du résumé…" to "Loading synopsis…",
    "Résumé indisponible pour ce film." to "Synopsis unavailable for this movie.",
    "Distribution" to "Cast",
    "Réalisation" to "Director",
    "Ajouter aux favoris" to "Add to favorites",
    "Regarder" to "Watch",

    // Series detail
    "SÉRIE" to "SERIES",
    "Chargement des épisodes…" to "Loading episodes…",
    "Résumé indisponible pour cette série." to "Synopsis unavailable for this series.",
    "Saison %d" to "Season %d",
    "%d saison(s)" to "%d season(s)",
    "%d épisode(s)" to "%d episode(s)",

    // About
    "À propos" to "About",
    "À propos de SirNiya_TV" to "About SirNiya_TV",
    "Tout votre contenu IPTV, sur un seul écran." to "All your IPTV content on one screen.",
    "SirNiya_TV est un lecteur IPTV complet pour Android : regardez vos chaînes en direct, vos films et vos séries depuis un serveur Xtream, un portail Stalker ou une liste M3U. Retrouvez le sport en direct, le guide des programmes, vos favoris et les fiches détaillées avant lecture, avec une interface pensée pour la télécommande et disponible en français, anglais, espagnol, allemand et arabe." to
        "SirNiya_TV is a complete IPTV player for Android: watch live channels, movies and series from an Xtream server, a Stalker portal or an M3U list. Enjoy live sports, the TV guide, your favorites and detailed pages before playback, with an interface designed for the remote control and available in French, English, Spanish, Arabic and German.",
    "FONCTIONNALITÉS" to "FEATURES",
    "Vos bouquets et chaînes en direct" to "Your bouquets and live channels",
    "Films & Séries" to "Movies & Series",
    "Affiches, résumés, casting et épisodes" to "Posters, synopses, cast and episodes",
    "Sport en direct" to "Live sports",
    "Les matchs repérés dans vos chaînes" to "Matches detected in your channels",
    "Vos contenus préférés en un geste" to "Your favorite content in one tap",
    "Le guide des programmes (EPG)" to "The TV guide (EPG)",
    "Toutes vos sources" to "All your sources",
    "Ajoutez votre serveur, choisissez et regardez." to "Add your server, choose and watch.",
    "Rapide" to "Fast",
    "Catalogue chargé par catégorie, sans ralentir." to "Catalog loaded by category, without slowing down.",
    "Prêt pour la TV" to "TV ready",
    "Télécommande, focus coloré et Android TV." to "Remote control, colored focus and Android TV.",
    "Conçu pour Android TV, tablette et téléphone · Mises à jour intégrées" to
        "Designed for Android TV, tablet and phone · Built-in updates",
    "Fermer" to "Close",
    "Impossible de charger cette catégorie :\n%s" to "Unable to load this category:\n%s",
    "Erreur : %s" to "Error: %s",
    "Aucun épisode disponible." to "No episode available.",

    // Lecteur
    "Réessayer" to "Retry",
    "Retour" to "Back",
    "Le serveur a répondu HTTP %s" to "The server returned HTTP %s",
    "Lecture impossible (%s)" to "Playback failed (%s)",

    // Serveurs
    "← Retour" to "← Back",
    "Serveurs" to "Servers",
    "▣ Code QR" to "▣ QR code",
    "+ Ajouter" to "+ Add",
    "Aucun serveur. Ajoutez un serveur Xtream, Stalker ou M3U." to
        "No server. Add an Xtream, Stalker or M3U server.",
    "+ Ajouter manuellement" to "+ Add manually",
    "▣ Scanner un code QR" to "▣ Scan a QR code",
    "Modifier" to "Edit",
    "Supprimer" to "Delete",

    // Édition serveur
    "Ajouter un serveur" to "Add a server",
    "Modifier le serveur" to "Edit server",
    "Type : %s" to "Type: %s",
    "Nom du serveur" to "Server name",
    "Hôte (ex: http://exemple.tv:8080)" to "Host (e.g. http://example.tv:8080)",
    "Nom d'utilisateur" to "Username",
    "Mot de passe" to "Password",
    "URL du portail (ex: http://portail.tv/c/)" to "Portal URL (e.g. http://portal.tv/c/)",
    "Adresse MAC (00:1A:79:XX:XX:XX)" to "MAC address (00:1A:79:XX:XX:XX)",
    "URL de la playlist M3U" to "M3U playlist URL",
    "URL EPG XMLTV (optionnel)" to "XMLTV EPG URL (optional)",
    "Connexion OK" to "Connection OK",
    "Activer" to "Activate",
    "Connexion OK · %s activé" to "Connection OK · %s activated",
    "Récupérer" to "Restore",
    "Sauvegarde effectuée : %d serveur(s)." to "Backup saved: %d server(s).",
    "Échec de la sauvegarde : %s" to "Backup failed: %s",
    "%d serveur(s) récupéré(s)." to "%d server(s) restored.",
    "Échec de la récupération : %s" to "Restore failed: %s",
    "Champs incomplets ou invalides" to "Incomplete or invalid fields",
    "Test en cours…" to "Testing…",
    " · expire le %s" to " · expires on %s",
    " · %s entrées" to " · %s entries",
    " · %s connexion(s) max" to " · %s max connection(s)",
    "Échec : %s" to "Failed: %s",
    "Tester la connexion" to "Test connection",
    "Enregistrer" to "Save",

    // Code QR
    "Ajouter par code QR" to "Add via QR code",
    "Scannez le QR fourni par votre fournisseur IPTV" to
        "Scan the QR provided by your IPTV provider",
    "Placez le code QR dans le cadre" to "Place the QR code in the frame",
    "Aucune caméra détectée sur cet appareil." to "No camera detected on this device.",
    "Autorisez la caméra pour scanner un code QR." to "Allow camera access to scan a QR code.",
    "Vous pouvez aussi importer une capture d'écran ou une photo du code." to
        "You can also import a screenshot or a photo of the code.",
    "Autoriser la caméra" to "Allow camera",
    "Analyse…" to "Analyzing…",
    "Choisir une image" to "Choose an image",
    "Analyse de l'image…" to "Analyzing image…",
    "Saisir manuellement" to "Enter manually",
    "Serveur détecté" to "Server detected",
    "Ajouter" to "Add",
    "Scanner à nouveau" to "Scan again",
    "Accès caméra refusé. Utilisez « Choisir une image »." to
        "Camera access denied. Use “Choose an image”.",
    "Code QR illisible." to "Unreadable QR code.",
    "Aucun code QR détecté dans cette image." to "No QR code detected in this image.",
    "Image illisible : %s" to "Unreadable image: %s",
    "Caméra indisponible : %s" to "Camera unavailable: %s",
    "Hôte : %s" to "Host: %s",
    "Utilisateur : %s" to "Username: %s",
    "Mot de passe : ••••" to "Password: ••••",
    "Portail : %s" to "Portal: %s",
    "MAC : %s" to "MAC: %s",
    "Playlist : %s" to "Playlist: %s",
    "EPG : %s" to "EPG: %s",

    // Portail web
    "Ajouter des serveurs" to "Add servers",
    "Scannez le code avec un téléphone, une tablette ou une TV Android" to
        "Scan the code with a phone, tablet or Android TV",
    "Lien copié" to "Link copied",
    "Scanner un QR de fournisseur" to "Scan a provider QR",
    "Réseau local indisponible" to "Local network unavailable",
    "Connectez cet appareil au Wi-Fi ou à Ethernet, puis réessayez. Le téléphone qui scanne le code doit être sur le même réseau." to
        "Connect this device to Wi-Fi or Ethernet, then try again. The phone scanning the code must be on the same network.",
    "Vous pouvez aussi utiliser « Saisir manuellement »." to
        "You can also use “Enter manually”.",
    "Portail actif sur le réseau local" to "Portal active on the local network",
    "Scannez ce code QR puis remplissez le formulaire depuis l'autre appareil." to
        "Scan this QR code, then fill in the form from the other device.",
    "Copier le lien" to "Copy link",
    "1. Scannez le QR avec un téléphone, une tablette ou une TV Android.\n2. Choisissez Xtream, Stalker ou M3U et saisissez vos identifiants.\n3. Validez : le serveur apparaît ici et devient actif." to
        "1. Scan the QR with a phone, tablet or Android TV.\n2. Choose Xtream, Stalker or M3U and enter your credentials.\n3. Confirm: the server appears here and becomes active.",
    "Code QR du portail d'ajout de serveurs" to "QR code of the add-server portal",

    // Splash
    "Lecteur IPTV — Xtream · Stalker · M3U" to "IPTV player — Xtream · Stalker · M3U",

    // Mise à jour
    "Installer la mise à jour" to "Install update",
    "Cette mise à jour est obligatoire pour continuer." to "This update is required to continue.",
    "Plus tard (24 h)" to "Later (24 h)",
    "Ignorer cette version" to "Ignore this version",
    "Téléchargement de l'APK…" to "Downloading the APK…",
    "Connexion au serveur…" to "Connecting to the server…",
    "Ne fermez pas l'application pendant le téléchargement." to
        "Do not close the app during the download.",
    "Le fichier est téléchargé et vérifié. Android va afficher sa propre confirmation d'installation." to
        "The file has been downloaded and verified. Android will show its own install confirmation.",
    "Installer maintenant" to "Install now",
    "Mise à jour prête" to "Update ready",
    "Mise à jour interrompue" to "Update interrupted",
    "Mise à jour disponible" to "Update available",
    "SirNiya_TV %s · installée : v%s" to "SirNiya_TV %s · installed: v%s",
    "NOUVEAUTÉS" to "WHAT'S NEW",
    "Améliorations et corrections diverses." to "Various improvements and fixes.",
    "Mo" to "MB",
    "Ko" to "KB",
    "Ouvrez les réglages et autorisez l'installation pour SirNiya_TV." to
        "Open the settings and allow installation for SirNiya_TV.",
    "Impossible d'ouvrir l'installateur Android." to "Unable to open the Android installer.",
    "Autorisez « Installer des applis inconnues » pour SirNiya_TV, puis réessayez." to
        "Allow “Install unknown apps” for SirNiya_TV, then try again.",
    "Téléchargement impossible." to "Download failed.",
    "nouvelle version" to "new version",

    // Direct / lecture
    "● EN DIRECT" to "● LIVE NOW",
    "▶  Regarder" to "▶  Watch",
    "● LIVE" to "● LIVE",

    // Erreurs de mise à jour
    "Impossible de remplacer l'ancien fichier téléchargé." to "Unable to replace the previously downloaded file.",
    "Téléchargement refusé (%s)." to "Download refused (%s).",
    "Réponse vide." to "Empty response.",
    "Fichier corrompu (contrôle SHA-256 échoué)." to "Corrupted file (SHA-256 check failed).",
    "Le fichier publié ne correspond pas à la version annoncée (APK : %s, attendu : %s). Vérifiez l'APK sur GitHub, puis réessayez." to
        "The published file does not match the announced version (APK: %s, expected: %s). Check the APK on GitHub, then try again.",
)

internal val ES: Map<String, String> = mapOf(
    // Reprise de lecture
    "Continuer à regarder" to "Seguir viendo",
    "Reprendre" to "Reanudar",
    "reste %d min" to "quedan %d min",
    "Effacer" to "Borrar",
    // Actualizaciones
    "Mettre à jour l'application" to "Actualizar la aplicación",
    "Mettre à jour liste Serveur" to "Actualizar lista de servidores",
    "%d serveur(s) ajouté(s) depuis la liste en ligne." to "%d servidor(es) añadido(s) desde la lista en línea.",
    "Échec de la mise à jour de la liste : %s" to "Error al actualizar la lista: %s",
    "SirNiya_TV est déjà à jour." to "SirNiya_TV ya está actualizada.",
    "Impossible de vérifier les mises à jour. Réessayez plus tard." to
        "No se pudieron comprobar las actualizaciones. Inténtalo más tarde.",
    "Impossible de vérifier les mises à jour. Vérifiez la connexion Internet." to
        "No se pudieron comprobar las actualizaciones. Verifica tu conexión a Internet.",
    // Navegación
    "Inicio" to "Inicio",
    "Deporte en directo" to "Deporte en directo",
    "Televisión" to "Televisión",
    "Próximamente" to "Próximamente",
    "A la carte" to "A la carta",
    // Paginación
    "‹ Page précédente" to "‹ Página anterior",
    "Page suivante ›" to "Página siguiente ›",
    "Page %d / %d" to "Página %d / %d",
    "%d titre(s)" to "%d título(s)",
    "Favoris" to "Favoritos",
    "Ajustes" to "Ajustes",
    "Deporte" to "Deporte",
    "Próx." to "Próx.",
    "Exit" to "Salir",

    "Quitter SirNiya_TV ?" to "¿Salir de SirNiya_TV?",
    "L'application va se fermer." to "La aplicación se cerrará.",
    "Quitter" to "Salir",
    "Annuler" to "Cancelar",

    "Serveur, catalogue et application" to "Servidor, catálogo y aplicación",
    "Serveur actif" to "Servidor activo",
    "Aucun serveur — mode démonstration" to "Ningún servidor — modo demo",
    "Gérer les serveurs" to "Gestionar servidores",
    "Actualiser" to "Actualizar",
    "Catalogue" to "Catálogo",
    "Bouquets" to "Paquetes",
    "Chaînes" to "Canales",
    "OK : regarder · ↑/↓ : chaînes · Retour : fermer" to "OK: ver · ↑/↓: canales · Atrás: cerrar",
    "RETOUR : bouquets · OK : liste des chaînes" to "ATRÁS: paquetes · OK: lista de canales",
    "Chaînes" to "Canales",
    "Películas" to "Películas",
    "Series" to "Series",
    "Événements sportifs" to "Eventos deportivos",
    "Application" to "Aplicación",
    "Lecteur IPTV · Xtream, Stalker, M3U" to "Reproductor IPTV · Xtream, Stalker, M3U",
    "Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes." to
        "Modo demo: añade un servidor en Ajustes para mostrar tus canales.",
    "Quitter l'application" to "Salir de la aplicación",
    "Langue" to "Idioma",
    "Thème" to "Tema",
    "Langue de l'application" to "Idioma de la aplicación",

    "Aucun programme en direct pour le moment." to "No hay ningún programa en directo por el momento.",
    "En directo ahora" to "En directo ahora",
    "Tout voir" to "Ver todo",
    "Mode démonstration" to "Modo demo",
    "DÉMO" to "DEMO",

    "%d élément(s) enregistré(s)" to "%d elemento(s) guardado(s)",
    "Aucun favori pour l'instant.\nAppuyez sur ★ dans Televisión ou A la carte." to
        "Aún no hay favoritos.\nPulsa ★ en Televisión o A la carta.",
    "Chaînes en direct" to "Canales en directo",
    "Retirer des favoris" to "Quitar de favoritos",

    "Aucun match détecté dans les chaînes." to "No se ha detectado ningún partido en los canales.",
    "%d affiche(s) · appuyez pour regarder" to "%d partido(s) · pulsa para ver",
    "Les matchs apparaissent ici dès qu'une chaîne\ncontient « Équipe A vs Équipe B »." to
        "Los partidos aparecen aquí en cuanto un canal\ncontiene «Equipo A vs Equipo B».",

    "Toutes les chaînes" to "Todos los canales",
    "%d chaîne(s)" to "%d canal(es)",
    "Aucune chaîne dans ce bouquet." to "Ningún canal en este paquete.",

    "Programme TV" to "Programa TV",
    "Aucun guide des programmes disponible." to "No hay guía de programas disponible.",
    "En directo" to "En directo",
    "À venir" to "A continuación",

    "Films et séries du catalogue (chargés par catégorie)" to
        "Películas y series del catálogo (cargadas por categoría)",
    "Aucun film dans cette catégorie." to "Ninguna película en esta categoría.",
    "Aucune série dans cette catégorie." to "Ninguna serie en esta categoría.",

    // Ficha de película
    "FILM" to "PELÍCULA",
    "Chargement du résumé…" to "Cargando sinopsis…",
    "Résumé indisponible pour ce film." to "Sinopsis no disponible para esta película.",
    "Distribution" to "Reparto",
    "Réalisation" to "Dirección",
    "Ajouter aux favoris" to "Añadir a favoritos",
    "Regarder" to "Ver",

    // Ficha de serie
    "SÉRIE" to "SERIE",
    "Chargement des épisodes…" to "Cargando episodios…",
    "Résumé indisponible pour cette série." to "Sinopsis no disponible para esta serie.",
    "Saison %d" to "Temporada %d",
    "%d saison(s)" to "%d temporada(s)",
    "%d épisode(s)" to "%d episodio(s)",

    // Acerca de
    "À propos" to "Acerca de",
    "À propos de SirNiya_TV" to "Acerca de SirNiya_TV",
    "Tout votre contenu IPTV, sur un seul écran." to "Todo tu contenido IPTV en una sola pantalla.",
    "SirNiya_TV est un lecteur IPTV complet pour Android : regardez vos chaînes en direct, vos films et vos séries depuis un serveur Xtream, un portail Stalker ou une liste M3U. Retrouvez le sport en direct, le guide des programmes, vos favoris et les fiches détaillées avant lecture, avec une interface pensée pour la télécommande et disponible en français, anglais, espagnol, allemand et arabe." to
        "SirNiya_TV es un reproductor IPTV completo para Android: mira canales en directo, películas y series desde un servidor Xtream, un portal Stalker o una lista M3U. Disfruta del deporte en directo, la guía de programas, tus favoritos y fichas detalladas antes de la reproducción, con una interfaz pensada para el mando y disponible en francés, inglés, español, árabe y alemán.",
    "FONCTIONNALITÉS" to "FUNCIONES",
    "Vos bouquets et chaînes en direct" to "Tus paquetes y canales en directo",
    "Films & Séries" to "Películas y series",
    "Affiches, résumés, casting et épisodes" to "Carteles, sinopsis, reparto y episodios",
    "Sport en direct" to "Deporte en directo",
    "Les matchs repérés dans vos chaînes" to "Partidos detectados en tus canales",
    "Vos contenus préférés en un geste" to "Tus contenidos favoritos en un toque",
    "Le guide des programmes (EPG)" to "La guía de programas (EPG)",
    "Toutes vos sources" to "Todas tus fuentes",
    "Ajoutez votre serveur, choisissez et regardez." to "Añade tu servidor, elige y mira.",
    "Rapide" to "Rápido",
    "Catalogue chargé par catégorie, sans ralentir." to "Catálogo cargado por categoría, sin ralentizar.",
    "Prêt pour la TV" to "Listo para TV",
    "Télécommande, focus coloré et Android TV." to "Mando, foco de color y Android TV.",
    "Conçu pour Android TV, tablette et téléphone · Mises à jour intégrées" to
        "Diseñado para Android TV, tablet y teléfono · Actualizaciones integradas",
    "Fermer" to "Cerrar",
    "Impossible de charger cette catégorie :\n%s" to "No se puede cargar esta categoría:\n%s",
    "Erreur : %s" to "Error: %s",
    "Aucun épisode disponible." to "Ningún episodio disponible.",

    "Réessayer" to "Reintentar",
    "Retour" to "Volver",
    "Le serveur a répondu HTTP %s" to "El servidor respondió HTTP %s",
    "Lecture impossible (%s)" to "Reproducción imposible (%s)",

    "← Retour" to "← Volver",
    "Serveurs" to "Servidores",
    "▣ Code QR" to "▣ Código QR",
    "+ Ajouter" to "+ Añadir",
    "Aucun serveur. Ajoutez un serveur Xtream, Stalker ou M3U." to
        "Ningún servidor. Añade un servidor Xtream, Stalker o M3U.",
    "+ Ajouter manuellement" to "+ Añadir manualmente",
    "▣ Scanner un code QR" to "▣ Escanear un código QR",
    "Modifier" to "Editar",
    "Supprimer" to "Eliminar",

    "Ajouter un serveur" to "Añadir un servidor",
    "Modifier le serveur" to "Editar servidor",
    "Type : %s" to "Tipo: %s",
    "Nom du serveur" to "Nombre del servidor",
    "Hôte (ex: http://exemple.tv:8080)" to "Host (ej: http://ejemplo.tv:8080)",
    "Nom d'utilisateur" to "Nombre de usuario",
    "Mot de passe" to "Contraseña",
    "URL du portail (ex: http://portail.tv/c/)" to "URL del portal (ej: http://portal.tv/c/)",
    "Adresse MAC (00:1A:79:XX:XX:XX)" to "Dirección MAC (00:1A:79:XX:XX:XX)",
    "URL de la playlist M3U" to "URL de la lista M3U",
    "URL EPG XMLTV (optionnel)" to "URL EPG XMLTV (opcional)",
    "Connexion OK" to "Conexión OK",
    "Activer" to "Activar",
    "Connexion OK · %s activé" to "Conexión OK · %s activado",
    "Récupérer" to "Recuperar",
    "Sauvegarde effectuée : %d serveur(s)." to "Copia guardada: %d servidor(es).",
    "Échec de la sauvegarde : %s" to "Error al guardar la copia: %s",
    "%d serveur(s) récupéré(s)." to "%d servidor(es) recuperado(s).",
    "Échec de la récupération : %s" to "Error al recuperar: %s",
    "Champs incomplets ou invalides" to "Campos incompletos o no válidos",
    "Test en cours…" to "Prueba en curso…",
    " · expire le %s" to " · caduca el %s",
    " · %s entrées" to " · %s entradas",
    " · %s connexion(s) max" to " · %s conexión(es) máx.",
    "Échec : %s" to "Error: %s",
    "Tester la connexion" to "Probar conexión",
    "Enregistrer" to "Guardar",

    "Ajouter par code QR" to "Añadir por código QR",
    "Scannez le QR fourni par votre fournisseur IPTV" to
        "Escanea el QR facilitado por tu proveedor IPTV",
    "Placez le code QR dans le cadre" to "Coloca el código QR en el marco",
    "Aucune caméra détectée sur cet appareil." to "No se ha detectado ninguna cámara en este dispositivo.",
    "Autorisez la caméra pour scanner un code QR." to "Permite la cámara para escanear un código QR.",
    "Vous pouvez aussi importer une capture d'écran ou une photo du code." to
        "También puedes importar una captura de pantalla o una foto del código.",
    "Autoriser la caméra" to "Permitir cámara",
    "Analyse…" to "Analizando…",
    "Choisir une image" to "Elegir una imagen",
    "Analyse de l'image…" to "Analizando la imagen…",
    "Saisir manuellement" to "Introducir manualmente",
    "Serveur détecté" to "Servidor detectado",
    "Ajouter" to "Añadir",
    "Scanner à nouveau" to "Escanear de nuevo",
    "Accès caméra refusé. Utilisez « Choisir une image »." to
        "Acceso a la cámara denegado. Usa «Elegir una imagen».",
    "Code QR illisible." to "Código QR ilegible.",
    "Aucun code QR détecté dans cette image." to "No se ha detectado ningún código QR en esta imagen.",
    "Image illisible : %s" to "Imagen ilegible: %s",
    "Caméra indisponible : %s" to "Cámara no disponible: %s",
    "Hôte : %s" to "Host: %s",
    "Utilisateur : %s" to "Usuario: %s",
    "Mot de passe : ••••" to "Contraseña: ••••",
    "Portail : %s" to "Portal: %s",
    "MAC : %s" to "MAC: %s",
    "Playlist : %s" to "Lista: %s",
    "EPG : %s" to "EPG: %s",

    "Ajouter des serveurs" to "Añadir servidores",
    "Scannez le code avec un téléphone, une tablette ou une TV Android" to
        "Escanea el código con un teléfono, una tablet o una TV Android",
    "Lien copié" to "Enlace copiado",
    "Scanner un QR de fournisseur" to "Escanear un QR del proveedor",
    "Réseau local indisponible" to "Red local no disponible",
    "Connectez cet appareil au Wi-Fi ou à Ethernet, puis réessayez. Le téléphone qui scanne le code doit être sur le même réseau." to
        "Conecta este dispositivo a Wi-Fi o Ethernet y vuelve a intentarlo. El teléfono que escanea el código debe estar en la misma red.",
    "Vous pouvez aussi utiliser « Saisir manuellement »." to
        "También puedes usar «Introducir manualmente».",
    "Portail actif sur le réseau local" to "Portal activo en la red local",
    "Scannez ce code QR puis remplissez le formulaire depuis l'autre appareil." to
        "Escanea este código QR y rellena el formulario desde el otro dispositivo.",
    "Copier le lien" to "Copiar enlace",
    "1. Scannez le QR avec un téléphone, une tablette ou une TV Android.\n2. Choisissez Xtream, Stalker ou M3U et saisissez vos identifiants.\n3. Validez : le serveur apparaît ici et devient actif." to
        "1. Escanea el QR con un teléfono, una tablet o una TV Android.\n2. Elige Xtream, Stalker o M3U e introduce tus credenciales.\n3. Confirma: el servidor aparece aquí y se activa.",
    "Code QR du portail d'ajout de serveurs" to "Código QR del portal para añadir servidores",

    "Lecteur IPTV — Xtream · Stalker · M3U" to "Reproductor IPTV — Xtream · Stalker · M3U",

    "Installer la mise à jour" to "Instalar la actualización",
    "Cette mise à jour est obligatoire pour continuer." to "Esta actualización es obligatoria para continuar.",
    "Plus tard (24 h)" to "Más tarde (24 h)",
    "Ignorer cette version" to "Ignorar esta versión",
    "Téléchargement de l'APK…" to "Descargando el APK…",
    "Connexion au serveur…" to "Conectando al servidor…",
    "Ne fermez pas l'application pendant le téléchargement." to
        "No cierres la aplicación durante la descarga.",
    "Le fichier est téléchargé et vérifié. Android va afficher sa propre confirmation d'installation." to
        "El archivo se ha descargado y verificado. Android mostrará su propia confirmación de instalación.",
    "Installer maintenant" to "Instalar ahora",
    "Mise à jour prête" to "Actualización lista",
    "Mise à jour interrompue" to "Actualización interrumpida",
    "Mise à jour disponible" to "Actualización disponible",
    "SirNiya_TV %s · installée : v%s" to "SirNiya_TV %s · instalada: v%s",
    "NOUVEAUTÉS" to "NOVEDADES",
    "Améliorations et corrections diverses." to "Mejoras y correcciones varias.",
    "Mo" to "MB",
    "Ko" to "KB",
    "Ouvrez les réglages et autorisez l'installation pour SirNiya_TV." to
        "Abre los ajustes y permite la instalación para SirNiya_TV.",
    "Impossible d'ouvrir l'installateur Android." to "No se puede abrir el instalador de Android.",
    "Autorisez « Installer des applis inconnues » pour SirNiya_TV, puis réessayez." to
        "Permite «Instalar apps desconocidas» para SirNiya_TV y vuelve a intentarlo.",
    "Téléchargement impossible." to "Descarga imposible.",
    "nouvelle version" to "nueva versión",

    "● EN DIRECT" to "● EN DIRECTO",
    "▶  Regarder" to "▶  Ver",
    "● LIVE" to "● EN VIVO",

    "Impossible de remplacer l'ancien fichier téléchargé." to "No se puede reemplazar el archivo descargado anteriormente.",
    "Téléchargement refusé (%s)." to "Descarga rechazada (%s).",
    "Réponse vide." to "Respuesta vacía.",
    "Fichier corrompu (contrôle SHA-256 échoué)." to "Archivo dañado (falló la verificación SHA-256).",
    "Le fichier publié ne correspond pas à la version annoncée (APK : %s, attendu : %s). Vérifiez l'APK sur GitHub, puis réessayez." to
        "El archivo publicado no coincide con la versión anunciada (APK: %s, esperado: %s). Verifica el APK en GitHub e inténtalo de nuevo.",
)

internal val AR: Map<String, String> = mapOf(
    // متابعة المشاهدة
    "Continuer à regarder" to "متابعة المشاهدة",
    "Reprendre" to "استئناف",
    "reste %d min" to "متبقي %d د",
    "Effacer" to "حذف",
    "Activer" to "تفعيل",
    "Connexion OK · %s activé" to "اتصال ناجح · تم تفعيل %s",
    "Récupérer" to "استعادة",
    "Sauvegarde effectuée : %d serveur(s)." to "تم حفظ النسخة الاحتياطية: %d خادم.",
    "Échec de la sauvegarde : %s" to "فشل حفظ النسخة الاحتياطية: %s",
    "%d serveur(s) récupéré(s)." to "تمت استعادة %d خادم.",
    "Échec de la récupération : %s" to "فشل الاستعادة: %s",
    // التحديثات
    "Mettre à jour l'application" to "تحديث التطبيق",
    "Mettre à jour liste Serveur" to "تحديث قائمة الخوادم",
    "%d serveur(s) ajouté(s) depuis la liste en ligne." to "تمت إضافة %d خادم(خوادم) من القائمة عبر الإنترنت.",
    "Échec de la mise à jour de la liste : %s" to "فشل تحديث القائمة: %s",
    "SirNiya_TV est déjà à jour." to "SirNiya_TV محدث بالفعل.",
    "Impossible de vérifier les mises à jour. Réessayez plus tard." to
        "تعذر التحقق من التحديثات. أعد المحاولة لاحقًا.",
    "Impossible de vérifier les mises à jour. Vérifiez la connexion Internet." to
        "تعذر التحقق من التحديثات. تحقق من اتصال الإنترنت.",
    // التنقل
    "Inicio" to "الرئيسية",
    "Deporte en directo" to "رياضة مباشرة",
    "Televisión" to "التلفزيون",
    "Próximamente" to "قريباً",
    "A la carte" to "حسب الطلب",
    // ترقيم الصفحات
    "‹ Page précédente" to "‹ الصفحة السابقة",
    "Page suivante ›" to "الصفحة التالية ›",
    "Page %d / %d" to "الصفحة %d / %d",
    "%d titre(s)" to "%d عنوان",
    "Favoris" to "المفضلة",
    "Ajustes" to "الإعدادات",
    "Deporte" to "رياضة",
    "Próx." to "قريباً",
    "Exit" to "خروج",

    "Quitter SirNiya_TV ?" to "الخروج من SirNiya_TV؟",
    "L'application va se fermer." to "سيتم إغلاق التطبيق.",
    "Quitter" to "خروج",
    "Annuler" to "إلغاء",

    "Serveur, catalogue et application" to "الخادم والكتالوج والتطبيق",
    "Serveur actif" to "الخادم النشط",
    "Aucun serveur — mode démonstration" to "لا يوجد خادم — وضع العرض",
    "Gérer les serveurs" to "إدارة الخوادم",
    "Actualiser" to "تحديث",
    "Catalogue" to "الكتالوج",
    "Bouquets" to "الباقات",
    "Chaînes" to "القنوات",
    "OK : regarder · ↑/↓ : chaînes · Retour : fermer" to "OK: مشاهدة · ↑/↓: القنوات · رجوع: إغلاق",
    "RETOUR : bouquets · OK : liste des chaînes" to "رجوع: الباقات · OK: قائمة القنوات",
    "Chaînes" to "القنوات",
    "Películas" to "أفلام",
    "Series" to "مسلسلات",
    "Événements sportifs" to "أحداث رياضية",
    "Application" to "التطبيق",
    "Lecteur IPTV · Xtream, Stalker, M3U" to "مشغل IPTV · Xtream, Stalker, M3U",
    "Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes." to
        "وضع العرض: أضف خادماً في الإعدادات لعرض قنواتك.",
    "Quitter l'application" to "الخروج من التطبيق",
    "Langue" to "اللغة",
    "Thème" to "السمة",
    "Langue de l'application" to "لغة التطبيق",

    "Aucun programme en direct pour le moment." to "لا يوجد برنامج مباشر حالياً.",
    "En directo ahora" to "مباشر الآن",
    "Tout voir" to "عرض الكل",
    "Mode démonstration" to "وضع العرض",
    "DÉMO" to "عرض",

    "%d élément(s) enregistré(s)" to "%d عنصر محفوظ",
    "Aucun favori pour l'instant.\nAppuyez sur ★ dans Televisión ou A la carte." to
        "لا توجد مفضلات بعد.\nاضغط ★ في التلفزيون أو حسب الطلب.",
    "Chaînes en direct" to "قنوات مباشرة",
    "Retirer des favoris" to "إزالة من المفضلة",

    "Aucun match détecté dans les chaînes." to "لم يتم العثور على أي مباراة في القنوات.",
    "%d affiche(s) · appuyez pour regarder" to "%d مباراة · اضغط للمشاهدة",
    "Les matchs apparaissent ici dès qu'une chaîne\ncontient « Équipe A vs Équipe B »." to
        "تظهر المباريات هنا بمجرد أن تحتوي قناة\nعلى «فريق أ ضد فريق ب».",

    "Toutes les chaînes" to "كل القنوات",
    "%d chaîne(s)" to "%d قناة",
    "Aucune chaîne dans ce bouquet." to "لا توجد قناة في هذه الباقة.",

    "Programme TV" to "دليل التلفزيون",
    "Aucun guide des programmes disponible." to "لا يوجد دليل برامج متاح.",
    "En directo" to "مباشر",
    "À venir" to "قادم",

    "Films et séries du catalogue (chargés par catégorie)" to
        "أفلام ومسلسلات من الكتالوج (تُحمَّل حسب الفئة)",
    "Aucun film dans cette catégorie." to "لا يوجد فيلم في هذه الفئة.",
    "Aucune série dans cette catégorie." to "لا يوجد مسلسل في هذه الفئة.",

    // بطاقة الفيلم
    "FILM" to "فيلم",
    "Chargement du résumé…" to "جارٍ تحميل الملخص…",
    "Résumé indisponible pour ce film." to "الملخص غير متوفر لهذا الفيلم.",
    "Distribution" to "طاقم التمثيل",
    "Réalisation" to "الإخراج",
    "Ajouter aux favoris" to "إضافة إلى المفضلة",
    "Regarder" to "مشاهدة",

    // بطاقة المسلسل
    "SÉRIE" to "مسلسل",
    "Chargement des épisodes…" to "جارٍ تحميل الحلقات…",
    "Résumé indisponible pour cette série." to "الملخص غير متوفر لهذا المسلسل.",
    "Saison %d" to "الموسم %d",
    "%d saison(s)" to "%d موسم",
    "%d épisode(s)" to "%d حلقة",

    // حول التطبيق
    "À propos" to "حول",
    "À propos de SirNiya_TV" to "حول SirNiya_TV",
    "Tout votre contenu IPTV, sur un seul écran." to "كل محتوى IPTV الخاص بك على شاشة واحدة.",
    "SirNiya_TV est un lecteur IPTV complet pour Android : regardez vos chaînes en direct, vos films et vos séries depuis un serveur Xtream, un portail Stalker ou une liste M3U. Retrouvez le sport en direct, le guide des programmes, vos favoris et les fiches détaillées avant lecture, avec une interface pensée pour la télécommande et disponible en français, anglais, espagnol, allemand et arabe." to
        "SirNiya_TV مشغل IPTV كامل لأندرويد: شاهد القنوات المباشرة والأفلام والمسلسلات من خادم Xtream أو بوابة Stalker أو قائمة M3U. استمتع بالرياضة المباشرة ودليل البرامج ومفضلتك وبطاقات مفصلة قبل التشغيل، بواجهة مصممة لجهاز التحكم وعن بعد ومتوفرة بالفرنسية والإنجليزية والإسبانية والعربية والألمانية.",
    "FONCTIONNALITÉS" to "الميزات",
    "Vos bouquets et chaînes en direct" to "باقاتك وقنواتك المباشرة",
    "Films & Séries" to "أفلام ومسلسلات",
    "Affiches, résumés, casting et épisodes" to "الملصقات والملخصات وطاقم التمثيل والحلقات",
    "Sport en direct" to "رياضة مباشرة",
    "Les matchs repérés dans vos chaînes" to "المباريات المكتشفة في قنواتك",
    "Vos contenus préférés en un geste" to "محتواك المفضل بلمسة واحدة",
    "Le guide des programmes (EPG)" to "دليل البرامج (EPG)",
    "Toutes vos sources" to "كل مصادرك",
    "Ajoutez votre serveur, choisissez et regardez." to "أضف خادمك، اختر وشاهد.",
    "Rapide" to "سريع",
    "Catalogue chargé par catégorie, sans ralentir." to "الكتالوج يُحمَّل حسب الفئة دون إبطاء.",
    "Prêt pour la TV" to "جاهز للتلفزيون",
    "Télécommande, focus coloré et Android TV." to "جهاز التحكم والتركيز الملون وAndroid TV.",
    "Conçu pour Android TV, tablette et téléphone · Mises à jour intégrées" to
        "مصمم لأندرويد TV والجهاز اللوحي والهاتف · تحديثات مدمجة",
    "Fermer" to "إغلاق",
    "Impossible de charger cette catégorie :\n%s" to "تعذر تحميل هذه الفئة:\n%s",
    "Erreur : %s" to "خطأ: %s",
    "Aucun épisode disponible." to "لا توجد حلقة متاحة.",

    "Réessayer" to "إعادة المحاولة",
    "Retour" to "رجوع",
    "Le serveur a répondu HTTP %s" to "أعاد الخادم HTTP %s",
    "Lecture impossible (%s)" to "تعذر التشغيل (%s)",

    "← Retour" to "← رجوع",
    "Serveurs" to "الخوادم",
    "▣ Code QR" to "▣ رمز QR",
    "+ Ajouter" to "+ إضافة",
    "Aucun serveur. Ajoutez un serveur Xtream, Stalker ou M3U." to
        "لا يوجد خادم. أضف خادم Xtream أو Stalker أو M3U.",
    "+ Ajouter manuellement" to "+ إضافة يدوياً",
    "▣ Scanner un code QR" to "▣ مسح رمز QR",
    "Modifier" to "تعديل",
    "Supprimer" to "حذف",

    "Ajouter un serveur" to "إضافة خادم",
    "Modifier le serveur" to "تعديل الخادم",
    "Type : %s" to "النوع: %s",
    "Nom du serveur" to "اسم الخادم",
    "Hôte (ex: http://exemple.tv:8080)" to "المضيف (مثال: http://example.tv:8080)",
    "Nom d'utilisateur" to "اسم المستخدم",
    "Mot de passe" to "كلمة المرور",
    "URL du portail (ex: http://portail.tv/c/)" to "رابط البوابة (مثال: http://portal.tv/c/)",
    "Adresse MAC (00:1A:79:XX:XX:XX)" to "عنوان MAC (00:1A:79:XX:XX:XX)",
    "URL de la playlist M3U" to "رابط قائمة M3U",
    "URL EPG XMLTV (optionnel)" to "رابط EPG XMLTV (اختياري)",
    "Connexion OK" to "الاتصال ناجح",
    "Champs incomplets ou invalides" to "حقول غير مكتملة أو غير صالحة",
    "Test en cours…" to "جارٍ الاختبار…",
    " · expire le %s" to " · ينتهي في %s",
    " · %s entrées" to " · %s مدخلات",
    " · %s connexion(s) max" to " · %s اتصال أقصى",
    "Échec : %s" to "فشل: %s",
    "Tester la connexion" to "اختبار الاتصال",
    "Enregistrer" to "حفظ",

    "Ajouter par code QR" to "إضافة عبر رمز QR",
    "Scannez le QR fourni par votre fournisseur IPTV" to
        "امسح رمز QR الذي يقدمه مزود IPTV",
    "Placez le code QR dans le cadre" to "ضع رمز QR داخل الإطار",
    "Aucune caméra détectée sur cet appareil." to "لم يتم العثور على كاميرا في هذا الجهاز.",
    "Autorisez la caméra pour scanner un code QR." to "اسمح بالوصول إلى الكاميرا لمسح رمز QR.",
    "Vous pouvez aussi importer une capture d'écran ou une photo du code." to
        "يمكنك أيضاً استيراد لقطة شاشة أو صورة للرمز.",
    "Autoriser la caméra" to "السماح بالكاميرا",
    "Analyse…" to "جارٍ التحليل…",
    "Choisir une image" to "اختيار صورة",
    "Analyse de l'image…" to "جارٍ تحليل الصورة…",
    "Saisir manuellement" to "إدخال يدوي",
    "Serveur détecté" to "تم العثور على خادم",
    "Ajouter" to "إضافة",
    "Scanner à nouveau" to "مسح مرة أخرى",
    "Accès caméra refusé. Utilisez « Choisir une image »." to
        "تم رفض الوصول إلى الكاميرا. استخدم «اختيار صورة».",
    "Code QR illisible." to "رمز QR غير مقروء.",
    "Aucun code QR détecté dans cette image." to "لم يتم العثور على رمز QR في هذه الصورة.",
    "Image illisible : %s" to "صورة غير مقروءة: %s",
    "Caméra indisponible : %s" to "الكاميرا غير متاحة: %s",
    "Hôte : %s" to "المضيف: %s",
    "Utilisateur : %s" to "المستخدم: %s",
    "Mot de passe : ••••" to "كلمة المرور: ••••",
    "Portail : %s" to "البوابة: %s",
    "MAC : %s" to "MAC: %s",
    "Playlist : %s" to "قائمة التشغيل: %s",
    "EPG : %s" to "EPG: %s",

    "Ajouter des serveurs" to "إضافة خوادم",
    "Scannez le code avec un téléphone, une tablette ou une TV Android" to
        "امسح الرمز باستخدام هاتف أو جهاز لوحي أو تلفزيون أندرويد",
    "Lien copié" to "تم نسخ الرابط",
    "Scanner un QR de fournisseur" to "مسح رمز QR للمزود",
    "Réseau local indisponible" to "الشبكة المحلية غير متاحة",
    "Connectez cet appareil au Wi-Fi ou à Ethernet, puis réessayez. Le téléphone qui scanne le code doit être sur le même réseau." to
        "وصّل هذا الجهاز بشبكة Wi-Fi أو Ethernet ثم أعد المحاولة. يجب أن يكون الهاتف الذي يمسح الرمز على نفس الشبكة.",
    "Vous pouvez aussi utiliser « Saisir manuellement »." to
        "يمكنك أيضاً استخدام «إدخال يدوي».",
    "Portail actif sur le réseau local" to "البوابة نشطة على الشبكة المحلية",
    "Scannez ce code QR puis remplissez le formulaire depuis l'autre appareil." to
        "امسح رمز QR هذا ثم املأ النموذج من الجهاز الآخر.",
    "Copier le lien" to "نسخ الرابط",
    "1. Scannez le QR avec un téléphone, une tablette ou une TV Android.\n2. Choisissez Xtream, Stalker ou M3U et saisissez vos identifiants.\n3. Validez : le serveur apparaît ici et devient actif." to
        "1. امسح رمز QR بهاتف أو جهاز لوحي أو تلفزيون أندرويد.\n2. اختر Xtream أو Stalker أو M3U وأدخل بياناتك.\n3. أكّد: يظهر الخادم هنا ويصبح نشطاً.",
    "Code QR du portail d'ajout de serveurs" to "رمز QR لبوابة إضافة الخوادم",

    "Lecteur IPTV — Xtream · Stalker · M3U" to "مشغل IPTV — Xtream · Stalker · M3U",

    "Installer la mise à jour" to "تثبيت التحديث",
    "Cette mise à jour est obligatoire pour continuer." to "هذا التحديث مطلوب للمتابعة.",
    "Plus tard (24 h)" to "لاحقاً (24 ساعة)",
    "Ignorer cette version" to "تجاهل هذا الإصدار",
    "Téléchargement de l'APK…" to "جارٍ تنزيل APK…",
    "Connexion au serveur…" to "جارٍ الاتصال بالخادم…",
    "Ne fermez pas l'application pendant le téléchargement." to
        "لا تغلق التطبيق أثناء التنزيل.",
    "Le fichier est téléchargé et vérifié. Android va afficher sa propre confirmation d'installation." to
        "تم تنزيل الملف والتحقق منه. سيعرض أندرويد تأكيد التثبيت الخاص به.",
    "Installer maintenant" to "تثبيت الآن",
    "Mise à jour prête" to "التحديث جاهز",
    "Mise à jour interrompue" to "تمت مقاطعة التحديث",
    "Mise à jour disponible" to "تحديث متاح",
    "SirNiya_TV %s · installée : v%s" to "SirNiya_TV %s · المثبت: v%s",
    "NOUVEAUTÉS" to "الجديد",
    "Améliorations et corrections diverses." to "تحسينات وإصلاحات متنوعة.",
    "Mo" to "ميغابايت",
    "Ko" to "كيلوبايت",
    "Ouvrez les réglages et autorisez l'installation pour SirNiya_TV." to
        "افتح الإعدادات واسمح بالتثبيت لـ SirNiya_TV.",
    "Impossible d'ouvrir l'installateur Android." to "تعذر فتح مثبّت أندرويد.",
    "Autorisez « Installer des applis inconnues » pour SirNiya_TV, puis réessayez." to
        "اسمح بـ «تثبيت تطبيقات غير معروفة» لـ SirNiya_TV ثم أعد المحاولة.",
    "Téléchargement impossible." to "تعذر التنزيل.",
    "nouvelle version" to "إصدار جديد",

    "● EN DIRECT" to "● مباشر الآن",
    "▶  Regarder" to "▶  مشاهدة",
    "● LIVE" to "● مباشر",

    "Impossible de remplacer l'ancien fichier téléchargé." to "تعذر استبدال الملف الذي تم تنزيله سابقاً.",
    "Téléchargement refusé (%s)." to "تم رفض التنزيل (%s).",
    "Réponse vide." to "استجابة فارغة.",
    "Fichier corrompu (contrôle SHA-256 échoué)." to "ملف تالف (فشل التحقق من SHA-256).",
    "Le fichier publié ne correspond pas à la version annoncée (APK : %s, attendu : %s). Vérifiez l'APK sur GitHub, puis réessayez." to
        "الملف المنشور لا يطابق الإصدار المعلن (APK: %s، المتوقع: %s). تحقق من APK على GitHub ثم أعد المحاولة.",
)

internal val DE: Map<String, String> = mapOf(
    // Weiterschauen
    "Continuer à regarder" to "Weiterschauen",
    "Reprendre" to "Fortsetzen",
    "reste %d min" to "noch %d Min.",
    "Effacer" to "Löschen",
    // Updates
    "Mettre à jour l'application" to "App aktualisieren",
    "Mettre à jour liste Serveur" to "Serverliste aktualisieren",
    "%d serveur(s) ajouté(s) depuis la liste en ligne." to "%d Server aus der Online-Liste hinzugefügt.",
    "Échec de la mise à jour de la liste : %s" to "Aktualisierung der Liste fehlgeschlagen: %s",
    "SirNiya_TV est déjà à jour." to "SirNiya_TV ist bereits aktuell.",
    "Impossible de vérifier les mises à jour. Réessayez plus tard." to
        "Updates konnten nicht geprüft werden. Versuche es später erneut.",
    "Impossible de vérifier les mises à jour. Vérifiez la connexion Internet." to
        "Updates konnten nicht geprüft werden. Prüfe deine Internetverbindung.",
    // Navigation
    "Inicio" to "Start",
    "Deporte en directo" to "Live-Sport",
    "Televisión" to "Fernsehen",
    "Próximamente" to "Demnächst",
    "A la carte" to "Auf Abruf",
    // Seitenumbruch
    "‹ Page précédente" to "‹ Vorherige Seite",
    "Page suivante ›" to "Nächste Seite ›",
    "Page %d / %d" to "Seite %d / %d",
    "%d titre(s)" to "%d Titel",
    "Favoris" to "Favoriten",
    "Ajustes" to "Einstellungen",
    "Deporte" to "Sport",
    "Próx." to "Bald",
    "Exit" to "Beenden",

    // MainShell
    "Quitter SirNiya_TV ?" to "SirNiya_TV beenden?",
    "L'application va se fermer." to "Die App wird geschlossen.",
    "Quitter" to "Beenden",
    "Annuler" to "Abbrechen",

    // Einstellungen
    "Serveur, catalogue et application" to "Server, Katalog und App",
    "Serveur actif" to "Aktiver Server",
    "Aucun serveur — mode démonstration" to "Kein Server — Demo-Modus",
    "Gérer les serveurs" to "Server verwalten",
    "Actualiser" to "Aktualisieren",
    "Catalogue" to "Katalog",
    "Bouquets" to "Pakete",
    "Chaînes" to "Sender",
    "OK : regarder · ↑/↓ : chaînes · Retour : fermer" to "OK: ansehen · ↑/↓: Sender · Zurück: schließen",
    "RETOUR : bouquets · OK : liste des chaînes" to "ZURÜCK: Bouquets · OK: Senderliste",
    "Chaînes" to "Sender",
    "Películas" to "Filme",
    "Series" to "Serien",
    "Événements sportifs" to "Sportereignisse",
    "Application" to "App",
    "Lecteur IPTV · Xtream, Stalker, M3U" to "IPTV-Player · Xtream, Stalker, M3U",
    "Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes." to
        "Demo-Modus: Fügen Sie in den Einstellungen einen Server hinzu, um Ihre Sender anzuzeigen.",
    "Quitter l'application" to "App beenden",
    "Langue" to "Sprache",
    "Thème" to "Thema",
    "Langue de l'application" to "App-Sprache",

    // Start
    "Aucun programme en direct pour le moment." to "Derzeit keine Live-Sendung.",
    "En directo ahora" to "Jetzt live",
    "Tout voir" to "Alle ansehen",
    "Mode démonstration" to "Demo-Modus",
    "DÉMO" to "DEMO",

    // Favoriten
    "%d élément(s) enregistré(s)" to "%d gespeicherte(s) Element(e)",
    "Aucun favori pour l'instant.\nAppuyez sur ★ dans Televisión ou A la carte." to
        "Noch keine Favoriten.\nTippen Sie auf ★ in Fernsehen oder Auf Abruf.",
    "Chaînes en direct" to "Live-Sender",
    "Retirer des favoris" to "Aus Favoriten entfernen",

    // Sport
    "Aucun match détecté dans les chaînes." to "Kein Spiel in den Sendern erkannt.",
    "%d affiche(s) · appuyez pour regarder" to "%d Spiel(e) · zum Ansehen tippen",
    "Les matchs apparaissent ici dès qu'une chaîne\ncontient « Équipe A vs Équipe B »." to
        "Spiele erscheinen hier, sobald ein Sender\n„Team A vs Team B“ enthält.",

    // Fernsehen
    "Toutes les chaînes" to "Alle Sender",
    "%d chaîne(s)" to "%d Sender",
    "Aucune chaîne dans ce bouquet." to "Kein Sender in diesem Paket.",

    // Demnächst
    "Programme TV" to "TV-Programm",
    "Aucun guide des programmes disponible." to "Kein Programmführer verfügbar.",
    "En directo" to "Live",
    "À venir" to "Demnächst",

    // Auf Abruf
    "Films et séries du catalogue (chargés par catégorie)" to
        "Filme und Serien aus dem Katalog (nach Kategorie geladen)",
    "Aucun film dans cette catégorie." to "Kein Film in dieser Kategorie.",
    "Aucune série dans cette catégorie." to "Keine Serie in dieser Kategorie.",

    // Filmdetail
    "FILM" to "FILM",
    "Chargement du résumé…" to "Zusammenfassung wird geladen…",
    "Résumé indisponible pour ce film." to "Zusammenfassung für diesen Film nicht verfügbar.",
    "Distribution" to "Besetzung",
    "Réalisation" to "Regie",
    "Ajouter aux favoris" to "Zu Favoriten hinzufügen",
    "Regarder" to "Ansehen",

    // Seriendetail
    "SÉRIE" to "SERIE",
    "Chargement des épisodes…" to "Episoden werden geladen…",
    "Résumé indisponible pour cette série." to "Zusammenfassung für diese Serie nicht verfügbar.",
    "Saison %d" to "Staffel %d",
    "%d saison(s)" to "%d Staffel(n)",
    "%d épisode(s)" to "%d Episode(n)",

    // Über SirNiya_TV
    "À propos" to "Über",
    "À propos de SirNiya_TV" to "Über SirNiya_TV",
    "Tout votre contenu IPTV, sur un seul écran." to "Alle Ihre IPTV-Inhalte auf einem Bildschirm.",
    "SirNiya_TV est un lecteur IPTV complet pour Android : regardez vos chaînes en direct, vos films et vos séries depuis un serveur Xtream, un portail Stalker ou une liste M3U. Retrouvez le sport en direct, le guide des programmes, vos favoris et les fiches détaillées avant lecture, avec une interface pensée pour la télécommande et disponible en français, anglais, espagnol, allemand et arabe." to
        "SirNiya_TV ist ein vollständiger IPTV-Player für Android: Sehen Sie Live-Sender, Filme und Serien von einem Xtream-Server, einem Stalker-Portal oder einer M3U-Liste. Genießen Sie Live-Sport, den Programmführer, Ihre Favoriten und detaillierte Seiten vor der Wiedergabe – mit einer für die Fernbedienung optimierten Oberfläche, verfügbar in Französisch, Englisch, Spanisch, Arabisch und Deutsch.",
    "FONCTIONNALITÉS" to "FUNKTIONEN",
    "Vos bouquets et chaînes en direct" to "Ihre Pakete und Live-Sender",
    "Films & Séries" to "Filme & Serien",
    "Affiches, résumés, casting et épisodes" to "Poster, Zusammenfassungen, Besetzung und Episoden",
    "Sport en direct" to "Live-Sport",
    "Les matchs repérés dans vos chaînes" to "In Ihren Sendern erkannte Spiele",
    "Vos contenus préférés en un geste" to "Ihre Lieblingsinhalte mit einem Tipp",
    "Le guide des programmes (EPG)" to "Der Programmführer (EPG)",
    "Toutes vos sources" to "Alle Ihre Quellen",
    "Ajoutez votre serveur, choisissez et regardez." to "Server hinzufügen, auswählen und ansehen.",
    "Rapide" to "Schnell",
    "Catalogue chargé par catégorie, sans ralentir." to "Katalog nach Kategorie geladen, ohne Verzögerung.",
    "Prêt pour la TV" to "TV-bereit",
    "Télécommande, focus coloré et Android TV." to "Fernbedienung, farbiger Fokus und Android TV.",
    "Conçu pour Android TV, tablette et téléphone · Mises à jour intégrées" to
        "Für Android TV, Tablet und Smartphone entwickelt · Integrierte Updates",
    "Fermer" to "Schließen",
    "Impossible de charger cette catégorie :\n%s" to "Diese Kategorie konnte nicht geladen werden:\n%s",
    "Erreur : %s" to "Fehler: %s",
    "Aucun épisode disponible." to "Keine Episode verfügbar.",

    // Player
    "Réessayer" to "Erneut versuchen",
    "Retour" to "Zurück",
    "Le serveur a répondu HTTP %s" to "Der Server antwortete mit HTTP %s",
    "Lecture impossible (%s)" to "Wiedergabe fehlgeschlagen (%s)",

    // Server
    "← Retour" to "← Zurück",
    "Serveurs" to "Server",
    "▣ Code QR" to "▣ QR-Code",
    "+ Ajouter" to "+ Hinzufügen",
    "Aucun serveur. Ajoutez un serveur Xtream, Stalker ou M3U." to
        "Kein Server. Fügen Sie einen Xtream-, Stalker- oder M3U-Server hinzu.",
    "+ Ajouter manuellement" to "+ Manuell hinzufügen",
    "▣ Scanner un code QR" to "▣ QR-Code scannen",
    "Modifier" to "Bearbeiten",
    "Supprimer" to "Löschen",

    // Server bearbeiten
    "Ajouter un serveur" to "Server hinzufügen",
    "Modifier le serveur" to "Server bearbeiten",
    "Type : %s" to "Typ: %s",
    "Nom du serveur" to "Servername",
    "Hôte (ex: http://exemple.tv:8080)" to "Host (z. B. http://beispiel.tv:8080)",
    "Nom d'utilisateur" to "Benutzername",
    "Mot de passe" to "Passwort",
    "URL du portail (ex: http://portail.tv/c/)" to "Portal-URL (z. B. http://portal.tv/c/)",
    "Adresse MAC (00:1A:79:XX:XX:XX)" to "MAC-Adresse (00:1A:79:XX:XX:XX)",
    "URL de la playlist M3U" to "M3U-Playlist-URL",
    "URL EPG XMLTV (optionnel)" to "XMLTV-EPG-URL (optional)",
    "Connexion OK" to "Verbindung OK",
    "Activer" to "Aktivieren",
    "Connexion OK · %s activé" to "Verbindung OK · %s aktiviert",
    "Récupérer" to "Wiederherstellen",
    "Sauvegarde effectuée : %d serveur(s)." to "Sicherung gespeichert: %d Server.",
    "Échec de la sauvegarde : %s" to "Sicherung fehlgeschlagen: %s",
    "%d serveur(s) récupéré(s)." to "%d Server wiederhergestellt.",
    "Échec de la récupération : %s" to "Wiederherstellung fehlgeschlagen: %s",
    "Champs incomplets ou invalides" to "Unvollständige oder ungültige Felder",
    "Test en cours…" to "Test läuft…",
    " · expire le %s" to " · läuft ab am %s",
    " · %s entrées" to " · %s Einträge",
    " · %s connexion(s) max" to " · max. %s Verbindung(en)",
    "Échec : %s" to "Fehlgeschlagen: %s",
    "Tester la connexion" to "Verbindung testen",
    "Enregistrer" to "Speichern",

    // QR-Code
    "Ajouter par code QR" to "Per QR-Code hinzufügen",
    "Scannez le QR fourni par votre fournisseur IPTV" to
        "Scannen Sie den QR-Code Ihres IPTV-Anbieters",
    "Placez le code QR dans le cadre" to "Legen Sie den QR-Code in den Rahmen",
    "Aucune caméra détectée sur cet appareil." to "Keine Kamera auf diesem Gerät erkannt.",
    "Autorisez la caméra pour scanner un code QR." to "Erlauben Sie den Kamerazugriff, um einen QR-Code zu scannen.",
    "Vous pouvez aussi importer une capture d'écran ou une photo du code." to
        "Sie können auch einen Screenshot oder ein Foto des Codes importieren.",
    "Autoriser la caméra" to "Kamera erlauben",
    "Analyse…" to "Analyse…",
    "Choisir une image" to "Bild auswählen",
    "Analyse de l'image…" to "Bild wird analysiert…",
    "Saisir manuellement" to "Manuell eingeben",
    "Serveur détecté" to "Server erkannt",
    "Ajouter" to "Hinzufügen",
    "Scanner à nouveau" to "Erneut scannen",
    "Accès caméra refusé. Utilisez « Choisir une image »." to
        "Kamerazugriff verweigert. Verwenden Sie „Bild auswählen“.",
    "Code QR illisible." to "QR-Code unlesbar.",
    "Aucun code QR détecté dans cette image." to "Kein QR-Code in diesem Bild erkannt.",
    "Image illisible : %s" to "Bild unlesbar: %s",
    "Caméra indisponible : %s" to "Kamera nicht verfügbar: %s",
    "Hôte : %s" to "Host: %s",
    "Utilisateur : %s" to "Benutzer: %s",
    "Mot de passe : ••••" to "Passwort: ••••",
    "Portail : %s" to "Portal: %s",
    "MAC : %s" to "MAC: %s",
    "Playlist : %s" to "Playlist: %s",
    "EPG : %s" to "EPG: %s",

    // Webportal
    "Ajouter des serveurs" to "Server hinzufügen",
    "Scannez le code avec un téléphone, une tablette ou une TV Android" to
        "Scannen Sie den Code mit Smartphone, Tablet oder Android TV",
    "Lien copié" to "Link kopiert",
    "Scanner un QR de fournisseur" to "Anbieter-QR scannen",
    "Réseau local indisponible" to "Lokales Netzwerk nicht verfügbar",
    "Connectez cet appareil au Wi-Fi ou à Ethernet, puis réessayez. Le téléphone qui scanne le code doit être sur le même réseau." to
        "Verbinden Sie dieses Gerät mit WLAN oder Ethernet und versuchen Sie es erneut. Das Smartphone, das den Code scannt, muss im selben Netzwerk sein.",
    "Vous pouvez aussi utiliser « Saisir manuellement »." to
        "Sie können auch „Manuell eingeben“ verwenden.",
    "Portail actif sur le réseau local" to "Portal im lokalen Netzwerk aktiv",
    "Scannez ce code QR puis remplissez le formulaire depuis l'autre appareil." to
        "Scannen Sie diesen QR-Code und füllen Sie das Formular auf dem anderen Gerät aus.",
    "Copier le lien" to "Link kopieren",
    "1. Scannez le QR avec un téléphone, une tablette ou une TV Android.\n2. Choisissez Xtream, Stalker ou M3U et saisissez vos identifiants.\n3. Validez : le serveur apparaît ici et devient actif." to
        "1. Scannen Sie den QR-Code mit Smartphone, Tablet oder Android TV.\n2. Wählen Sie Xtream, Stalker oder M3U und geben Sie Ihre Zugangsdaten ein.\n3. Bestätigen: Der Server erscheint hier und wird aktiv.",
    "Code QR du portail d'ajout de serveurs" to "QR-Code des Server-Hinzufügen-Portals",

    // Splash
    "Lecteur IPTV — Xtream · Stalker · M3U" to "IPTV-Player — Xtream · Stalker · M3U",

    // Update
    "Installer la mise à jour" to "Update installieren",
    "Cette mise à jour est obligatoire pour continuer." to "Dieses Update ist erforderlich, um fortzufahren.",
    "Plus tard (24 h)" to "Später (24 h)",
    "Ignorer cette version" to "Diese Version ignorieren",
    "Téléchargement de l'APK…" to "APK wird heruntergeladen…",
    "Connexion au serveur…" to "Verbindung zum Server…",
    "Ne fermez pas l'application pendant le téléchargement." to
        "Schließen Sie die App während des Downloads nicht.",
    "Le fichier est téléchargé et vérifié. Android va afficher sa propre confirmation d'installation." to
        "Die Datei wurde heruntergeladen und geprüft. Android zeigt seine eigene Installationsbestätigung an.",
    "Installer maintenant" to "Jetzt installieren",
    "Mise à jour prête" to "Update bereit",
    "Mise à jour interrompue" to "Update unterbrochen",
    "Mise à jour disponible" to "Update verfügbar",
    "SirNiya_TV %s · installée : v%s" to "SirNiya_TV %s · installiert: v%s",
    "NOUVEAUTÉS" to "NEUIGKEITEN",
    "Améliorations et corrections diverses." to "Diverse Verbesserungen und Fehlerbehebungen.",
    "Mo" to "MB",
    "Ko" to "KB",
    "Ouvrez les réglages et autorisez l'installation pour SirNiya_TV." to
        "Öffnen Sie die Einstellungen und erlauben Sie die Installation für SirNiya_TV.",
    "Impossible d'ouvrir l'installateur Android." to "Android-Installer konnte nicht geöffnet werden.",
    "Autorisez « Installer des applis inconnues » pour SirNiya_TV, puis réessayez." to
        "Erlauben Sie „Unbekannte Apps installieren“ für SirNiya_TV und versuchen Sie es erneut.",
    "Téléchargement impossible." to "Download fehlgeschlagen.",
    "nouvelle version" to "neue Version",

    // Live / Wiedergabe
    "● EN DIRECT" to "● LIVE",
    "▶  Regarder" to "▶  Ansehen",
    "● LIVE" to "● LIVE",

    // Update-Fehler
    "Impossible de remplacer l'ancien fichier téléchargé." to "Die zuvor heruntergeladene Datei konnte nicht ersetzt werden.",
    "Téléchargement refusé (%s)." to "Download verweigert (%s).",
    "Réponse vide." to "Leere Antwort.",
    "Fichier corrompu (contrôle SHA-256 échoué)." to "Beschädigte Datei (SHA-256-Prüfung fehlgeschlagen).",
    "Le fichier publié ne correspond pas à la version annoncée (APK : %s, attendu : %s). Vérifiez l'APK sur GitHub, puis réessayez." to
        "Die veröffentlichte Datei entspricht nicht der angekündigten Version (APK: %s, erwartet: %s). Prüfen Sie die APK auf GitHub und versuchen Sie es erneut.",
)
