package com.sirniya.tv.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import com.sirniya.tv.util.TlsTrust
import java.io.File
import java.security.MessageDigest

/** Description d'une version publiée dans version.json sur GitHub. */
data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val sizeBytes: Long?,
    val changelog: String,
    val mandatory: Boolean,
    val sha256: String?,
)

/** État exposé à l'interface (dialogue de confirmation / progression). */
sealed interface UpdateUiState {
    data object Hidden : UpdateUiState
    data class Available(val info: UpdateInfo) : UpdateUiState
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateUiState
    data class Ready(val info: UpdateInfo, val file: File) : UpdateUiState
    data class Failed(val info: UpdateInfo?, val message: String) : UpdateUiState
}

@Serializable
private data class VersionManifest(
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val changelog: String = "",
    val sizeBytes: Long? = null,
    val sha256: String? = null,
    val mandatory: Boolean = false,
)

/**
 * Vérifie au démarrage la version publiée sur GitHub, puis propose l'installation.
 *
 * Le fichier `version.json` doit être placé à la racine du dépôt GitHub :
 * {
 *   "versionCode": 11,
 *   "versionName": "0.5.2",
 *   "apkUrl": "https://github.com/<owner>/<repo>/releases/download/v0.5.2/SirNiya_TV.apk",
 *   "sizeBytes": 49053762,
 *   "sha256": "…",
 *   "changelog": "…",
 *   "mandatory": false
 * }
 */
class UpdateManager(private val context: Context, baseHttp: OkHttpClient) {

    /**
     * Client dédié aux mises à jour. Les anciens Android (box Mi Box S sous
     * Android 6, TV sous Android 8…) ont un magasin de CA figé qui ne connaît
     * pas les autorités utilisées aujourd'hui par GitHub (ISRG Root X1, etc.).
     * On ajoute donc un magasin de CA moderne embarqué (cacert.pem, Mozilla)
     * en plus des CA système, sans toucher au client réseau des flux IPTV.
     */
    private val http: OkHttpClient = TlsTrust.configure(context, baseHttp.newBuilder()).build()

    companion object {
        /**
         * URL brute du fichier version.json sur GitHub.
         * Remplacer OWNER et REPO par le compte et le dépôt réels, puis reconstruire l'APK.
         */
        const val VERSION_URL =
            "https://raw.githubusercontent.com/MABROUR02/SirNiya_TV/main/version.json"

        private const val PREFS = "sirniya_updates"
        private const val KEY_IGNORED = "ignored_version"
        private const val KEY_SNOOZE_CODE = "snooze_version"
        private const val KEY_SNOOZE_UNTIL = "snooze_until"

        /** Délai avant de reproposer une version mise de côté avec « Plus tard ». */
        private const val SNOOZE_MS = 24L * 60L * 60L * 1000L
    }

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Hidden)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val currentVersionName: String
        get() = runCatching { packageInfo().versionName.orEmpty() }.getOrDefault("")

    /**
     * Vérifie la version publiée sur GitHub.
     *
     * [force] = true est utilisé par le bouton « Mettre à jour » d'Ajustes :
     * la vérification a lieu même si cette version avait été ignorée ou
     * reportée, et l'utilisateur reçoit un retour (à jour, erreur réseau…).
     */
    fun check(force: Boolean = false) {
        if (_state.value is UpdateUiState.Downloading) return
        if (VERSION_URL.contains("OWNER/REPO")) return // URL pas encore configurée

        scope.launch {
            try {
                val request = Request.Builder()
                    .url(cacheBusted(VERSION_URL))
                    .header("Cache-Control", "no-cache")
                    .build()
                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        if (force) _events.tryEmit(t("Impossible de vérifier les mises à jour. Réessayez plus tard."))
                        return@use
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) return@use
                    val manifest = json.decodeFromString<VersionManifest>(body)

                    val current = currentVersionCode()
                    if (manifest.versionCode <= current) {
                        _state.value = UpdateUiState.Hidden
                        if (force) _events.tryEmit(t("SirNiya_TV est déjà à jour."))
                        return@use
                    }

                    if (!force && manifest.versionCode == prefs.getInt(KEY_IGNORED, 0)) {
                        _state.value = UpdateUiState.Hidden
                        return@use
                    }

                    // « Plus tard » : ne pas réafficher la même version pendant 24 h.
                    if (!force && !manifest.mandatory &&
                        manifest.versionCode == prefs.getInt(KEY_SNOOZE_CODE, 0) &&
                        System.currentTimeMillis() < prefs.getLong(KEY_SNOOZE_UNTIL, 0L)
                    ) {
                        _state.value = UpdateUiState.Hidden
                        return@use
                    }

                    val apkUrl = resolveUrl(VERSION_URL, manifest.apkUrl)
                    if (apkUrl.isBlank()) return@use

                    val info = UpdateInfo(
                        versionCode = manifest.versionCode,
                        versionName = manifest.versionName.ifBlank { t("nouvelle version") },
                        apkUrl = apkUrl,
                        sizeBytes = manifest.sizeBytes,
                        changelog = manifest.changelog.trim(),
                        mandatory = manifest.mandatory,
                        sha256 = manifest.sha256?.trim()?.lowercase()?.takeIf { it.isNotBlank() },
                    )
                    _state.value = UpdateUiState.Available(info)
                }
            } catch (_: Throwable) {
                // Pas de réseau, dépôt indisponible, JSON invalide : aucune gêne au démarrage.
                _state.value = UpdateUiState.Hidden
                if (force) _events.tryEmit(t("Impossible de vérifier les mises à jour. Vérifiez la connexion Internet."))
            }
        }
    }

    /** Télécharge l'APK de la mise à jour proposée. */
    fun download() {
        val info = when (val current = _state.value) {
            is UpdateUiState.Available -> current.info
            is UpdateUiState.Failed -> current.info
            else -> null
        } ?: return

        _state.value = UpdateUiState.Downloading(info, -1f)
        scope.launch {
            try {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                val target = File(dir, "SirNiya_TV-${info.versionName}.apk")
                dir.listFiles()?.forEach { old ->
                    if (old.isFile && old.absolutePath != target.absolutePath) old.delete()
                }
                if (target.exists() && !target.delete()) {
                    error(t("Impossible de remplacer l'ancien fichier téléchargé."))
                }

                val request = Request.Builder()
                    .url(info.apkUrl)
                    .header("Cache-Control", "no-cache")
                    .build()
                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error(tf("Téléchargement refusé (%s).", response.code))
                    }
                    val body = response.body ?: error(t("Réponse vide."))
                    val total = body.contentLength()
                    body.byteStream().use { input ->
                        target.outputStream().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            var downloaded = 0L
                            var lastUpdate = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read < 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                if (total > 0 && now - lastUpdate >= 100) {
                                    lastUpdate = now
                                    _state.value = UpdateUiState.Downloading(
                                        info,
                                        (downloaded.toFloat() / total).coerceIn(0f, 1f),
                                    )
                                }
                            }
                        }
                    }
                }

                info.sha256?.let { expected ->
                    if (!sha256(target).equals(expected, ignoreCase = true)) {
                        target.delete()
                        error(t("Fichier corrompu (contrôle SHA-256 échoué)."))
                    }
                }

                // Sécurité : l'APK publié doit réellement correspondre à la version annoncée.
                // Cela évite une boucle si version.json est mis à jour avant l'APK.
                val downloadedCode = archiveVersionCode(target)
                if (downloadedCode == null || downloadedCode != info.versionCode) {
                    target.delete()
                    _state.value = UpdateUiState.Failed(
                        info,
                        tf(
                            "Le fichier publié ne correspond pas à la version annoncée (APK : %s, attendu : %s). Vérifiez l'APK sur GitHub, puis réessayez.",
                            downloadedCode ?: "?",
                            info.versionCode,
                        ),
                    )
                    return@launch
                }

                _state.value = UpdateUiState.Ready(info, target)
            } catch (t: Throwable) {
                _state.value = UpdateUiState.Failed(info, t.message ?: t("Téléchargement impossible."))
            }
        }
    }

    /** Lance l'installateur Android pour le fichier prêt. */
    fun installReady() {
        val ready = _state.value as? UpdateUiState.Ready ?: return
        install(ready.file)
    }

    private fun install(file: File) {
        // On tente d'abord l'installateur Android. Certains appareils (tablette
        // Xiaomi sous Android 16) répondent « non autorisé » à
        // canRequestPackageInstalls() alors que l'autorisation « sources
        // inconnues » est bien accordée : mieux vaut laisser le système décider.
        // Si l'installateur ne peut vraiment pas démarrer, on ouvre les réglages.
        runCatching {
            val uri = installUri(file)
            context.startActivity(
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        }.onFailure { error ->
            android.util.Log.w("CZ_UPDATE", "install intent failed", error)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                _events.tryEmit(
                    t("Autorisez « Installer des applis inconnues » pour SirNiya_TV, puis réessayez."),
                )
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}"),
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }.onFailure {
                    _events.tryEmit(t("Ouvrez les réglages et autorisez l'installation pour SirNiya_TV."))
                }
            } else {
                _events.tryEmit(t("Impossible d'ouvrir l'installateur Android."))
            }
        }
    }

    /**
     * URI remis à l'installateur Android.
     *
     * Depuis Android 7 (N), les URI `file://` sont interdits : on passe par le
     * FileProvider (`content://`). Sur Android 6 et antérieurs (box Mi Box S),
     * l'installateur ne sait pas ouvrir les URI `content://` : on copie l'APK
     * sur le stockage externe de l'application et on utilise `file://`.
     */
    private fun installUri(file: File): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        }
        val dir = context.getExternalFilesDir(null)?.let { File(it, "updates") }
            ?: return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        dir.mkdirs()
        dir.listFiles()?.forEach { old ->
            if (old.isFile && old.name != file.name) old.delete()
        }
        val target = File(dir, file.name)
        file.copyTo(target, overwrite = true)
        return Uri.fromFile(target)
    }

    /** Ferme le dialogue. « Plus tard » repousse la même version de 24 h. */
    fun dismiss() {
        val current = _state.value
        if (current is UpdateUiState.Downloading) return
        val info = when (current) {
            is UpdateUiState.Available -> current.info
            is UpdateUiState.Failed -> current.info
            is UpdateUiState.Ready -> current.info
            else -> null
        }
        if (info != null && !info.mandatory) {
            prefs.edit()
                .putInt(KEY_SNOOZE_CODE, info.versionCode)
                .putLong(KEY_SNOOZE_UNTIL, System.currentTimeMillis() + SNOOZE_MS)
                .apply()
        }
        _state.value = UpdateUiState.Hidden
    }

    /** N'affiche plus cette version lors des prochains démarrages. */
    fun ignoreCurrent() {
        val info = when (val current = _state.value) {
            is UpdateUiState.Available -> current.info
            is UpdateUiState.Failed -> current.info
            is UpdateUiState.Ready -> current.info
            else -> null
        } ?: return
        prefs.edit()
            .putInt(KEY_IGNORED, info.versionCode)
            .remove(KEY_SNOOZE_CODE)
            .remove(KEY_SNOOZE_UNTIL)
            .apply()
        _state.value = UpdateUiState.Hidden
    }

    // ---------------------------------------------------------------- Outils

    @Suppress("DEPRECATION")
    private fun packageInfo() = context.packageManager.getPackageInfo(context.packageName, 0)

    @Suppress("DEPRECATION")
    private fun currentVersionCode(): Int {
        val info = packageInfo()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            info.versionCode
        }
    }

    /** Lit le versionCode contenu dans un APK téléchargé (sans l'installer). */
    @Suppress("DEPRECATION")
    private fun archiveVersionCode(file: File): Int? {
        val info = context.packageManager.getPackageArchiveInfo(file.absolutePath, 0) ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            info.versionCode
        }
    }

    private fun cacheBusted(url: String): String {
        val separator = if ('?' in url) '&' else '?'
        return "$url${separator}ts=${System.currentTimeMillis()}"
    }

    private fun resolveUrl(base: String, link: String): String {
        val value = link.trim()
        if (value.isEmpty()) return ""
        if (value.startsWith("http://", true) || value.startsWith("https://", true)) return value
        val root = base.substringBeforeLast('/')
        return "$root/${value.trimStart('/')}"
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
