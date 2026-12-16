package com.sirniya.tv

import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sirniya.tv.ui.i18n.I18n
import com.sirniya.tv.ui.nav.SirNiyaNavHost
import com.sirniya.tv.ui.splash.SplashScreen
import com.sirniya.tv.ui.theme.AppTheme
import com.sirniya.tv.ui.theme.SirNiyaTheme
import com.sirniya.tv.ui.update.UpdateDialog

/**
 * Permet à la couche de navigation Compose (MainShell) de déléguer les touches
 * TV D-pad / OK qui n'ont pas été consommées par le focus interne (fallback).
 */
val LocalTvKeyHandler = staticCompositionLocalOf<(Int) -> Boolean> { { _: Int -> false } }

class MainActivity : ComponentActivity() {
    private var tvKeyHandler: ((Int) -> Boolean)? = null

    fun setTvKeyHandler(handler: ((Int) -> Boolean)?) {
        tvKeyHandler = handler
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Fallback TV : si la touche D-pad / OK (KEYCODE_DPAD_*, KEYCODE_OK = KEYCODE_DPAD_CENTER)
        // n'a pas été consommée par la fenêtre (et donc par le focus Compose), on la délégue
        // au routeur TV (moveFocus sur le FocusManager Compose).
        if (event.keyCode in TV_REMOTE_FALLBACK_KEY_CODES) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (super.dispatchKeyEvent(event)) return true
                if (tvKeyHandler?.invoke(event.keyCode) == true) return true
                return false
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private companion object {
        private val TV_REMOTE_FALLBACK_KEY_CODES = setOf(
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_CENTER,
        )
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        I18n.load(this)
        AppTheme.load(this)
        enableEdgeToEdge()
        setContent {
            val lang = I18n.lang.value
            CompositionLocalProvider(
                LocalLayoutDirection provides if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalTvKeyHandler provides { keyCode: Int -> tvKeyHandler?.invoke(keyCode) ?: false },
            ) {
                SirNiyaTheme {
                    val sizeClass = calculateWindowSizeClass(this)
                    val updates = (application as SirNiyaApp).container.updates
                    val updateState by updates.state.collectAsStateWithLifecycle()
                    val context = LocalContext.current
                    var showSplash by rememberSaveable { mutableStateOf(true) }

                    // Messages ponctuels (vérification manuelle, autorisation d'installation…).
                    LaunchedEffect(Unit) {
                        updates.events.collect { message ->
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                    }

                    // Vérification automatique dès la fin de l'écran de démarrage.
                    LaunchedEffect(showSplash) {
                        if (!showSplash) updates.check()
                    }

                    if (showSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        SirNiyaNavHost(widthClass = sizeClass.widthSizeClass)
                    }

                    UpdateDialog(
                        state = updateState,
                        currentVersion = updates.currentVersionName,
                        onInstall = updates::download,
                        onInstallNow = updates::installReady,
                        onLater = updates::dismiss,
                        onIgnore = updates::ignoreCurrent,
                        onRetry = updates::download,
                    )
                }
            }
        }
    }
}
