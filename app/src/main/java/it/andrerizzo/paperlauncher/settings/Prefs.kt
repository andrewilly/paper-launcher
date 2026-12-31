package it.andrerizzo.paperlauncher.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import it.andrerizzo.paperlauncher.data.PinnedOrder

const val THEME_PAPER = "paper"
const val THEME_INK = "ink"

/**
 * Preferenze locali del launcher. Espone stato Compose osservabile e persiste
 * su SharedPreferences (nessuna rete, nessun permesso).
 */
class Prefs(context: Context) {

    private val sp = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var theme by mutableStateOf(sp.getString(KEY_THEME, THEME_PAPER) ?: THEME_PAPER)
        private set

    var fontScale by mutableStateOf(sp.getFloat(KEY_FONT, 1f))
        private set

    var homeColumns by mutableStateOf(sp.getInt(KEY_COLUMNS, 3))
        private set

    var showLabels by mutableStateOf(sp.getBoolean(KEY_LABELS, true))
        private set

    var animations by mutableStateOf(sp.getBoolean(KEY_ANIMATIONS, true))
        private set

    /** Se true, lo sfondo di sistema e' tinto del colore carta. */
    var paperWallpaper by mutableStateOf(sp.getBoolean(KEY_PAPER_WALLPAPER, false))
        private set

    /** Se true, il doppio tocco nell'area vuota sotto la griglia spegne lo schermo. */
    var doubleTapLock by mutableStateOf(sp.getBoolean(KEY_DOUBLE_TAP_LOCK, true))
        private set

    var hidden by mutableStateOf(sp.getStringSet(KEY_HIDDEN, emptySet()).orEmpty().toSet())
        private set

    /** App fissate in home, in ordine di posizione (indice 0 = prima tessera). */
    var pinned by mutableStateOf(loadPinned())
        private set

    val isDark: Boolean get() = theme == THEME_INK

    fun updateTheme(value: String) {
        theme = value
        sp.edit().putString(KEY_THEME, value).apply()
    }

    fun updateFontScale(value: Float) {
        val clamped = value.coerceIn(MIN_SCALE, MAX_SCALE)
        fontScale = clamped
        sp.edit().putFloat(KEY_FONT, clamped).apply()
    }

    fun updateHomeColumns(value: Int) {
        val clamped = value.coerceIn(3, 4)
        homeColumns = clamped
        sp.edit().putInt(KEY_COLUMNS, clamped).apply()
    }

    fun updateShowLabels(value: Boolean) {
        showLabels = value
        sp.edit().putBoolean(KEY_LABELS, value).apply()
    }

    fun updateAnimations(value: Boolean) {
        animations = value
        sp.edit().putBoolean(KEY_ANIMATIONS, value).apply()
    }

    fun updatePaperWallpaper(value: Boolean) {
        paperWallpaper = value
        sp.edit().putBoolean(KEY_PAPER_WALLPAPER, value).apply()
    }

    fun updateDoubleTapLock(value: Boolean) {
        doubleTapLock = value
        sp.edit().putBoolean(KEY_DOUBLE_TAP_LOCK, value).apply()
    }

    fun togglePinned(packageName: String) {
        pinned = PinnedOrder.withToggle(pinned, packageName)
        persistPinned(pinned)
    }

    /** Sposta un'app fissata di una posizione: delta negativo a sinistra, positivo a destra. */
    fun movePinned(packageName: String, delta: Int) {
        val moved = PinnedOrder.move(pinned, packageName, delta)
        if (moved != pinned) {
            pinned = moved
            persistPinned(moved)
        }
    }

    private fun loadPinned(): List<String> {
        val stored = sp.getString(KEY_PINNED_ORDER, null)
        if (stored != null) {
            return stored.split(PIN_SEPARATOR).filter { it.isNotBlank() }
        }
        // Migrazione dalla v0.1.0, che salvava le fissate in un StringSet senza ordine.
        return sp.getStringSet(KEY_PINNED_LEGACY, emptySet()).orEmpty().sorted()
    }

    private fun persistPinned(value: List<String>) {
        sp.edit()
            .putString(KEY_PINNED_ORDER, value.joinToString(PIN_SEPARATOR))
            .remove(KEY_PINNED_LEGACY)
            .apply()
    }

    fun toggleHidden(packageName: String) {
        hidden = if (packageName in hidden) hidden - packageName else hidden + packageName
        sp.edit().putStringSet(KEY_HIDDEN, hidden).apply()
    }

    fun clearHidden() {
        hidden = emptySet()
        sp.edit().remove(KEY_HIDDEN).apply()
    }

    /** Timestamp (ms) dell'ultimo controllo aggiornamenti su GitHub. */
    fun lastUpdateCheck(): Long = sp.getLong(KEY_LAST_UPDATE_CHECK, 0L)

    fun setLastUpdateCheck(value: Long) {
        sp.edit().putLong(KEY_LAST_UPDATE_CHECK, value).apply()
    }

    companion object {
        const val MIN_SCALE = 0.85f
        const val MAX_SCALE = 1.25f
        private const val FILE = "paper_launcher"
        private const val KEY_THEME = "theme"
        private const val KEY_FONT = "font_scale"
        private const val KEY_COLUMNS = "home_columns"
        private const val KEY_LABELS = "show_labels"
        private const val KEY_ANIMATIONS = "animations"
        private const val KEY_PAPER_WALLPAPER = "paper_wallpaper"
        private const val KEY_DOUBLE_TAP_LOCK = "double_tap_lock"
        private const val KEY_LAST_UPDATE_CHECK = "last_update_check"
        private const val KEY_HIDDEN = "hidden_apps"
        private const val KEY_PINNED_ORDER = "pinned_order"
        private const val KEY_PINNED_LEGACY = "pinned_apps"
        private const val PIN_SEPARATOR = ","
    }
}
