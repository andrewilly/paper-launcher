package it.andrerizzo.paperlauncher.data

import android.content.ComponentName

/** Una voce avviabile del cassetto app. */
data class AppEntry(
    val label: String,
    val packageName: String,
    val component: ComponentName,
    val section: Char
) {
    /** Chiave stabile per liste Lazy e cache icone. */
    val key: String get() = component.flattenToString()
}
