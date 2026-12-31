package it.andrerizzo.paperlauncher.ui.battery

import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import it.andrerizzo.paperlauncher.R
import it.andrerizzo.paperlauncher.data.AppEntry
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.ui.CircleIconButton
import it.andrerizzo.paperlauncher.ui.PillButton
import it.andrerizzo.paperlauncher.ui.SettingRow
import it.andrerizzo.paperlauncher.ui.openBatterySaverSettings
import it.andrerizzo.paperlauncher.ui.openDeviceCare
import it.andrerizzo.paperlauncher.ui.openUsageAccessSettings
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class UsageRow(
    val packageName: String,
    val label: String,
    val duration: String,
    val entry: AppEntry?
)

/**
 * Schermata Batteria (opzioni A + B del report):
 * stato letto da BatteryManager/broadcast sticky, scorciatoie di sistema, e — con il consenso
 * "Accesso ai dati di utilizzo" — le app con più tempo in primo piano nelle ultime 24 ore.
 */
@Composable
fun BatteryScreen(
    prefs: Prefs,
    apps: List<AppEntry>,
    onBack: () -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onOpenAppInfo: (String) -> Unit
) {
    val palette = LocalPaper.current
    val scale = prefs.fontScale
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val battery = rememberBatteryState()

    var refreshTick by remember { mutableStateOf(0) }
    var usageLoaded by remember { mutableStateOf(false) }
    var usageDenied by remember { mutableStateOf(false) }
    var topApps by remember { mutableStateOf<List<UsageSlice>>(emptyList()) }

    LaunchedEffect(refreshTick) {
        val result = withContext(Dispatchers.IO) { loadTopConsumers(context) }
        usageDenied = result == null
        topApps = result.orEmpty()
        usageLoaded = true
    }

    // Al ritorno dalle impostazioni di sistema (es. "Accesso utilizzo" appena concesso) si ricalcola.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (usageLoaded) refreshTick++
    }

    val usageRows = remember(topApps, apps) {
        topApps.map { slice ->
            val entry = apps.firstOrNull { it.packageName == slice.packageName }
            UsageRow(
                packageName = slice.packageName,
                label = entry?.label ?: appLabel(context, slice.packageName),
                duration = UsageAggregator.formatDuration(slice.millis),
                entry = entry
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(
                iconRes = R.drawable.ic_back,
                contentDescription = stringResource(R.string.back),
                size = 30.dp,
                iconSize = 15.dp,
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.battery_title),
                fontFamily = BookSerif,
                fontSize = (21f * scale).sp,
                color = palette.ink
            )
        }

        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = battery.levelPercent?.let { "$it%" } ?: "—",
                fontFamily = BookSerif,
                fontSize = (60f * scale).sp,
                lineHeight = (60f * scale).sp,
                color = palette.ink
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    if (battery.charging) R.string.battery_in_charge else R.string.battery_in_use
                ),
                fontFamily = BookSerif,
                fontSize = (11.5f * scale).sp,
                letterSpacing = 1.8.sp,
                color = palette.inkSoft
            )
        }

        Spacer(Modifier.height(20.dp))

        SettingRow(title = stringResource(R.string.battery_temperature)) {
            ValueText(formatTemperature(battery.temperatureTenths))
        }
        SettingRow(title = stringResource(R.string.battery_health)) {
            ValueText(healthLabel(battery.health))
        }
        SettingRow(title = stringResource(R.string.battery_voltage)) {
            ValueText(formatVoltage(battery.voltageMillivolts))
        }
        SettingRow(
            title = stringResource(R.string.battery_power_save),
            hint = stringResource(R.string.battery_power_save_hint)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ValueText(
                    stringResource(
                        if (battery.powerSave) R.string.battery_power_save_on
                        else R.string.battery_power_save_off
                    )
                )
                Spacer(Modifier.width(10.dp))
                PillButton(label = stringResource(R.string.action_open)) {
                    openBatterySaverSettings(context)
                }
            }
        }
        SettingRow(
            title = stringResource(R.string.battery_device_care),
            hint = stringResource(R.string.battery_device_care_hint)
        ) {
            PillButton(label = stringResource(R.string.action_open)) {
                openDeviceCare(context)
            }
        }
        SettingRow(
            title = stringResource(R.string.battery_usage_access),
            hint = stringResource(R.string.battery_usage_access_hint)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ValueText(
                    stringResource(
                        if (usageDenied) R.string.battery_usage_denied
                        else R.string.battery_usage_granted
                    )
                )
                Spacer(Modifier.width(10.dp))
                PillButton(
                    label = stringResource(
                        if (usageDenied) R.string.action_activate else R.string.action_open
                    )
                ) {
                    openUsageAccessSettings(context)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.battery_top_apps),
                fontFamily = BookSerif,
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                color = palette.inkSoft,
                modifier = Modifier.weight(1f)
            )
            PillButton(label = stringResource(R.string.battery_refresh)) { refreshTick++ }
        }
        Spacer(Modifier.height(4.dp))

        when {
            !usageLoaded -> Spacer(Modifier.height(8.dp))
            usageDenied -> Text(
                text = stringResource(R.string.battery_usage_hint),
                fontFamily = BookSerif,
                fontSize = (12f * scale).sp,
                lineHeight = (17f * scale).sp,
                color = palette.inkFaint,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            usageRows.isEmpty() -> Text(
                text = stringResource(R.string.battery_usage_empty),
                fontFamily = BookSerif,
                fontSize = (12f * scale).sp,
                color = palette.inkFaint,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            else -> {
                usageRows.forEach { row ->
                    UsageRowItem(
                        row = row,
                        scale = scale,
                        onClick = {
                            val entry = row.entry
                            if (entry != null) onOpenApp(entry) else onOpenAppInfo(row.packageName)
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.battery_usage_note),
                    fontFamily = BookSerif,
                    fontSize = 10.sp,
                    fontStyle = FontStyle.Italic,
                    color = palette.inkFaint
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = stringResource(R.string.settings_footer, stringResource(R.string.app_version)),
            fontFamily = BookSerif,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = palette.inkFaint,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
        )
    }
}

@Composable
private fun ValueText(text: String) {
    val palette = LocalPaper.current
    Text(
        text = text,
        fontFamily = BookSerif,
        fontSize = 11.5.sp,
        letterSpacing = 0.6.sp,
        color = palette.inkSoft
    )
}

@Composable
private fun UsageRowItem(row: UsageRow, scale: Float, onClick: () -> Unit) {
    val palette = LocalPaper.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = row.label,
                fontFamily = BookSerif,
                fontSize = (13f * scale).sp,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = row.duration,
                fontFamily = BookSerif,
                fontSize = 11.5.sp,
                color = palette.inkSoft
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.rule)
        )
    }
}

@Composable
private fun healthLabel(health: Int): String = when (health) {
    BatteryManager.BATTERY_HEALTH_GOOD -> stringResource(R.string.battery_health_good)
    BatteryManager.BATTERY_HEALTH_OVERHEAT -> stringResource(R.string.battery_health_overheat)
    BatteryManager.BATTERY_HEALTH_DEAD -> stringResource(R.string.battery_health_dead)
    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> stringResource(R.string.battery_health_over_voltage)
    BatteryManager.BATTERY_HEALTH_COLD -> stringResource(R.string.battery_health_cold)
    BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> stringResource(R.string.battery_health_failure)
    else -> stringResource(R.string.battery_health_unknown)
}

private fun appLabel(context: Context, packageName: String): String = try {
    val pm = context.packageManager
    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
} catch (t: Throwable) {
    packageName
}
