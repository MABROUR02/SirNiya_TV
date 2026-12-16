package com.sirniya.tv

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.sirniya.tv.data.FavoritesRepository
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.data.WatchHistoryRepository
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.NowPlaying
import com.sirniya.tv.domain.provider.ProviderFactory
import com.sirniya.tv.update.UpdateManager
import com.sirniya.tv.update.ServerListUpdater
import com.sirniya.tv.util.TlsTrust
import com.sirniya.tv.web.LanWebPortal
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/** Conteneur de dépendances simple (suffisant ici ; migrable vers Hilt plus tard). */
class AppContainer(app: Application) {
    /**
     * Client partagé : CA système + bundle Mozilla embarqué, pour que les
     * portails HTTPS et les images (affiches, logos) fonctionnent aussi sur les
     * anciens Android dont le magasin de CA est figé (box Android 6).
     */
    val http: OkHttpClient = TlsTrust.configure(
        app,
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true),
    ).build()
    val servers = ServerRepository(app)
    val providers = ProviderFactory(http)
    val favorites = FavoritesRepository(app)
    val history = WatchHistoryRepository(app)
    val webPortal = LanWebPortal(app, servers)
    val updates = UpdateManager(app, http)
    val serverList = ServerListUpdater(app, http, servers)

    /** Élément à lire, posé avant de naviguer vers l'écran du lecteur. */
    @Volatile var nowPlaying: NowPlaying? = null

    /**
     * Chaînes du bouquet en cours de lecture. Le lecteur s'en sert pour afficher
     * la liste de zapping (touche OK / flèche haut) et changer de chaîne.
     */
    @Volatile var liveQueue: List<Channel> = emptyList()
}

class SirNiyaApp : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /**
     * Limite volontairement les caches d'images : les catalogues IPTV contiennent
     * des milliers de posters, et le cache mémoire par défaut peut suffire à
     * provoquer un OutOfMemoryError sur une tablette modeste.
     */
    override fun newImageLoader(): ImageLoader {
        val maxHeap = Runtime.getRuntime().maxMemory()
        val memoryCacheBytes = (maxHeap / 100 * 15)
            .coerceIn(8L * 1024 * 1024, 96L * 1024 * 1024)
            .toInt()
        return ImageLoader.Builder(this)
            // Même client TLS que le reste de l'app : les affiches et logos
            // passent aussi sur les anciens Android (CA modernes embarqués).
            .okHttpClient(container.http)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizeBytes(memoryCacheBytes)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(128L * 1024 * 1024)
                    .build()
            }
            .build()
    }
}
