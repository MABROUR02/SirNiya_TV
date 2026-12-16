package com.sirniya.tv.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.FocusOrange
import com.sirniya.tv.ui.theme.LiveRed
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * Tuile générique (chaîne, film, série) : image de fond, dégradé lisible,
 * bordure bleue au focus D-pad (TV) et agrandissement léger.
 */
@Composable
fun TileCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    imageUrl: String? = null,
    isLive: Boolean = false,
    badge: String? = null,
    /** Avancement 0..1 : affiche une fine barre orange en bas (reprise de lecture). */
    progress: Float? = null,
    aspectRatio: Float = 16f / 9f,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "tileScale")
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier
            .aspectRatio(aspectRatio)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .onFocusChanged { focused = it.isFocused }
            .border(if (focused) 3.dp else 0.dp, FocusOrange, shape)
            .clip(shape)
            .background(if (focused) FocusOrange.copy(alpha = 0.28f) else Surface1)
            .clickable(onClick = onClick),
    ) {
        if (imageUrl != null) {
            if (isLive) {
                // Logo de chaîne : taille unique + centré sur la tuile (nom du canal en bas)
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Surface1),
                    )
                }
            } else {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF3A2C1F), Color(0xFF1A1512)))
                )
            )
        }
        Box(Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000)))
            )
        )
        if (progress != null) {
            // Barre de progression de « Continuer à regarder ».
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0x66000000)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(AccentOrange),
                )
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = if (progress != null) 11.dp else 8.dp)) {
            if (isLive) {
                Text(t("● LIVE"), color = LiveRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            badge?.let {
                Text(it, color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                title,
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    it,
                    color = TextSoft,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
