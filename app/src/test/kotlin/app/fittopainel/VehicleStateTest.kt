package app.fittopainel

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
        private val lights: Boolean = false,
        private val lightsFail: Boolean = false,
    ) : McuTransport {
        val askedFor = mutableListOf<Int>()

        override fun readBoolean(code: Int): Boolean {
            askedFor.add(code)
            return when (code) {
                McuSignal.ACC_ON.code -> if (accFails) throw IOException("sem ACC") else acc
                McuSignal.REVERSE_ON.code -> if (reverseCrashes) throw IllegalStateException("ré") else reverse
                McuSignal.LIGHT_ON.code -> if (lightsFail) throw IOException("sem luzes") else lights
                else -> throw AssertionError("código inesperado: $code")
            }
        }

        override fun readInt(code: Int): Int = throw AssertionError("não deveria ler inteiro")

        override fun readString(code: Int): String = throw AssertionError("não deveria ler texto")
    }

    @Test
    fun accBadgeAppearsOnlyWithTheCarOn() {
        assertTrue(VehicleState(accOn = true, reverseOn = false, lightsOn = false).showAcc)
        assertFalse(VehicleState(accOn = false, reverseOn = false, lightsOn = false).showAcc)
    }

    @Test
    fun reverseBadgeAppearsOnlyWithReverseEngaged() {
        assertTrue(VehicleState(accOn = true, reverseOn = true, lightsOn = false).showReverse)
        assertFalse(VehicleState(accOn = true, reverseOn = false, lightsOn = false).showReverse)
    }

    @Test
    fun lightsBadgeAppearsOnlyWithTheLightsOn() {
        assertTrue(VehicleState(accOn = true, reverseOn = false, lightsOn = true).showLights)
        assertFalse(VehicleState(accOn = true, reverseOn = false, lightsOn = false).showLights)
    }

    @Test
    fun unknownStateHidesAllConditionalBadges() {
        val state = VehicleState(accOn = null, reverseOn = null, lightsOn = null)
        assertFalse(state.showAcc)
        assertFalse(state.showReverse)
        assertFalse(state.showLights)
    }

    @Test
    fun readsAccReverseAndLights() {
        val state = VehicleStateReader(FakeTransport(acc = true, reverse = true, lights = true)).read()
        assertEquals(VehicleState(accOn = true, reverseOn = true, lightsOn = true), state)
    }

    @Test
    fun readsOnlyTheThreeFlagsItNeeds() {
        val transport = FakeTransport()
        VehicleStateReader(transport).read()
        assertEquals(listOf(McuSignal.ACC_ON.code, McuSignal.REVERSE_ON.code, McuSignal.LIGHT_ON.code), transport.askedFor)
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

    @Test
    fun failedLightsReadIsNullAndTheOthersStillWork() {
        val state = VehicleStateReader(FakeTransport(acc = true, reverse = true, lightsFail = true)).read()
        assertEquals(true, state.accOn)
        assertEquals(true, state.reverseOn)
        assertNull(state.lightsOn)
    }
}
