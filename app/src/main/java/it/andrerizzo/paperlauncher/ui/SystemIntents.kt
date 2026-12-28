package it.andrerizzo.paperlauncher.ui

import android.content.Context
import android.content.Intent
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

/** Tocca l'orologio in home: apre le sveglie del clock di sistema (Samsung Clock in primis). */
internal fun openAlarms(context: Context) {
    startFirst(
        context,
        listOf(
            Intent(AlarmClock.ACTION_SHOW_ALARMS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            launcherIntent("com.sec.android.app.clockpackage"),
            launcherIntent("com.google.android.deskclock"),
            launcherIntent("com.android.deskclock")
        )
    )
}

/** Tocca la data in home: apre l'app calendario di sistema (Samsung Calendar in primis). */
internal fun openCalendar(context: Context) {
    startFirst(
        context,
        listOf(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_APP_CALENDAR)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            launcherIntent("com.samsung.android.calendar"),
            launcherIntent("com.google.android.calendar"),
            launcherIntent("com.android.calendar")
        )
    )
}

/** Apre la schermata di sistema per scegliere l'app Home predefinita. */
internal fun openHomeSettings(context: Context) {
    startFirst(
        context,
        listOf(
            Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    )
}

private fun launcherIntent(packageName: String): Intent =
    Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setPackage(packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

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
