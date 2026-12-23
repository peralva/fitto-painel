package app.fittovoltage

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticsReaderTest {

    private class FakeTransport(
        private val flags: Map<Int, Boolean> = emptyMap(),
        private val numbers: Map<Int, Int> = emptyMap(),
        private val texts: Map<Int, String> = emptyMap(),
        private val failing: Set<Int> = emptySet(),
        private val crashing: Set<Int> = emptySet(),
    ) : McuTransport {

        private fun check(code: Int) {
            if (code in failing) {
                throw IOException("falha $code")
            }
            if (code in crashing) {
                throw IllegalStateException("erro $code")
            }
        }

        override fun readInt(code: Int): Int {
            check(code)
            return numbers.getValue(code)
        }

        override fun readBoolean(code: Int): Boolean {
            check(code)
            return flags.getValue(code)
        }

        override fun readString(code: Int): String {
            check(code)
            return texts.getValue(code)
        }
    }

    private fun fullTransport(failing: Set<Int> = emptySet(), crashing: Set<Int> = emptySet()): FakeTransport {
        val flags = McuSignal.values().filter { it.kind == SignalKind.FLAG }.associate { it.code to true }
        val numbers = McuSignal.values().filter { it.kind == SignalKind.NUMBER }.associate { it.code to 139 }
        val texts = McuSignal.values().filter { it.kind == SignalKind.TEXT }.associate { it.code to "v1" }
        return FakeTransport(flags, numbers, texts, failing, crashing)
    }

    private fun find(readings: List<SignalReading>, signal: McuSignal): SignalReading =
        readings.first { it.signal == signal }

    @Test
    fun readsEverySignalOnce() {
        val readings = DiagnosticsReader(fullTransport()).readAll()
        assertEquals(McuSignal.values().toList(), readings.map { it.signal })
        assertTrue(readings.all { it.ok })
    }

    @Test
    fun flagValueIsDescribed() {
        val readings = DiagnosticsReader(fullTransport()).readAll()
        assertEquals("Sim", find(readings, McuSignal.ACC_ON).value)
    }

    @Test
    fun numberValueIsDescribed() {
        val readings = DiagnosticsReader(fullTransport()).readAll()
        assertEquals("13.9 V (bruto 139)", find(readings, McuSignal.POWER_VOLTAGE).value)
    }

    @Test
    fun textValueIsPassedThrough() {
        val readings = DiagnosticsReader(fullTransport()).readAll()
        assertEquals("v1", find(readings, McuSignal.MCU_VERSION).value)
    }

    @Test
    fun emptyTextIsLabelled() {
        val texts = mapOf(McuSignal.MCU_VERSION.code to "", McuSignal.MCU_TYPE.code to "x")
        val reader = DiagnosticsReader(FakeTransport(texts = texts, failing = otherThanText()))
        assertEquals("(vazio)", find(reader.readAll(), McuSignal.MCU_VERSION).value)
    }

    private fun otherThanText(): Set<Int> =
        McuSignal.values().filter { it.kind != SignalKind.TEXT }.map { it.code }.toSet()

    @Test
    fun oneFailureDoesNotStopTheOthers() {
        val readings = DiagnosticsReader(fullTransport(failing = setOf(McuSignal.REVERSE_ON.code))).readAll()
        val reverse = find(readings, McuSignal.REVERSE_ON)
        assertFalse(reverse.ok)
        assertNull(reverse.value)
        assertEquals("falha 33", reverse.error)
        assertTrue(find(readings, McuSignal.ACC_ON).ok)
        assertTrue(find(readings, McuSignal.POWER_VOLTAGE).ok)
    }

    @Test
    fun runtimeFailureIsReportedPerSignal() {
        val readings = DiagnosticsReader(fullTransport(crashing = setOf(McuSignal.AUX_IN.code))).readAll()
        val aux = find(readings, McuSignal.AUX_IN)
        assertFalse(aux.ok)
        assertTrue(aux.error.orEmpty().contains("erro 38"))
        assertTrue(find(readings, McuSignal.MCU_TYPE).ok)
    }

    @Test
    fun allFailingStillReturnsEverySignal() {
        val all = McuSignal.values().map { it.code }.toSet()
        val readings = DiagnosticsReader(fullTransport(failing = all)).readAll()
        assertEquals(McuSignal.values().size, readings.size)
        assertTrue(readings.none { it.ok })
    }
}
