package it.andrerizzo.paperlauncher.ui.battery

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process

/** Un'app con il tempo in primo piano aggregato nella finestra di osservazione. */
data class UsageSlice(val packageName: String, val millis: Long)

/** Logica pura sull'elenco "App più usate" (testata senza Android). */
object UsageAggregator {

    /**
     * Somma i tempi per package, esclude l'app stessa, scarta sotto [minMillis],
     * ordina per tempo decrescente e limita a [limit].
     */
    fun topConsumers(
        slices: List<UsageSlice>,
        ownPackage: String,
        minMillis: Long = 60_000L,
        limit: Int = 8
    ): List<UsageSlice> {
        return slices
            .filter { it.packageName != ownPackage && it.millis >= minMillis }
            .groupBy { it.packageName }
            .map { (pkg, list) -> UsageSlice(pkg, list.sumOf { it.millis }) }
            .sortedByDescending { it.millis }
            .take(limit)
    }

    /** "2 h 15 min" / "2 h" / "34 min". */
    fun formatDuration(millis: Long): String {
        val totalMinutes = millis / 60_000L
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> "$hours h $minutes min"
            hours > 0 -> "$hours h"
            else -> "$minutes min"
        }
    }
}

/**
 * true se l'utente ha concesso "Accesso ai dati di utilizzo" (PACKAGE_USAGE_STATS).
 * Consenso speciale, concesso a mano in Impostazioni; nessun permesso runtime.
 */
fun hasUsageAccess(context: Context): Boolean {
    return try {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        @Suppress("DEPRECATION")
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        mode == AppOpsManager.MODE_ALLOWED
    } catch (t: Throwable) {
        false
    }
}

/**
 * Top app per tempo in primo piano nelle ultime 24 ore.
 * Ritorna null se manca il consenso all'accesso ai dati di utilizzo.
 */
fun loadTopConsumers(context: Context): List<UsageSlice>? {
    if (!hasUsageAccess(context)) return null
    val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
        ?: return null
    return try {
        val end = System.currentTimeMillis()
        val begin = end - 24L * 60L * 60L * 1000L
        val stats = usm.queryAndAggregateUsageStats(begin, end) ?: return emptyList()
        val slices = stats.values.map { UsageSlice(it.packageName, it.totalTimeInForeground) }
        UsageAggregator.topConsumers(slices, context.packageName)
    } catch (t: Throwable) {
        emptyList()
    }
}
