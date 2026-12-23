package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class McuSignalTest {

    @Test
    fun codesAreUnique() {
        val codes = McuSignal.values().map { it.code }
        assertEquals(codes.size, codes.toSet().size)
    }

    @Test
    fun codesMatchTheFirmwareInterface() {
        assertEquals(35, McuSignal.ACC_ON.code)
        assertEquals(33, McuSignal.REVERSE_ON.code)
        assertEquals(34, McuSignal.BRAKE_ON.code)
        assertEquals(36, McuSignal.LIGHT_ON.code)
        assertEquals(32, McuSignal.POWER_VOLTAGE.code)
        assertEquals(30, McuSignal.BOOT_SOURCE.code)
    }

    @Test
    fun onlyReadMethodsAreListed() {
        // Códigos de 1 a 24 e de 40 em diante da interface incluem métodos que alteram o MCU.
        assertTrue(McuSignal.values().all { it.code in 25..39 || it == McuSignal.STEERING_WHEEL_STATUS })
    }

    @Test
    fun flagIsDescribedInPortuguese() {
        assertEquals("Sim", McuSignal.ACC_ON.describeFlag(true))
        assertEquals("Não", McuSignal.ACC_ON.describeFlag(false))
    }

    @Test
    fun voltageShowsVoltsAndRawValue() {
        assertEquals("13.9 V (bruto 139)", McuSignal.POWER_VOLTAGE.describeNumber(139))
    }

    @Test
    fun voltageOutOfRangeShowsPlaceholder() {
        assertEquals("-- V (bruto 5)", McuSignal.POWER_VOLTAGE.describeNumber(5))
    }

    @Test
    fun bootSourceShowsNameAndRawValue() {
        assertEquals("ACC (0)", McuSignal.BOOT_SOURCE.describeNumber(0))
        assertEquals("Sensor de impacto (5)", McuSignal.BOOT_SOURCE.describeNumber(5))
    }

    @Test
    fun unknownBootSourceIsLabelled() {
        assertEquals("Desconhecida", McuSignal.bootSourceName(99))
    }

    @Test
    fun otherNumbersAreShownRaw() {
        assertEquals("3", McuSignal.POWER_MODE.describeNumber(3))
    }
}
