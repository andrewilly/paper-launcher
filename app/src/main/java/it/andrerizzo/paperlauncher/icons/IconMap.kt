package it.andrerizzo.paperlauncher.icons

import it.andrerizzo.paperlauncher.R

/**
 * Mappa package name → icona line-art proprietaria (res/drawable/ic_*.xml).
 * I disegni sono generati da `tools/svg_to_drawable.py` a partire dallo sprite del mockup.
 * Le app non presenti qui usano il fallback monocromatico (vedi ui/Components.kt).
 */
object IconMap {

    private val icPhone = R.drawable.ic_phone
    private val icChat = R.drawable.ic_chat
    private val icCamera = R.drawable.ic_camera
    private val icGallery = R.drawable.ic_gallery
    private val icGlobe = R.drawable.ic_globe
    private val icSliders = R.drawable.ic_sliders
    private val icCalendar = R.drawable.ic_calendar
    private val icClock = R.drawable.ic_clock
    private val icMusic = R.drawable.ic_music
    private val icNotes = R.drawable.ic_notes
    private val icFolder = R.drawable.ic_folder
    private val icPerson = R.drawable.ic_person
    private val icSun = R.drawable.ic_sun
    private val icCalc = R.drawable.ic_calc
    private val icPin = R.drawable.ic_pin
    private val icMail = R.drawable.ic_mail
    private val icBag = R.drawable.ic_bag
    private val icMic = R.drawable.ic_mic
    private val icPodcast = R.drawable.ic_podcast
    private val icBook = R.drawable.ic_book

    private val icons: Map<String, Int> = mapOf(
        // Telefono
        "com.samsung.android.dialer" to icPhone,
        "com.google.android.dialer" to icPhone,
        "com.android.dialer" to icPhone,
        // Messaggi e chat
        "com.samsung.android.messaging" to icChat,
        "com.google.android.apps.messaging" to icChat,
        "com.whatsapp" to icChat,
        "org.telegram.messenger" to icChat,
        "com.facebook.orca" to icChat,
        // Fotocamera e galleria
        "com.sec.android.app.camera" to icCamera,
        "com.sec.android.gallery3d" to icGallery,
        "com.google.android.apps.photos" to icGallery,
        // Browser
        "com.sec.android.app.sbrowser" to icGlobe,
        "com.android.chrome" to icGlobe,
        "org.mozilla.firefox" to icGlobe,
        // Impostazioni
        "com.android.settings" to icSliders,
        "com.samsung.android.settings" to icSliders,
        // Calendario e orologio
        "com.samsung.android.calendar" to icCalendar,
        "com.google.android.calendar" to icCalendar,
        "com.sec.android.app.clockpackage" to icClock,
        "com.google.android.deskclock" to icClock,
        // Musica, podcast, radio
        "com.sec.android.app.music" to icMusic,
        "com.spotify.music" to icMusic,
        "com.google.android.apps.podcasts" to icPodcast,
        "com.google.android.apps.youtube.music" to icMusic,
        // Note e file
        "com.samsung.android.app.notes" to icNotes,
        "com.google.android.keep" to icNotes,
        "com.sec.android.app.myfiles" to icFolder,
        "com.google.android.documentsui" to icFolder,
        "com.google.android.apps.nbu.files" to icFolder,
        // Contatti
        "com.samsung.android.app.contacts" to icPerson,
        "com.google.android.contacts" to icPerson,
        // Meteo e calcolatrice
        "com.sec.android.daemonapp" to icSun,
        "com.sec.android.app.popupcalculator" to icCalc,
        "com.google.android.calculator" to icCalc,
        // Mappe
        "com.google.android.apps.maps" to icPin,
        // Posta
        "com.google.android.gm" to icMail,
        "com.samsung.android.email.provider" to icMail,
        // Store
        "com.sec.android.app.samsungapps" to icBag,
        "com.android.vending" to icBag,
        // Registratore di voce
        "com.sec.android.app.voicenote" to icMic,
        "com.google.android.googlequicksearchbox" to icMic,
        // Lettura (e-reader e libri)
        "org.koreader.launcher" to icBook,
        "com.google.android.apps.books" to icBook,
        "com.flyersoft.moonreader" to icBook,
        "com.amazon.kindle" to icBook
    )

    fun drawableFor(packageName: String): Int? = icons[packageName]

    val size: Int get() = icons.size
}
