package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.icons.IconMap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconMapTest {

    @Test
    fun mapsCoreSamsungAndGoogleApps() {
        assertEquals(R.drawable.ic_phone, IconMap.drawableFor("com.samsung.android.dialer") ?: 0)
        assertEquals(R.drawable.ic_chat, IconMap.drawableFor("com.samsung.android.messaging") ?: 0)
        assertEquals(R.drawable.ic_camera, IconMap.drawableFor("com.sec.android.app.camera") ?: 0)
        assertEquals(R.drawable.ic_sliders, IconMap.drawableFor("com.android.settings") ?: 0)
        assertEquals(R.drawable.ic_book, IconMap.drawableFor("org.koreader.launcher") ?: 0)
        assertEquals(R.drawable.ic_globe, IconMap.drawableFor("com.android.chrome") ?: 0)
    }

    @Test
    fun unknownPackageHasNoCustomIcon() {
        assertNull(IconMap.drawableFor("com.example.not.mapped"))
    }

    @Test
    fun mapIsNotEmpty() {
        assert(IconMap.size >= 20)
    }
}
