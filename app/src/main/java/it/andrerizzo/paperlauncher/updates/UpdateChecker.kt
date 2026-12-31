package it.andrerizzo.paperlauncher.updates

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Aggiornamento disponibile: versione e URL dell'APK dell'asset della release. */
data class UpdateInfo(val versionName: String, val downloadUrl: String)

/**
 * Controllo aggiornamenti via GitHub Releases + download APK.
 * Unico uso della rete nell'app: api.github.com (JSON) e il download dell'APK dalla release.
 * Le chiamate sono bloccanti: il chiamante le esegue su Dispatchers.IO.
 */
object UpdateChecker {

    private const val API_URL =
        "https://api.github.com/repos/andrewilly/paper-launcher/releases/latest"

    /** Versione installata (versionName del package). */
    fun currentVersion(context: Context): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
    } catch (t: Throwable) {
        "0"
    }

    /**
     * Interroga l'ultima release non prerelease. Ritorna null se non ci sono aggiornamenti
     * o se la rete/il server non rispondono (nessun crash, nessuna eccezione propagata).
     */
    fun checkForUpdate(context: Context): UpdateInfo? {
        return try {
            val conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "PaperLauncher")
            }
            try {
                if (conn.responseCode != 200) return null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name")
                val assets = json.optJSONArray("assets") ?: return null
                var url: String? = null
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name")
                    if (name.startsWith("paper-launcher-") && name.endsWith(".apk")) {
                        url = asset.optString("browser_download_url")
                        break
                    }
                }
                if (url.isNullOrBlank()) return null
                if (VersionCompare.isNewer(tag, currentVersion(context))) {
                    UpdateInfo(versionName = tag.removePrefix("v"), downloadUrl = url)
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            null
        }
    }

    /** Scarica l'APK in cacheDir/updates; null se fallisce o il file è implausibile. */
    fun downloadApk(context: Context, info: UpdateInfo): File? {
        return try {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val out = File(dir, "paper-launcher-${info.versionName}.apk")
            val conn = (URL(info.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 30000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "PaperLauncher")
            }
            try {
                if (conn.responseCode !in 200..299) return null
                conn.inputStream.use { input ->
                    out.outputStream().use { output -> input.copyTo(output) }
                }
            } finally {
                conn.disconnect()
            }
            if (out.length() > 1_000_000L) out else null
        } catch (t: Throwable) {
            null
        }
    }

    /**
     * true se l'APK scaricato ha la stessa firma dell'app installata.
     * Il sistema rifiuterebbe comunque un APK con firma diversa; questo serve a dare un errore
     * chiaro prima di aprire l'installer. (Su API < 28 la verifica viene saltata.)
     */
    fun hasSameSignature(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
        return try {
            val pm = context.packageManager
            val archive = pm.getPackageArchiveInfo(
                apkFile.absolutePath,
                PackageManager.GET_SIGNING_CERTIFICATES
            ) ?: return false
            val remote = archive.signingInfo?.apkContentsSigners?.map { it.toByteArray().toList() }
            val local = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners?.map { it.toByteArray().toList() }
            !remote.isNullOrEmpty() && remote == local
        } catch (t: Throwable) {
            false
        }
    }
}

/** Avvio dell'installer di sistema e permesso "Installa app sconosciute". */
object UpdateInstaller {

    /** true se l'app può aprire l'installer (permesso "Installa app sconosciute" concesso). */
    fun canRequestPackageInstalls(context: Context): Boolean = try {
        context.packageManager.canRequestPackageInstalls()
    } catch (t: Throwable) {
        false
    }

    /** Apre la schermata di sistema per consentire a Paper Launcher l'installazione di app. */
    fun openInstallPermissionSettings(context: Context): Boolean {
        return try {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        } catch (t: Throwable) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            } catch (t2: Throwable) {
                false
            }
        }
    }

    /** Apre l'installer di sistema sull'APK scaricato (l'utente conferma nell'interfaccia di Android). */
    fun installApk(context: Context, apkFile: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (t: Throwable) {
            false
        }
    }
}
