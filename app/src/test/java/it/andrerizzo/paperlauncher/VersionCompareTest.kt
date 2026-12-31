package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.updates.VersionCompare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionCompareTest {

    @Test
    fun newerVersions_areDetected() {
        assertTrue(VersionCompare.isNewer("v0.9.0", "0.8.1"))
        assertTrue(VersionCompare.isNewer("0.8.2", "0.8.1"))
        assertTrue(VersionCompare.isNewer("0.10.0", "0.9.9"))
        assertTrue(VersionCompare.isNewer("1.0", "0.9.9"))
    }

    @Test
    fun sameOrOlderVersions_areNotNewer() {
        assertFalse(VersionCompare.isNewer("v0.8.1", "0.8.1"))
        assertFalse(VersionCompare.isNewer("0.8.0", "0.8.1"))
        assertFalse(VersionCompare.isNewer("", "0.8.1"))
    }

    @Test
    fun parse_ignoresPrefix() {
        assertEquals(listOf(0, 8, 1), VersionCompare.parse("v0.8.1"))
        assertEquals(listOf(1, 2, 3), VersionCompare.parse("V1.2.3"))
    }
}
