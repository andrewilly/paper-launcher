package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.data.PinnedOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class PinnedOrderTest {

    @Test
    fun toggle_addsAtEndAndRemoves() {
        assertEquals(listOf("a", "b"), PinnedOrder.withToggle(listOf("a"), "b"))
        assertEquals(listOf("b"), PinnedOrder.withToggle(listOf("a", "b"), "a"))
        assertEquals(emptyList<String>(), PinnedOrder.withToggle(listOf("a"), "a"))
    }

    @Test
    fun move_swapsNeighbours() {
        val order = listOf("a", "b", "c")
        assertEquals(listOf("b", "a", "c"), PinnedOrder.move(order, "b", -1))
        assertEquals(listOf("a", "c", "b"), PinnedOrder.move(order, "b", 1))
        assertEquals(listOf("c", "a", "b"), PinnedOrder.move(order, "c", -1))
    }

    @Test
    fun move_clampsAtEdges() {
        val order = listOf("a", "b", "c")
        assertEquals(listOf("a", "b", "c"), PinnedOrder.move(order, "a", -1))
        assertEquals(listOf("a", "b", "c"), PinnedOrder.move(order, "c", 1))
    }

    @Test
    fun move_unknownOrZeroDeltaLeavesOrderUntouched() {
        val order = listOf("a", "b")
        assertEquals(order, PinnedOrder.move(order, "zzz", 1))
        assertEquals(order, PinnedOrder.move(order, "a", 0))
        assertEquals(emptyList<String>(), PinnedOrder.move(emptyList(), "a", 1))
    }

    @Test
    fun move_singleElementIsNoOp() {
        assertEquals(listOf("a"), PinnedOrder.move(listOf("a"), "a", -1))
        assertEquals(listOf("a"), PinnedOrder.move(listOf("a"), "a", 1))
    }
}
