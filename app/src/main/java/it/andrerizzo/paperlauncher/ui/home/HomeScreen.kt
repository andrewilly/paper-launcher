package it.andrerizzo.paperlauncher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.ui.AppTile
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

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

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000L)
        }
    }
    val timeText = now.format(DateTimeFormatter.ofPattern("HH:mm"))
    val dateText = now
        .format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ITALIAN))
        .uppercase(Locale.ITALIAN)

    val homeApps = remember(apps, prefs.pinned) {
        if (prefs.pinned.isEmpty()) {
            apps.take(6)
        } else {
            apps.filter { it.packageName in prefs.pinned }
                .sortedBy { prefs.pinned.indexOf(it.packageName) }
                .take(9)
                .ifEmpty { apps.take(6) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))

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

        Spacer(Modifier.height(22.dp))
        Box(
            Modifier
                .width(34.dp)
                .height(1.dp)
                .background(palette.ruleStrong)
        )
        Spacer(Modifier.height(30.dp))

        // Area della griglia + spazio vuoto sotto le righe: doppio tocco = spegni schermo.
        // I tocchi sulle tessare sono consumati da AppTile (combinedClickable), quindi qui
        // arrivano solo quelli nello spazio vuoto e quelli sullo scorrimento.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { currentOnDoubleTapEmpty() })
                }
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(prefs.homeColumns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(homeApps, key = { it.key }) { entry ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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
            }
        }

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
