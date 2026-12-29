package it.andrerizzo.paperlauncher.admin

import android.app.admin.DeviceAdminReceiver

/**
 * Amministratore dispositivo di Paper Launcher.
 * Unica politica richiesta: force-lock (spegnere lo schermo col doppio tocco in home).
 */
class PaperDeviceAdminReceiver : DeviceAdminReceiver()
