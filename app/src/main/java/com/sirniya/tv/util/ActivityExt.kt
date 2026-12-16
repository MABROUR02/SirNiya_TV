package com.sirniya.tv.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/** Retrouve l'Activity hôte depuis un Context Compose (souvent un ContextWrapper). */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Ferme réellement l'application (toutes les Activity de la tâche). */
fun Context.exitApplication() {
    findActivity()?.finishAffinity()
}
