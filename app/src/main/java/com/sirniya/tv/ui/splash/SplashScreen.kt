package com.sirniya.tv.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.sirniya.tv.R
import kotlinx.coroutines.delay

/** Écran de démarrage : affiche l'image de splash. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val zoom = remember { Animatable(1f) }
    val curtain = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        zoom.animateTo(1.04f, tween(durationMillis = 2600, easing = LinearEasing))
    }

    LaunchedEffect(Unit) {
        delay(1800)
        curtain.animateTo(1f, tween(durationMillis = 350))
        onFinished()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(R.drawable.splash_art),
            contentDescription = "SirNiya_TV",
            contentScale = ContentScale.Fit,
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
                .background(Color.Black.copy(alpha = curtain.value)),
        )
    }
}
