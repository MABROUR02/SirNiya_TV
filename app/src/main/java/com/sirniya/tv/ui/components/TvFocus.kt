package com.sirniya.tv.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sirniya.tv.ui.theme.FocusOrange

/**
 * Contour coloré affiché quand l'élément reçoit le focus D-pad (Android TV).
 * À placer AVANT `.clickable(...)` dans la chaîne de modificateurs.
 */
fun Modifier.tvFocusBorder(
    color: Color = FocusOrange,
    width: Dp = 2.dp,
    shape: Shape = RoundedCornerShape(8.dp),
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    onFocusChanged { focused = it.isFocused }
        .border(if (focused) width else 0.dp, color, shape)
}

/**
 * Donne le focus D-pad à un élément dès qu'il est réellement attaché à la
 * composition. Les listes paresseuses (LazyColumn / LazyVerticalGrid) ne
 * composent leurs éléments qu'après une frame : on réessaie donc sur quelques
 * frames. Le focus est aussi réaffirmé à chaque frame car, au retour d'un autre
 * écran, Compose peut replacer le focus sur le premier élément focusable juste
 * après notre demande.
 */
suspend fun requestTvFocus(requester: FocusRequester, frames: Int = 4): Boolean {
    var requested = false
    repeat(frames) {
        withFrameNanos { }
        if (runCatching { requester.requestFocus() }.isSuccess) requested = true
    }
    return requested
}
