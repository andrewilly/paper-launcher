package it.andrerizzo.paperlauncher.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import it.andrerizzo.paperlauncher.R

/**
 * Spegnimento dello schermo tramite amministratore dispositivo.
 *
 * Android non consente a un'app normale di spegnere lo schermo: serve l'amministratore
 * dispositivo con la politica `force-lock` (nessun altro potere: niente wipe, niente password).
 * L'attivazione richiede un consenso esplicito dell'utente nella schermata di sistema.
 */
object ScreenLock {

    fun adminComponent(context: Context): ComponentName =
        ComponentName(context, PaperDeviceAdminReceiver::class.java)

    private fun manager(context: Context): DevicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    fun isAdminActive(context: Context): Boolean = try {
        manager(context).isAdminActive(adminComponent(context))
    } catch (t: Throwable) {
        false
    }

    /** Spegne subito lo schermo. false se l'app non è amministratore dispositivo attivo. */
    fun lockNow(context: Context): Boolean {
        return try {
            val dpm = manager(context)
            if (!dpm.isAdminActive(adminComponent(context))) return false
            dpm.lockNow()
            true
        } catch (t: Throwable) {
            false
        }
    }

    /** Apre la schermata di sistema per attivare l'amministratore dispositivo. */
    fun requestAdmin(context: Context): Boolean {
        return try {
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent(context))
                .putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    context.getString(R.string.admin_explanation)
                )
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (t: Throwable) {
            false
        }
    }

    /** Disattiva l'amministratore (l'app stessa può rimuovere il proprio admin). */
    fun removeAdmin(context: Context): Boolean {
        return try {
            val component = adminComponent(context)
            if (manager(context).isAdminActive(component)) {
                manager(context).removeActiveAdmin(component)
            }
            true
        } catch (t: Throwable) {
            false
        }
    }
}
