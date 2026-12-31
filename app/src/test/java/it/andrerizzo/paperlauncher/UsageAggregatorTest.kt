package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.ui.battery.UsageAggregator
import it.andrerizzo.paperlauncher.ui.battery.UsageSlice
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageAggregatorTest {

    @Test
    fun topConsumers_aggregatesByPackageAndFiltersOwnAppAndShortUses() {
        val min = 60_000L
        val slices = listOf(
            UsageSlice("com.a", 5 * min),
            UsageSlice("com.b", 10 * min),
            UsageSlice("com.b", 5 * min),
            UsageSlice("own.pkg", 100 * min),
            UsageSlice("com.c", 30_000L)
        )
        val top = UsageAggregator.topConsumers(slices, ownPackage = "own.pkg", minMillis = min, limit = 8)
        assertEquals(listOf("com.b", "com.a"), top.map { it.packageName })
        assertEquals(15 * min, top[0].millis)
    }

    @Test
    fun topConsumers_respectsLimit() {
        val min = 60_000L
        val slices = listOf(
            UsageSlice("a", 3 * min),
            UsageSlice("b", 2 * min),
            UsageSlice("c", 1 * min)
        )
        val top = UsageAggregator.topConsumers(slices, ownPackage = "own", minMillis = min, limit = 2)
        assertEquals(listOf("a", "b"), top.map { it.packageName })
    }

    @Test
    fun topConsumers_emptyInputGivesEmptyList() {
        assertEquals(emptyList<UsageSlice>(), UsageAggregator.topConsumers(emptyList(), "own"))
    }

    @Test
    fun formatDuration_formatsHoursAndMinutes() {
        assertEquals("2 h 15 min", UsageAggregator.formatDuration((2 * 60 + 15) * 60_000L))
        assertEquals("2 h", UsageAggregator.formatDuration(2 * 3_600_000L))
        assertEquals("34 min", UsageAggregator.formatDuration(34 * 60_000L))
        assertEquals("0 min", UsageAggregator.formatDuration(30_000L))
    }
}
