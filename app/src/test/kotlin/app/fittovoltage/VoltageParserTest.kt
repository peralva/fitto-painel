package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoltageParserTest {

    @Test
    fun detectsTenthsOfVolt() {
        assertEquals(13.8, VoltageParser.toVolts(138), DELTA)
    }

    @Test
    fun detectsHundredthsOfVolt() {
        assertEquals(13.8, VoltageParser.toVolts(1380), DELTA)
    }

    @Test
    fun detectsMillivolts() {
        assertEquals(13.8, VoltageParser.toVolts(13800), DELTA)
    }

    @Test
    fun acceptsBoundariesOfEachUnit() {
        assertEquals(6.0, VoltageParser.toVolts(60), DELTA)
        assertEquals(36.0, VoltageParser.toVolts(360), DELTA)
        assertEquals(6.0, VoltageParser.toVolts(600), DELTA)
        assertEquals(36.0, VoltageParser.toVolts(3600), DELTA)
        assertEquals(6.0, VoltageParser.toVolts(6000), DELTA)
        assertEquals(36.0, VoltageParser.toVolts(36000), DELTA)
    }

    @Test
    fun rejectsValuesBetweenUnitRanges() {
        assertTrue(VoltageParser.toVolts(59).isNaN())
        assertTrue(VoltageParser.toVolts(361).isNaN())
        assertTrue(VoltageParser.toVolts(599).isNaN())
        assertTrue(VoltageParser.toVolts(3601).isNaN())
        assertTrue(VoltageParser.toVolts(5999).isNaN())
        assertTrue(VoltageParser.toVolts(36001).isNaN())
    }

    @Test
    fun rejectsZeroAndNegative() {
        assertTrue(VoltageParser.toVolts(0).isNaN())
        assertTrue(VoltageParser.toVolts(-138).isNaN())
    }

    @Test
    fun formatsWithOneDecimalAndDotSeparator() {
        assertEquals("13.8 V", VoltageParser.format(13.8))
        assertEquals("12.0 V", VoltageParser.format(12.0))
        assertEquals("11.5 V", VoltageParser.format(11.46))
    }

    @Test
    fun formatsUnknownAsDashes() {
        assertEquals("-- V", VoltageParser.format(Double.NaN))
    }

    @Test
    fun classifiesLevels() {
        assertEquals(VoltageLevel.UNKNOWN, VoltageParser.levelOf(Double.NaN))
        assertEquals(VoltageLevel.LOW, VoltageParser.levelOf(11.7))
        assertEquals(VoltageLevel.NORMAL, VoltageParser.levelOf(11.8))
        assertEquals(VoltageLevel.NORMAL, VoltageParser.levelOf(13.8))
        assertEquals(VoltageLevel.NORMAL, VoltageParser.levelOf(15.0))
        assertEquals(VoltageLevel.HIGH, VoltageParser.levelOf(15.1))
    }

    private companion object {
        const val DELTA = 1e-9
    }
}
