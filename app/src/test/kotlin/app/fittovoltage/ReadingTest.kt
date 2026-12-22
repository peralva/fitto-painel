package app.fittovoltage

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingTest {

    @Test
    fun successConvertsRawToVolts() {
        val reading = Reading.success(138)

        assertTrue(reading.ok)
        assertEquals(138, reading.raw)
        assertEquals(13.8, reading.volts, DELTA)
        assertEquals("13.8 V", reading.label())
        assertEquals(VoltageLevel.NORMAL, reading.level())
    }

    @Test
    fun implausibleRawIsReportedAsFailureKeepingRawValue() {
        val reading = Reading.success(7)

        assertFalse(reading.ok)
        assertEquals(7, reading.raw)
        assertEquals("-- V", reading.label())
        assertEquals(VoltageLevel.UNKNOWN, reading.level())
        assertNotNull(reading.error)
    }

    @Test
    fun sameDisplayWhenLabelAndLevelMatch() {
        assertTrue(Reading.success(138).sameDisplayAs(Reading.success(1380)))
        assertTrue(Reading.success(1383).sameDisplayAs(Reading.success(1380)))
    }

    @Test
    fun differentDisplayWhenLabelChanges() {
        assertFalse(Reading.success(138).sameDisplayAs(Reading.success(139)))
    }

    @Test
    fun differentDisplayWhenOnlyLevelChanges() {
        val low = Reading.success(1176)
        val normal = Reading.success(1184)

        assertEquals(low.label(), normal.label())
        assertFalse(low.sameDisplayAs(normal))
    }

    @Test
    fun failuresLookTheSameRegardlessOfMessage() {
        assertTrue(Reading.failure("a").sameDisplayAs(Reading.failure("b")))
        assertTrue(Reading.failure("a").sameDisplayAs(Reading.success(7)))
    }

    @Test
    fun failureDiffersFromSuccess() {
        assertFalse(Reading.failure("a").sameDisplayAs(Reading.success(138)))
        assertFalse(Reading.success(138).sameDisplayAs(Reading.failure("a")))
    }

    @Test
    fun nothingIsTheSameDisplayAsNull() {
        assertFalse(Reading.success(138).sameDisplayAs(null))
    }

    @Test
    fun readReturnsSuccessFromSource() {
        val reading = Reading.read { 12600 }

        assertTrue(reading.ok)
        assertEquals(12.6, reading.volts, DELTA)
    }

    @Test
    fun readConvertsIoExceptionIntoFailure() {
        val reading = Reading.read { throw IOException("Serviço im_mcu_service não encontrado") }

        assertFalse(reading.ok)
        assertEquals("Serviço im_mcu_service não encontrado", reading.error)
    }

    @Test
    fun readConvertsRuntimeExceptionIntoFailure() {
        val reading = Reading.read { throw IllegalStateException("boom") }

        assertFalse(reading.ok)
        assertEquals("IllegalStateException: boom", reading.error)
    }

    private companion object {
        const val DELTA = 1e-9
    }
}
