package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLayoutTest {

    @Test
    fun slots_matchGridCapacity() {
        assertEquals(9, HomeLayout.slots(3))
        assertEquals(16, HomeLayout.slots(4))
    }

    @Test
    fun defaultCount_isTwoFullRows() {
        assertEquals(6, HomeLayout.defaultCount(3))
        assertEquals(8, HomeLayout.defaultCount(4))
    }

    @Test
    fun normalize_clampsToAllowedColumns() {
        assertEquals(3, HomeLayout.normalize(1))
        assertEquals(4, HomeLayout.normalize(9))
        assertEquals(3, HomeLayout.normalize(3))
        assertEquals(4, HomeLayout.normalize(4))
        assertEquals(9, HomeLayout.slots(2))
        assertEquals(16, HomeLayout.slots(7))
    }
}
