package it.andrerizzo.paperlauncher.admin

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Servizio di accessibilità nato solo per spegnere lo schermo con `GLOBAL_ACTION_LOCK_SCREEN`
 * (API 28+), lo stesso metodo usato da Olauncher su Android 9+.
 *
 * Non riceve né legge contenuti: [onAccessibilityEvent] è vuoto e la configurazione
 * (`res/xml/lock_accessibility_service.xml`) dichiara `canRetrieveWindowContent="false"`.
 * Serve perché su One UI l'approccio `DevicePolicyManager.lockNow()` causava lo spegnimento
 * con riaccensione immediata e l'apertura della schermata impostazioni dell'amministratore.
 */
class LockAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        if (instance === this) instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var instance: LockAccessibilityService? = null

        /** true se il servizio è connesso e il blocco è stato richiesto al sistema. */
        fun lockScreen(): Boolean {
            val service = instance ?: return false
            return service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        }
    }
}
