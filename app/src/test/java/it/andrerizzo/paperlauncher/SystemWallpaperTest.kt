package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.wallpaper.SystemWallpaper
import org.junit.Assert.assertEquals
import org.junit.Test

class SystemWallpaperTest {

    @Test
    fun paperColor_followsThemePalette() {
        assertEquals(0xFFF4EFE4.toInt(), SystemWallpaper.paperColor(dark = false))
        assertEquals(0xFF1F1E1B.toInt(), SystemWallpaper.paperColor(dark = true))
    }
}
