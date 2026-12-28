package it.andrerizzo.paperlauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.text.Collator
import java.util.Locale

/**
 * Elenco delle app avviabili e cache delle icone di sistema.
 * Non conserva stato legato alla UI: ogni chiamata a [loadApps] riflette lo stato attuale
 * di PackageManager (filtro app nascoste incluso).
 */
class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val iconCache = LruCache<String, ImageBitmap>(96)
    private val collator: Collator = Collator.getInstance(Locale.ITALIAN).apply {
        strength = Collator.SECONDARY
    }

    fun loadApps(hidden: Set<String>): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val resolved = pm.queryIntentActivities(intent, 0)
        val own = context.packageName
        val entries = LinkedHashMap<String, AppEntry>()
        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName
            if (pkg == own) continue
            if (pkg in hidden) continue
            val component = ComponentName(pkg, activityInfo.name)
            val key = component.flattenToString()
            if (entries.containsKey(key)) continue
            val label = (info.loadLabel(pm)?.toString() ?: pkg).trim().ifEmpty { pkg }
            entries[key] = AppEntry(
                label = label,
                packageName = pkg,
                component = component,
                section = Alphabet.sectionOf(label)
            )
        }
        return entries.values.sortedWith { a, b -> collator.compare(a.label, b.label) }
    }

    /**
     * Icona di sistema dell'app (per il fallback monocromatico). null se non recuperabile.
     * Le icone delle app mappate in IconMap non passano di qui: sono VectorDrawable locali.
     */
    fun loadIcon(entry: AppEntry): ImageBitmap? {
        iconCache.get(entry.key)?.let { return it }
        val bitmap = try {
            pm.getActivityIcon(entry.component).toBitmap(96, 96).asImageBitmap()
        } catch (t: Throwable) {
            null
        }
        if (bitmap != null) iconCache.put(entry.key, bitmap)
        return bitmap
    }
}
