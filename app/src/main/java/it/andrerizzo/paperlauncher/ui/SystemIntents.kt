package it.andrerizzo.paperlauncher.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import it.andrerizzo.paperlauncher.data.AppEntry

/** Apre un'app del launcher. Silenzioso se nel frattempo è stata disinstallata. */
internal fun launchApp(context: Context, entry: AppEntry) {
    val intent = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setComponent(entry.component)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    try {
        context.startActivity(intent)
    } catch (t: Throwable) {
        // App disinstallata o non avviabile: l'elenco si aggiorna al prossimo evento di pacchetto.
    }
}

private const val SAMSUNG_CLOCK_PACKAGE = "com.sec.android.app.clockpackage"
private val OTHER_CLOCK_PACKAGES = listOf(
    "com.google.android.deskclock",
    "com.android.deskclock"
)
private val CALENDAR_PACKAGES = listOf(
    "com.samsung.android.calendar",
    "com.google.android.calendar",
    "com.android.calendar"
)

/**
 * Tocca l'orologio in home: apre l'app delle sveglie.
 *
 * Su Samsung One UI `AlarmClock.ACTION_SHOW_ALARMS` spesso non è gestito da Samsung Clock
 * (Olauncher e inkOS lo usano da soli e su Samsung non aprono nulla; Olauncher infatti offre un
 * selettore manuale dell'app). Qui quindi:
 * 1. se c'è Samsung Clock si avvia la sua activity di lancio con `getLaunchIntentForPackage`
 *    (intent esplicito, affidabile; il Clock Samsung si apre sulla lista sveglie);
 * 2. altrimenti l'intent standard `SHOW_ALARMS` (Google Orologio / AOSP aprono la scheda sveglie);
 * 3. infine i clock Google/AOSP avviati per package.
 */
internal fun openAlarms(context: Context): Boolean {
    val pm = context.packageManager
    val candidates = ArrayList<Intent>()

    pm.getLaunchIntentForPackage(SAMSUNG_CLOCK_PACKAGE)?.let { launch ->
        candidates += launch.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        )
    }
    candidates += Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    for (pkg in OTHER_CLOCK_PACKAGES) {
        pm.getLaunchIntentForPackage(pkg)?.let { launch ->
            candidates += launch.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            )
        }
    }
    return startFirst(context, candidates)
}

/** Tocca la data in home: apre l'app calendario di sistema (Samsung Calendar in primis). */
internal fun openCalendar(context: Context): Boolean {
    val pm = context.packageManager
    val candidates = ArrayList<Intent>()

    candidates += Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_APP_CALENDAR)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    for (pkg in CALENDAR_PACKAGES) {
        pm.getLaunchIntentForPackage(pkg)?.let { launch ->
            candidates += launch.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            )
        }
    }
    return startFirst(context, candidates)
}

/** Apre Impostazioni → Batteria → Risparmio energetico. */
internal fun openBatterySaverSettings(context: Context): Boolean {
    return startFirst(
        context,
        listOf(
            Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    )
}

/**
 * Apre Samsung Device care ("Mantenimento dispositivo", com.samsung.android.lool) e, se non c'è,
 * ripiega su Impostazioni → Risparmio energetico.
 */
internal fun openDeviceCare(context: Context): Boolean {
    val candidates = ArrayList<Intent>()
    context.packageManager.getLaunchIntentForPackage("com.samsung.android.lool")?.let { launch ->
        candidates += launch.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        )
    }
    candidates += Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    candidates += Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return startFirst(context, candidates)
}

/** Apre Impostazioni → Accesso ai dati di utilizzo (serve per PACKAGE_USAGE_STATS). */
internal fun openUsageAccessSettings(context: Context): Boolean {
    return startFirst(
        context,
        listOf(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    )
}

/** Apre la schermata di sistema per scegliere l'app Home predefinita. */
internal fun openHomeSettings(context: Context): Boolean {
    return startFirst(
        context,
        listOf(
            Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    )
}

/** Apre la scheda di sistema dell'app (Impostazioni → App → info). */
internal fun openAppInfo(context: Context, packageName: String): Boolean {
    return startFirst(
        context,
        listOf(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    )
}

/** Chiede al sistema di disinstallare l'app (Android mostra il dialogo di conferma). */
internal fun uninstallApp(context: Context, packageName: String): Boolean {
    return startFirst(
        context,
        listOf(
            Intent(Intent.ACTION_DELETE)
                .setData(Uri.parse("package:$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    )
}

private fun startFirst(context: Context, intents: List<Intent>): Boolean {
    for (intent in intents) {
        try {
            context.startActivity(intent)
            return true
        } catch (t: Throwable) {
            // Prova il candidato successivo.
        }
    }
    return false
}
