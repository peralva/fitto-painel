package app.fittopainel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InternetStateTest {

    @Test
    fun reportsOnlyTheChangeToAvailable() {
        val state = InternetState()

        assertFalse(state.becameAvailable(false))
        assertTrue(state.becameAvailable(true))
        assertFalse(state.becameAvailable(true))
    }

    @Test
    fun reportsAgainAfterTheNetworkIsLost() {
        val state = InternetState()
        state.becameAvailable(true)

        state.lost()

        assertTrue(state.becameAvailable(true))
    }

    @Test
    fun reportsAgainAfterInternetStopsBeingValidated() {
        val state = InternetState()
        state.becameAvailable(true)

        assertFalse(state.becameAvailable(false))
        assertTrue(state.becameAvailable(true))
    }
}
