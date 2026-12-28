package it.andrerizzo.paperlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.ui.LauncherRoot
import it.andrerizzo.paperlauncher.ui.theme.PaperTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = remember { Prefs(applicationContext) }
            val dark = prefs.isDark
            PaperTheme(dark = dark) {
                LauncherRoot(prefs = prefs)
            }
            SideEffect { applySystemBars(dark) }
        }
    }

    @Suppress("DEPRECATION")
    private fun applySystemBars(dark: Boolean) {
        val paper = if (dark) 0xFF1F1E1B.toInt() else 0xFFF4EFE4.toInt()
        window.statusBarColor = paper
        window.navigationBarColor = paper
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
    }
}
