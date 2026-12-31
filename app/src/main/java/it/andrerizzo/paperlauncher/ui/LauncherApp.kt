package it.andrerizzo.paperlauncher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import it.andrerizzo.paperlauncher.R
import it.andrerizzo.paperlauncher.admin.LockAccessibilityService
import it.andrerizzo.paperlauncher.admin.ScreenLock
import it.andrerizzo.paperlauncher.data.AppEntry
import it.andrerizzo.paperlauncher.data.AppRepository
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.ui.battery.BatteryScreen
import it.andrerizzo.paperlauncher.ui.drawer.DrawerScreen
import it.andrerizzo.paperlauncher.ui.home.HomeScreen
import it.andrerizzo.paperlauncher.ui.settings.SettingsScreen
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import it.andrerizzo.paperlauncher.ui.theme.PaperPalette
import it.andrerizzo.paperlauncher.updates.UpdateChecker
import it.andrerizzo.paperlauncher.updates.UpdateInfo
import it.andrerizzo.paperlauncher.wallpaper.SystemWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class LauncherScreen { HOME, DRAWER, SETTINGS, BATTERY }

/** Intervallo minimo tra due controlli automatici degli aggiornamenti su GitHub. */
private const val UPDATE_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L

/**
 * Spegne lo schermo col metodo adatto all'API (come Olauncher):
 * - Android 9+ (API 28+): servizio accessibilità con GLOBAL_ACTION_LOCK_SCREEN;
 * - Android 8: amministratore dispositivo con lockNow().
 * Se il metodo non è pronto apre la schermata di sistema dove attivarlo.
 */
private fun lockScreenOrAsk(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        if (LockAccessibilityService.lockScreen()) return
        if (ScreenLock.isAccessibilityEnabled(context)) return
        Toast.makeText(context, R.string.accessibility_needed, Toast.LENGTH_LONG).show()
        if (!ScreenLock.openAccessibilitySettings(context)) {
            Toast.makeText(context, R.string.screen_lock_unavailable, Toast.LENGTH_SHORT).show()
        }
        return
    }
    if (ScreenLock.isAdminActive(context) && ScreenLock.lockNow(context)) return
    if (!ScreenLock.requestAdmin(context)) {
        Toast.makeText(context, R.string.screen_lock_unavailable, Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun LauncherRoot(prefs: Prefs) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val palette = LocalPaper.current

    var screen by rememberSaveable { mutableStateOf(LauncherScreen.HOME) }
    val appsState = remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var actionTarget by remember { mutableStateOf<AppEntry?>(null) }
    val scope = rememberCoroutineScope()
    val availableUpdate = remember { mutableStateOf<UpdateInfo?>(null) }

    val hidden = prefs.hidden

    LaunchedEffect(hidden) {
        appsState.value = withContext(Dispatchers.Default) { repository.loadApps(hidden) }
    }

    // Sfondo di sistema color carta: applicato o ripristinato quando cambia l'opzione o il tema.
    LaunchedEffect(prefs.paperWallpaper, prefs.theme) {
        withContext(Dispatchers.IO) {
            if (prefs.paperWallpaper) {
                SystemWallpaper.applyPaper(context, prefs.isDark)
            } else {
                SystemWallpaper.restorePrevious(context)
            }
        }
    }

    // Aggiornamenti: al massimo una richiesta HTTP ogni 24 ore, all'avvio del launcher.
    LaunchedEffect(Unit) {
        val now = System.currentTimeMillis()
        if (now - prefs.lastUpdateCheck() > UPDATE_CHECK_INTERVAL_MS) {
            val info = withContext(Dispatchers.IO) { UpdateChecker.checkForUpdate(context) }
            prefs.setLastUpdateCheck(System.currentTimeMillis())
            availableUpdate.value = info
        }
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                // Elenco ricaricato fuori dal main thread: il receiver resta leggero anche quando
                // arrivano raffiche di eventi di pacchetto (es. al boot o dopo un aggiornamento).
                scope.launch {
                    appsState.value = withContext(Dispatchers.Default) { repository.loadApps(prefs.hidden) }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }

    BackHandler(enabled = true) {
        screen = when (screen) {
            LauncherScreen.HOME -> LauncherScreen.HOME
            LauncherScreen.DRAWER -> LauncherScreen.HOME
            LauncherScreen.SETTINGS -> LauncherScreen.HOME
            LauncherScreen.BATTERY -> LauncherScreen.SETTINGS
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.paper)
    ) {
        when (screen) {
            LauncherScreen.HOME -> HomeScreen(
                apps = appsState.value,
                prefs = prefs,
                repository = repository,
                onOpenDrawer = { screen = LauncherScreen.DRAWER },
                onOpenSettings = { screen = LauncherScreen.SETTINGS },
                onOpenClock = {
                    if (!openAlarms(context)) {
                        Toast.makeText(context, R.string.no_clock_app, Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenCalendar = {
                    if (!openCalendar(context)) {
                        Toast.makeText(context, R.string.no_calendar_app, Toast.LENGTH_SHORT).show()
                    }
                },
                onDoubleTapEmpty = {
                    if (prefs.doubleTapLock) {
                        lockScreenOrAsk(context)
                    }
                },
                onLaunch = { launchApp(context, it) },
                onLongPress = { actionTarget = it }
            )

            LauncherScreen.DRAWER -> DrawerScreen(
                apps = appsState.value,
                prefs = prefs,
                repository = repository,
                onOpenSettings = { screen = LauncherScreen.SETTINGS },
                onLaunch = { launchApp(context, it) },
                onLongPress = { actionTarget = it }
            )

            LauncherScreen.SETTINGS -> SettingsScreen(
                prefs = prefs,
                onBack = { screen = LauncherScreen.HOME },
                onOpenBattery = { screen = LauncherScreen.BATTERY },
                availableUpdate = availableUpdate.value,
                onAvailableUpdate = { availableUpdate.value = it }
            )

            LauncherScreen.BATTERY -> BatteryScreen(
                prefs = prefs,
                apps = appsState.value,
                onBack = { screen = LauncherScreen.SETTINGS },
                onOpenApp = { launchApp(context, it) },
                onOpenAppInfo = { openAppInfo(context, it) }
            )
        }
    }

    actionTarget?.let { target ->
        val pinnedIndex = prefs.pinned.indexOf(target.packageName)
        AppActionDialog(
            entry = target,
            pinned = pinnedIndex >= 0,
            canMoveLeft = pinnedIndex > 0,
            canMoveRight = pinnedIndex in 0 until prefs.pinned.lastIndex,
            onMoveLeft = {
                prefs.movePinned(target.packageName, -1)
                actionTarget = null
            },
            onMoveRight = {
                prefs.movePinned(target.packageName, 1)
                actionTarget = null
            },
            onDismiss = { actionTarget = null },
            onOpen = {
                actionTarget = null
                launchApp(context, target)
            },
            onTogglePin = {
                prefs.togglePinned(target.packageName)
                actionTarget = null
            },
            onAppInfo = {
                actionTarget = null
                openAppInfo(context, target.packageName)
            },
            onUninstall = {
                actionTarget = null
                uninstallApp(context, target.packageName)
            },
            onHide = {
                prefs.toggleHidden(target.packageName)
                actionTarget = null
            }
        )
    }
}

@Composable
private fun AppActionDialog(
    entry: AppEntry,
    pinned: Boolean,
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onHide: () -> Unit
) {
    val palette = LocalPaper.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(260.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.paper)
                .border(1.dp, palette.rule, RoundedCornerShape(20.dp))
                .padding(top = 20.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = entry.label,
                fontFamily = BookSerif,
                fontSize = 19.sp,
                color = palette.ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Text(
                text = entry.packageName,
                fontFamily = BookSerif,
                fontSize = 10.sp,
                color = palette.inkFaint,
                modifier = Modifier.padding(top = 3.dp, bottom = 12.dp, start = 18.dp, end = 18.dp)
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(1.dp)
                    .background(palette.rule)
            )
            DialogAction(
                label = stringResource(R.string.action_open),
                palette = palette,
                onClick = onOpen
            )
            if (pinned && canMoveLeft) {
                DialogAction(
                    label = stringResource(R.string.action_move_left),
                    palette = palette,
                    onClick = onMoveLeft
                )
            }
            if (pinned && canMoveRight) {
                DialogAction(
                    label = stringResource(R.string.action_move_right),
                    palette = palette,
                    onClick = onMoveRight
                )
            }
            DialogAction(
                label = stringResource(if (pinned) R.string.action_unpin else R.string.action_pin),
                palette = palette,
                onClick = onTogglePin
            )
            DialogAction(
                label = stringResource(R.string.action_app_info),
                palette = palette,
                onClick = onAppInfo
            )
            DialogAction(
                label = stringResource(R.string.action_uninstall),
                palette = palette,
                onClick = onUninstall
            )
            DialogAction(
                label = stringResource(R.string.action_hide),
                palette = palette,
                onClick = onHide
            )
        }
    }
}

@Composable
private fun DialogAction(label: String, palette: PaperPalette, onClick: () -> Unit) {
    Text(
        text = label,
        fontFamily = BookSerif,
        fontSize = 14.sp,
        color = palette.ink,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 18.dp)
    )
}

