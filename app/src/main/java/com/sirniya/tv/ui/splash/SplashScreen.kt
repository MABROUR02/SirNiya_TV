package com.sirniya.tv.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.R
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.delay

/**
 * Écran de démarrage : le stade en plein écran, le nom de l'app et la signature.
 * S'efface sur un fondu avant d'afficher le menu principal.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val contentAlpha = remember { Animatable(0f) }
    val zoom = remember { Animatable(1f) }
    val curtain = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        zoom.animateTo(1.08f, tween(durationMillis = 3400, easing = LinearEasing))
    }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(durationMillis = 650))
        delay(1650)
        contentAlpha.animateTo(0f, tween(durationMillis = 350))
        curtain.animateTo(1f, tween(durationMillis = 380))
        onFinished()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(NightBlack)) {
        val compact = maxWidth < 600.dp

        Image(
            painter = painterResource(R.drawable.splash_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom.value
                    scaleY = zoom.value
                },
        )

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xA6080604),
                        0.40f to Color(0x59080604),
                        0.74f to Color(0xC7080604),
                        1f to Color(0xF2080604),
                    )
                ),
        )

        // Halo sombre derrière le texte : garantit la lisibilité même si
        // l'image de fond est claire au centre.
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth(if (compact) 0.92f else 0.62f)
                .fillMaxHeight(if (compact) 0.52f else 0.68f)
                .background(
                    Brush.radialGradient(
                        0f to Color(0xD9080604),
                        0.55f to Color(0x94080604),
                        1f to Color(0x00080604),
                    )
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(contentAlpha.value)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "SirNiya_TV",
                color = Color.White,
                fontSize = if (compact) 40.sp else 64.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = if (compact) 0.5.sp else 1.5.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .width(if (compact) 56.dp else 78.dp)
                    .height(3.dp)
                    .background(AccentOrange, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.height(if (compact) 26.dp else 34.dp))
            Image(
                bitmap = ImageBitmap.imageResource(R.drawable.signature),
                contentDescription = "Signature Said M.S",
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None,
                modifier = Modifier.height(if (compact) 48.dp else 66.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = t("Lecteur IPTV — Xtream · Stalker · M3U"),
                color = TextSoft,
                fontSize = if (compact) 11.sp else 13.sp,
                textAlign = TextAlign.Center,
            )
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(NightBlack.copy(alpha = curtain.value)),
        )
    }
}
