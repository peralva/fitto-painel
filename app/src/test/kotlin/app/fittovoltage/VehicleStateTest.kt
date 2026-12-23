package app.fittovoltage

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleStateTest {

    private class FakeTransport(
        private val acc: Boolean = false,
        private val reverse: Boolean = false,
        private val accFails: Boolean = false,
        private val reverseCrashes: Boolean = false,
    ) : McuTransport {
        val askedFor = mutableListOf<Int>()

        override fun readBoolean(code: Int): Boolean {
            askedFor.add(code)
            return when (code) {
                McuSignal.ACC_ON.code -> if (accFails) throw IOException("sem ACC") else acc
                McuSignal.REVERSE_ON.code -> if (reverseCrashes) throw IllegalStateException("ré") else reverse
                else -> throw AssertionError("código inesperado: $code")
            }
        }

        override fun readInt(code: Int): Int = throw AssertionError("não deveria ler inteiro")

        override fun readString(code: Int): String = throw AssertionError("não deveria ler texto")
    }

    @Test
    fun accBadgeAppearsOnlyWithTheCarOn() {
        assertTrue(VehicleState(accOn = true, reverseOn = false).showAcc)
        assertFalse(VehicleState(accOn = false, reverseOn = false).showAcc)
    }

    @Test
    fun reverseBadgeAppearsOnlyWithReverseEngaged() {
        assertTrue(VehicleState(accOn = true, reverseOn = true).showReverse)
        assertFalse(VehicleState(accOn = true, reverseOn = false).showReverse)
    }

    @Test
    fun unknownStateHidesBothBadges() {
        val state = VehicleState(accOn = null, reverseOn = null)
        assertFalse(state.showAcc)
        assertFalse(state.showReverse)
    }

    @Test
    fun readsAccAndReverse() {
        val state = VehicleStateReader(FakeTransport(acc = true, reverse = true)).read()
        assertEquals(VehicleState(accOn = true, reverseOn = true), state)
    }

    @Test
    fun readsOnlyTheTwoFlagsItNeeds() {
        val transport = FakeTransport()
        VehicleStateReader(transport).read()
        assertEquals(listOf(McuSignal.ACC_ON.code, McuSignal.REVERSE_ON.code), transport.askedFor)
    }

    @Test
    fun failedAccReadIsNullAndReverseStillWorks() {
        val state = VehicleStateReader(FakeTransport(reverse = true, accFails = true)).read()
        assertNull(state.accOn)
        assertEquals(true, state.reverseOn)
    }

    @Test
    fun crashingReverseReadIsNullAndAccStillWorks() {
        val state = VehicleStateReader(FakeTransport(acc = true, reverseCrashes = true)).read()
        assertEquals(true, state.accOn)
        assertNull(state.reverseOn)
    }
}
