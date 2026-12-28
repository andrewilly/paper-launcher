package it.andrerizzo.paperlauncher.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import androidx.core.graphics.drawable.toBitmap
import java.io.File

/**
 * Sfondo di sistema color carta (opzione "Sfondo di sistema" in Aspetto).
 *
 * Usa il permesso normale SET_WALLPAPER (nessun popup). Prima di sovrascrivere salva
 * l'immagine attuale in filesDir; disattivando l'opzione la ripristina.
 */
object SystemWallpaper {

    private const val BACKUP_NAME = "wallpaper_backup.jpg"

    /** Colore dello sfondo di sistema, coerente con la palette del tema attivo. */
    fun paperColor(dark: Boolean): Int = if (dark) 0xFF1F1E1B.toInt() else 0xFFF4EFE4.toInt()

    /** Imposta la home di sistema al colore carta (salvando prima lo sfondo attuale). */
    fun applyPaper(context: Context, dark: Boolean): Boolean {
        val manager = WallpaperManager.getInstance(context)
        backupCurrent(context, manager)
        return try {
            val swatch = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
            Canvas(swatch).drawColor(paperColor(dark))
            manager.setBitmap(swatch, null, true, WallpaperManager.FLAG_SYSTEM)
            swatch.recycle()
            true
        } catch (t: Throwable) {
            false
        }
    }

    /** Ripristina lo sfondo salvato prima di [applyPaper], se esiste. */
    fun restorePrevious(context: Context): Boolean {
        val backup = File(context.filesDir, BACKUP_NAME)
        if (!backup.exists()) return false
        return try {
            val manager = WallpaperManager.getInstance(context)
            backup.inputStream().use { input ->
                manager.setStream(input, null, true, WallpaperManager.FLAG_SYSTEM)
            }
            backup.delete()
            true
        } catch (t: Throwable) {
            false
        }
    }

    private fun backupCurrent(context: Context, manager: WallpaperManager) {
        val backup = File(context.filesDir, BACKUP_NAME)
        if (backup.exists()) return
        try {
            val drawable = manager.drawable ?: return
            val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                drawable.bitmap
            } else {
                drawable.toBitmap(1080, 2280)
            }
            backup.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
        } catch (t: Throwable) {
            // Sfondo non salvabile (es. live wallpaper): si procede comunque, senza backup.
            backup.delete()
        }
    }
}
