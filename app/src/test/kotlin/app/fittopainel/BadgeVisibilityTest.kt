package app.fittopainel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeVisibilityTest {

    private val parked = VehicleState(accOn = false, reverseOn = false, lightsOn = false)
    private val driving = VehicleState(accOn = true, reverseOn = false, lightsOn = false)
    private val reversing = VehicleState(accOn = true, reverseOn = true, lightsOn = false)
    private val unknown = VehicleState(accOn = null, reverseOn = null, lightsOn = null)

    @Test
    fun voltageAndSpeedShowRegardlessOfTheCarState() {
        for (state in listOf(parked, driving, reversing, unknown)) {
            assertTrue(BadgeVisibility.isVisible(BadgeId.VOLTAGE, true, state))
            assertTrue(BadgeVisibility.isVisible(BadgeId.SPEED, true, state))
        }
    }

    @Test
    fun accShowsOnlyWithTheCarOn() {
        assertTrue(BadgeVisibility.isVisible(BadgeId.ACC, true, driving))
        assertFalse(BadgeVisibility.isVisible(BadgeId.ACC, true, parked))
        assertFalse(BadgeVisibility.isVisible(BadgeId.ACC, true, unknown))
    }

    @Test
    fun reverseShowsOnlyWithReverseEngaged() {
        assertTrue(BadgeVisibility.isVisible(BadgeId.REVERSE, true, reversing))
        assertFalse(BadgeVisibility.isVisible(BadgeId.REVERSE, true, driving))
        assertFalse(BadgeVisibility.isVisible(BadgeId.REVERSE, true, unknown))
    }

    @Test
    fun lightsShowOnlyWithTheLightsOn() {
        val lit = VehicleState(accOn = false, reverseOn = false, lightsOn = true)
        assertTrue(BadgeVisibility.isVisible(BadgeId.LIGHTS, true, lit))
        assertFalse(BadgeVisibility.isVisible(BadgeId.LIGHTS, false, lit))
        assertFalse(BadgeVisibility.isVisible(BadgeId.LIGHTS, true, driving))
        assertFalse(BadgeVisibility.isVisible(BadgeId.LIGHTS, true, unknown))
    }

    @Test
    fun aDisabledBadgeNeverShows() {
        for (badge in BadgeId.values()) {
            assertFalse(BadgeVisibility.isVisible(badge, false, reversing))
        }
    }

    @Test
    fun disablingOneBadgeDoesNotAffectTheOthers() {
        assertFalse(BadgeVisibility.isVisible(BadgeId.SPEED, false, reversing))
        assertTrue(BadgeVisibility.isVisible(BadgeId.VOLTAGE, true, reversing))
        assertTrue(BadgeVisibility.isVisible(BadgeId.REVERSE, true, reversing))
    }
}
