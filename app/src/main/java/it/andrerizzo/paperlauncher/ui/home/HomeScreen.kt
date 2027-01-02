package it.andrerizzo.paperlauncher.ui.home

import android.os.SystemClock
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.andrerizzo.paperlauncher.R
import it.andrerizzo.paperlauncher.data.AppEntry
import it.andrerizzo.paperlauncher.data.AppRepository
import it.andrerizzo.paperlauncher.data.HomeLayout
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.ui.AppTile
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

/** Finestra del doppio tocco sulla zona vuota: più generosa dei 300 ms di sistema. */
private const val DOUBLE_TAP_WINDOW_MS = 420L

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    apps: List<AppEntry>,
    prefs: Prefs,
    repository: AppRepository,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    onDoubleTapEmpty: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit
) {
    val palette = LocalPaper.current
    val scale = prefs.fontScale
    val currentOnDoubleTapEmpty by rememberUpdatedState(onDoubleTapEmpty)
    var lastTapUptime by remember { mutableStateOf(0L) }

    val homeApps = remember(apps, prefs.pinned, prefs.homeColumns) {
        // Capacità e default dipendono dalla griglia scelta: 9/6 in 3×3, 16/8 in 4×4.
        val slots = HomeLayout.slots(prefs.homeColumns)
        val fallback = apps.take(HomeLayout.defaultCount(prefs.homeColumns))
        if (prefs.pinned.isEmpty()) {
            fallback
        } else {
            apps.filter { it.packageName in prefs.pinned }
                .sortedBy { prefs.pinned.indexOf(it.packageName) }
                .take(slots)
                .ifEmpty { fallback }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))

        HomeHero(
            scale = scale,
            onOpenCalendar = onOpenCalendar,
            onOpenClock = onOpenClock,
            onOpenSettings = onOpenSettings
        )

        Spacer(Modifier.height(22.dp))
        Box(
            Modifier
                .width(34.dp)
                .height(1.dp)
                .background(palette.ruleStrong)
        )
        Spacer(Modifier.height(30.dp))

        // Griglia fissa (max 9 app, niente scroll): le righe occupano solo l'altezza necessaria,
        // così sotto resta una zona vuota dedicata al doppio tocco senza figli che possano
        // intercettare i tocchi (la LazyVerticalGrid di prima riempiva tutto lo spazio e su
        // dispositivo il gesto non arrivava mai alla home).
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            homeApps.chunked(prefs.homeColumns).forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowApps.forEach { entry ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            AppTile(
                                entry = entry,
                                repository = repository,
                                tileSize = 64.dp,
                                iconSize = 32.dp,
                                labelSize = (11f * scale).sp,
                                showLabel = prefs.showLabels,
                                ringed = true,
                                onClick = { onLaunch(entry) },
                                onLongClick = { onLongPress(entry) }
                            )
                        }
                    }
                    repeat(prefs.homeColumns - rowApps.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Zona vuota sotto la griglia: due tocchi entro DOUBLE_TAP_WINDOW_MS = spegni schermo.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            val tapped = SystemClock.uptimeMillis()
                            val previous = lastTapUptime
                            if (previous != 0L && tapped - previous <= DOUBLE_TAP_WINDOW_MS) {
                                lastTapUptime = 0L
                                currentOnDoubleTapEmpty()
                            } else {
                                lastTapUptime = tapped
                            }
                        }
                    )
                }
        )

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.rule)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.all_apps),
            fontFamily = BookSerif,
            fontSize = (11f * scale).sp,
            letterSpacing = 2f.sp,
            color = palette.inkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenDrawer)
                .padding(vertical = 10.dp)
        )
    }
}

/**
 * Data e ora della home, isolate in un Composable a sé: il tick avviene sul cambio di minuto
 * (60 aggiornamenti/ora invece di 3600) e la ricomposizione resta confinata a questo blocco,
 * invece di rifare l'intera home ogni secondo.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeHero(
    scale: Float,
    onOpenCalendar: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalPaper.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val wait = 60_000L - (System.currentTimeMillis() % 60_000L) + 100L
            delay(wait)
        }
    }

    val timeText = now.format(DateTimeFormatter.ofPattern("HH:mm"))
    val dateText = now
        .format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ITALIAN))
        .uppercase(Locale.ITALIAN)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = dateText,
            fontFamily = BookSerif,
            fontSize = (11.5f * scale).sp,
            letterSpacing = 2.2.sp,
            color = palette.inkSoft,
            modifier = Modifier.combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.action_open_calendar),
                onClick = onOpenCalendar,
                onLongClick = onOpenSettings
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = timeText,
            fontFamily = BookSerif,
            fontSize = (62f * scale).sp,
            lineHeight = (62f * scale).sp,
            color = palette.ink,
            modifier = Modifier.combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.action_open_alarms),
                onClick = onOpenClock,
                onLongClick = onOpenSettings
            )
        )
    }
}
