package it.andrerizzo.paperlauncher.ui.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** Fotografia della batteria letta dal broadcast sticky `ACTION_BATTERY_CHANGED`. */
data class BatteryState(
    val levelPercent: Int?,
    val charging: Boolean,
    val temperatureTenths: Int?,
    val voltageMillivolts: Int?,
    val health: Int,
    val powerSave: Boolean
) {
    companion object {
        fun empty(powerSave: Boolean = false) = BatteryState(
            levelPercent = null,
            charging = false,
            temperatureTenths = null,
            voltageMillivolts = null,
            health = BatteryManager.BATTERY_HEALTH_UNKNOWN,
            powerSave = powerSave
        )
    }
}

/** Lettura di un intent `ACTION_BATTERY_CHANGED`; `intent == null` → valori vuoti. */
fun readBattery(context: Context, intent: Intent?): BatteryState {
    val powerSave = try {
        (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
    } catch (t: Throwable) {
        false
    }
    if (intent == null) return BatteryState.empty(powerSave)

    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    val percent = if (level >= 0 && scale > 0) {
        Math.round(level * 100f / scale)
    } else {
        null
    }
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val temperature = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        .takeIf { it != Int.MIN_VALUE }
    val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, Int.MIN_VALUE)
        .takeIf { it != Int.MIN_VALUE }
    val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)

    return BatteryState(
        levelPercent = percent,
        charging = plugged != 0,
        temperatureTenths = temperature,
        voltageMillivolts = voltage,
        health = health,
        powerSave = powerSave
    )
}

/**
 * Stato batteria vivo. Registra un receiver per `ACTION_BATTERY_CHANGED` solo per la durata
 * del Composable (nessun polling, nessun servizio, nessun wakelock).
 */
@Composable
fun rememberBatteryState(): BatteryState {
    val context = LocalContext.current
    var state by remember { mutableStateOf(readStickyBattery(context)) }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                state = readBattery(c ?: context, intent)
            }
        }
        val sticky = try {
            context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (t: Throwable) {
            null
        }
        if (sticky != null) state = readBattery(context, sticky)
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (t: Throwable) {
                // receiver già deregistrato
            }
        }
    }
    return state
}

/** Legge il broadcast sticky senza registrare un receiver. */
fun readStickyBattery(context: Context): BatteryState {
    val intent = try {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (t: Throwable) {
        null
    }
    return readBattery(context, intent)
}

/** Temperatura in decimi di grado → "31 °C" (o "—" se assente). */
fun formatTemperature(tenths: Int?): String =
    if (tenths == null) "—" else "${Math.round(tenths / 10f)} °C"

/** Tensione in millivolt → "4,18 V" (o "—" se assente). */
fun formatVoltage(millivolts: Int?): String =
    if (millivolts == null) "—" else String.format(Locale.ITALIAN, "%.2f V", millivolts / 1000f)
