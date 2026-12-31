package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.ui.battery.formatTemperature
import it.andrerizzo.paperlauncher.ui.battery.formatVoltage
import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryFormatTest {

    @Test
    fun temperature_roundsTenthsOfDegree() {
        assertEquals("31 °C", formatTemperature(310))
        assertEquals("-2 °C", formatTemperature(-24))
        assertEquals("—", formatTemperature(null))
    }

    @Test
    fun voltage_formatsVoltsWithItalianComma() {
        assertEquals("4,18 V", formatVoltage(4180))
        assertEquals("3,70 V", formatVoltage(3700))
        assertEquals("—", formatVoltage(null))
    }
}
