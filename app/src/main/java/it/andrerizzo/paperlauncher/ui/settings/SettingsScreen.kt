package it.andrerizzo.paperlauncher.ui.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import it.andrerizzo.paperlauncher.R
import it.andrerizzo.paperlauncher.admin.ScreenLock
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.settings.THEME_INK
import it.andrerizzo.paperlauncher.settings.THEME_PAPER
import it.andrerizzo.paperlauncher.ui.CircleIconButton
import it.andrerizzo.paperlauncher.ui.PillButton
import it.andrerizzo.paperlauncher.ui.SettingRow
import it.andrerizzo.paperlauncher.ui.openHomeSettings
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import it.andrerizzo.paperlauncher.ui.theme.PaperPalette
import it.andrerizzo.paperlauncher.updates.UpdateChecker
import it.andrerizzo.paperlauncher.updates.UpdateInfo
import it.andrerizzo.paperlauncher.updates.UpdateInstaller
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    prefs: Prefs,
    onBack: () -> Unit,
    onOpenBattery: () -> Unit,
    availableUpdate: UpdateInfo?,
    onAvailableUpdate: (UpdateInfo?) -> Unit
) {
    val palette = LocalPaper.current
    val scale = prefs.fontScale
    val scroll = rememberScrollState()
    val context = LocalContext.current

    var adminActive by remember { mutableStateOf(ScreenLock.isAdminActive(context)) }
    var accessibilityOn by remember { mutableStateOf(ScreenLock.isAccessibilityEnabled(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        adminActive = ScreenLock.isAdminActive(context)
        accessibilityOn = ScreenLock.isAccessibilityEnabled(context)
    }

    // --- Aggiornamenti (GitHub Releases) ---
    val scope = rememberCoroutineScope()
    val currentVersion = remember { UpdateChecker.currentVersion(context) }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var updateMessageRes by remember { mutableStateOf<Int?>(null) }

    fun runUpdateCheck() {
        if (checking || downloading) return
        checking = true
        updateMessageRes = null
        scope.launch {
            val info = withContext(Dispatchers.IO) { UpdateChecker.checkForUpdate(context) }
            prefs.setLastUpdateCheck(System.currentTimeMillis())
            onAvailableUpdate(info)
            checking = false
            if (info == null) updateMessageRes = R.string.update_uptodate
        }
    }

    fun startUpdateInstall(info: UpdateInfo) {
        if (downloading) return
        if (!UpdateInstaller.canRequestPackageInstalls(context)) {
            UpdateInstaller.openInstallPermissionSettings(context)
            updateMessageRes = R.string.update_permission_needed
            return
        }
        downloading = true
        updateMessageRes = null
        scope.launch {
            val outcomeRes = withContext(Dispatchers.IO) {
                val file = UpdateChecker.downloadApk(context, info)
                when {
                    file == null -> R.string.update_download_failed
                    !UpdateChecker.hasSameSignature(context, file) -> R.string.update_signature_failed
                    UpdateInstaller.installApk(context, file) -> R.string.update_launched
                    else -> R.string.update_download_failed
                }
            }
            downloading = false
            updateMessageRes = outcomeRes
        }
    }

    val noticeRes = updateMessageRes
    val updateHint = when {
        downloading -> stringResource(R.string.update_downloading)
        checking -> stringResource(R.string.update_checking)
        noticeRes != null -> stringResource(noticeRes)
        availableUpdate != null -> stringResource(R.string.update_available, availableUpdate.versionName)
        else -> stringResource(R.string.update_idle, currentVersion)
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
                text = stringResource(R.string.settings_title),
                fontFamily = BookSerif,
                fontSize = (21f * scale).sp,
                color = palette.ink
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.settings_subtitle),
            fontFamily = BookSerif,
            fontSize = 9.5.sp,
            letterSpacing = 1.7.sp,
            color = palette.inkFaint,
            modifier = Modifier.padding(start = 42.dp)
        )
        Spacer(Modifier.height(16.dp))

        SettingRow(title = stringResource(R.string.settings_theme)) {
            Segmented(
                options = listOf(
                    stringResource(R.string.theme_paper),
                    stringResource(R.string.theme_ink)
                ),
                selectedIndex = if (prefs.isDark) 1 else 0,
                onSelect = { index -> prefs.updateTheme(if (index == 0) THEME_PAPER else THEME_INK) }
            )
        }

        SettingRow(
            title = stringResource(R.string.settings_wallpaper),
            hint = stringResource(R.string.settings_wallpaper_hint)
        ) {
            PaperSwitch(
                checked = prefs.paperWallpaper,
                onCheckedChange = { prefs.updatePaperWallpaper(it) }
            )
        }

        SettingRow(
            title = stringResource(R.string.settings_font_scale),
            hint = stringResource(R.string.settings_font_scale_hint)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${(prefs.fontScale * 100).toInt()}%",
                    fontFamily = BookSerif,
                    fontSize = 11.sp,
                    color = palette.inkSoft
                )
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = prefs.fontScale,
                    onValueChange = { prefs.updateFontScale(it) },
                    valueRange = Prefs.MIN_SCALE..Prefs.MAX_SCALE,
                    modifier = Modifier.width(100.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.ink,
                        activeTrackColor = palette.ink,
                        inactiveTrackColor = palette.ruleStrong
                    )
                )
            }
        }

        SettingRow(
            title = stringResource(R.string.settings_columns),
            hint = stringResource(R.string.settings_columns_hint)
        ) {
            Segmented(
                options = listOf("3 × 3", "4 × 4"),
                selectedIndex = if (prefs.homeColumns == 4) 1 else 0,
                onSelect = { index -> prefs.updateHomeColumns(if (index == 0) 3 else 4) }
            )
        }

        SettingRow(
            title = stringResource(R.string.settings_default_launcher),
            hint = stringResource(R.string.settings_default_launcher_hint)
        ) {
            PillButton(label = stringResource(R.string.action_open)) { openHomeSettings(context) }
        }

        SettingRow(
            title = stringResource(R.string.settings_double_tap_lock),
            hint = stringResource(R.string.settings_double_tap_lock_hint)
        ) {
            PaperSwitch(
                checked = prefs.doubleTapLock,
                onCheckedChange = { enabled ->
                    prefs.updateDoubleTapLock(enabled)
                    if (enabled) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            if (!ScreenLock.isAccessibilityEnabled(context)) {
                                ScreenLock.openAccessibilitySettings(context)
                            }
                        } else if (!ScreenLock.isAdminActive(context)) {
                            ScreenLock.requestAdmin(context)
                        }
                    }
                }
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            SettingRow(
                title = stringResource(R.string.settings_accessibility),
                hint = stringResource(R.string.settings_accessibility_hint)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(
                            if (accessibilityOn) R.string.settings_admin_active else R.string.settings_admin_inactive
                        ),
                        fontFamily = BookSerif,
                        fontSize = 10.5.sp,
                        color = if (accessibilityOn) palette.inkSoft else palette.inkFaint
                    )
                    Spacer(Modifier.width(10.dp))
                    PillButton(
                        label = stringResource(
                            if (accessibilityOn) R.string.action_open else R.string.action_activate
                        )
                    ) {
                        ScreenLock.openAccessibilitySettings(context)
                    }
                }
            }
        } else {
            SettingRow(
                title = stringResource(R.string.settings_admin),
                hint = stringResource(R.string.settings_admin_hint)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(
                            if (adminActive) R.string.settings_admin_active else R.string.settings_admin_inactive
                        ),
                        fontFamily = BookSerif,
                        fontSize = 10.5.sp,
                        color = if (adminActive) palette.inkSoft else palette.inkFaint
                    )
                    Spacer(Modifier.width(10.dp))
                    PillButton(
                        label = stringResource(
                            if (adminActive) R.string.action_deactivate else R.string.action_activate
                        )
                    ) {
                        if (adminActive) {
                            ScreenLock.removeAdmin(context)
                            adminActive = ScreenLock.isAdminActive(context)
                        } else {
                            ScreenLock.requestAdmin(context)
                        }
                    }
                }
            }
        }

        SettingRow(
            title = stringResource(R.string.settings_battery),
            hint = stringResource(R.string.settings_battery_hint)
        ) {
            PillButton(label = stringResource(R.string.action_open), onClick = onOpenBattery)
        }

        SettingRow(title = stringResource(R.string.settings_labels)) {
            PaperSwitch(checked = prefs.showLabels, onCheckedChange = { prefs.updateShowLabels(it) })
        }

        SettingRow(title = stringResource(R.string.settings_animations)) {
            PaperSwitch(checked = prefs.animations, onCheckedChange = { prefs.updateAnimations(it) })
        }

        SettingRow(title = stringResource(R.string.settings_hidden)) {
            if (prefs.hidden.isEmpty()) {
                Text(
                    text = stringResource(R.string.settings_hidden_none),
                    fontFamily = BookSerif,
                    fontSize = 11.5.sp,
                    fontStyle = FontStyle.Italic,
                    color = palette.inkFaint
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = prefs.hidden.size.toString(),
                        fontFamily = BookSerif,
                        fontSize = 11.5.sp,
                        color = palette.inkSoft
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_hidden_restore),
                        fontFamily = BookSerif,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = palette.ink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, palette.ruleStrong, RoundedCornerShape(50))
                            .clickable { prefs.clearHidden() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        SettingRow(
            title = stringResource(R.string.settings_updates),
            hint = updateHint
        ) {
            val update = availableUpdate
            PillButton(
                label = stringResource(
                    if (update != null) R.string.update_install else R.string.update_check
                )
            ) {
                if (update != null) startUpdateInstall(update) else runUpdateCheck()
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
private fun Segmented(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPaper.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, palette.ruleStrong, RoundedCornerShape(50))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Text(
                text = label,
                fontFamily = BookSerif,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = if (selected) palette.paper else palette.inkSoft,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) palette.ink else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun PaperSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalPaper.current
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = palette.paper,
            checkedTrackColor = palette.ink,
            checkedBorderColor = palette.ink,
            uncheckedThumbColor = palette.inkSoft,
            uncheckedTrackColor = Color.Transparent,
            uncheckedBorderColor = palette.ruleStrong
        )
    )
}
