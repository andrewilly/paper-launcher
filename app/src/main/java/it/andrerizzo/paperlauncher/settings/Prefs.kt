package it.andrerizzo.paperlauncher.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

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

    var hidden by mutableStateOf(sp.getStringSet(KEY_HIDDEN, emptySet()).orEmpty().toSet())
        private set

    var pinned by mutableStateOf(sp.getStringSet(KEY_PINNED, emptySet()).orEmpty().toSet())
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

    fun togglePinned(packageName: String) {
        pinned = if (packageName in pinned) pinned - packageName else pinned + packageName
        sp.edit().putStringSet(KEY_PINNED, pinned).apply()
    }

    fun toggleHidden(packageName: String) {
        hidden = if (packageName in hidden) hidden - packageName else hidden + packageName
        sp.edit().putStringSet(KEY_HIDDEN, hidden).apply()
    }

    fun clearHidden() {
        hidden = emptySet()
        sp.edit().remove(KEY_HIDDEN).apply()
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
        private const val KEY_HIDDEN = "hidden_apps"
        private const val KEY_PINNED = "pinned_apps"
    }
}
